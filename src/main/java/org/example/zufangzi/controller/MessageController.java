package org.example.zufangzi.controller;

import org.example.zufangzi.model.Message;
import org.example.zufangzi.model.User;
import org.example.zufangzi.service.UserService;
import org.example.zufangzi.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/messages")
public class MessageController {

    @Autowired
    private UserService userService;

    @Autowired
    private MessageService messageService;

    // 消息列表页面
    @GetMapping
    public String messagesPage(Model model, Authentication authentication, HttpSession session) {
        // 获取当前用户
        User currentUser = null;
        
        // 首先检查Spring Security认证状态
        if (authentication != null && authentication.isAuthenticated() && 
            !authentication.getName().equals("anonymousUser")) {
            String username = authentication.getName();
            currentUser = userService.findByUsername(username).orElse(null);
        }
        
        // 如果Spring Security没有用户，检查session中的用户（微信登录）
        if (currentUser == null) {
            currentUser = (User) session.getAttribute("user");
        }
        
        // 检查用户是否登录
        if (currentUser == null) {
            return "redirect:/auth/login";
        }

        model.addAttribute("user", currentUser);
        // TODO: 添加消息列表逻辑
        return "message/messages";
    }

    // 聊天页面
    @GetMapping("/chat")
    public String chatPage(@RequestParam(required = false) Long targetUserId,
                          @RequestParam(required = false) String targetUserNickname,
                          Model model, 
                          Authentication authentication,
                          HttpSession session) {
        // 获取当前用户
        User currentUser = null;
        
        // 首先检查Spring Security认证状态
        if (authentication != null && authentication.isAuthenticated() && 
            !authentication.getName().equals("anonymousUser")) {
            String username = authentication.getName();
            currentUser = userService.findByUsername(username).orElse(null);
        }
        
        // 如果Spring Security没有用户，检查session中的用户（微信登录）
        if (currentUser == null) {
            currentUser = (User) session.getAttribute("user");
        }
        
        // 检查用户是否登录
        if (currentUser == null) {
            return "redirect:/auth/login";
        }

        System.out.println("进入聊天页面: User=" + currentUser.getId() + ", Target=" + targetUserId);

        model.addAttribute("user", currentUser);
        model.addAttribute("targetUserId", targetUserId);
        model.addAttribute("targetUserNickname", targetUserNickname != null ? targetUserNickname : "用户");
        
        return "message/chat";
    }

    // 未读消息数量
    @GetMapping("/unread-count")
    @ResponseBody
    public java.util.Map<String, Object> unreadCount(Authentication authentication, HttpSession session) {
        User currentUser = null;
        if (authentication != null && authentication.isAuthenticated() &&
                !authentication.getName().equals("anonymousUser")) {
            String username = authentication.getName();
            currentUser = userService.findByUsername(username).orElse(null);
        }
        if (currentUser == null) {
            currentUser = (User) session.getAttribute("user");
        }
        int count = 0;
        if (currentUser != null) {
            count = messageService.getUnreadMessages(currentUser.getId()).size();
        }
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("count", count);
        return result;
    }

    // 会话列表（按对端用户聚合）
    @GetMapping("/api/conversations")
    @ResponseBody
    public java.util.List<java.util.Map<String, Object>> conversations(Authentication authentication, HttpSession session) {
        User me = resolveCurrentUser(authentication, session);
        if (me == null) {
            System.out.println("conversations: User not logged in");
            return java.util.Collections.emptyList();
        }
        System.out.println("conversations: Fetching for user " + me.getId() + " (" + me.getUsername() + ")");
        
        java.util.List<Message> allMine = messageService.getAllInvolving(me.getId());
        System.out.println("conversations: Found " + allMine.size() + " messages involving user " + me.getId());
        
        java.util.Map<Long, java.util.List<Message>> group = new java.util.HashMap<>();
        for (Message m : allMine) {
            if (m.getSender() == null || m.getReceiver() == null) {
                System.out.println("conversations: Skipping message " + m.getId() + " due to null sender/receiver");
                continue;
            }
            // Ensure we are part of this message
            if (!me.getId().equals(m.getSender().getId()) && !me.getId().equals(m.getReceiver().getId())) {
                System.out.println("conversations: Skipping message " + m.getId() + " - user " + me.getId() + " is not sender(" + m.getSender().getId() + ") or receiver(" + m.getReceiver().getId() + ")");
                continue;
            }
            
            Long peerId = me.getId().equals(m.getSender().getId()) ? m.getReceiver().getId() : m.getSender().getId();
            group.computeIfAbsent(peerId, k -> new java.util.ArrayList<>()).add(m);
        }
        
        System.out.println("conversations: Grouped into " + group.size() + " conversations");
        
        java.util.List<java.util.Map<String, Object>> result = new java.util.ArrayList<>();
        for (java.util.Map.Entry<Long, java.util.List<Message>> e : group.entrySet()) {
            Long peerId = e.getKey();
            java.util.List<Message> list = e.getValue();
            if (list.isEmpty()) continue;
            
            list.sort(java.util.Comparator.comparing(Message::getSendTime).reversed());
            Message last = list.get(0);
            int unread = 0;
            for (Message m : list) {
                if (m.getReceiver() != null && me.getId().equals(m.getReceiver().getId()) && !m.isRead()) unread++;
            }
            java.util.Map<String, Object> item = new java.util.HashMap<>();
            item.put("peerId", peerId);
            item.put("peerName", last.getSender() != null && peerId.equals(last.getSender().getId()) ? last.getSender().getName() : (last.getReceiver() != null ? last.getReceiver().getName() : "用户"));
            item.put("lastContent", last.getContent());
            item.put("lastTime", last.getSendTime());
            item.put("unreadCount", unread);
            result.add(item);
        }
        result.sort((a,b) -> {
            java.util.Date d1 = (java.util.Date)a.get("lastTime");
            java.util.Date d2 = (java.util.Date)b.get("lastTime");
            if (d1 == null) return 1;
            if (d2 == null) return -1;
            return d2.compareTo(d1);
        });
        
        System.out.println("conversations: Returning " + result.size() + " conversations");
        return result;
    }

    // 会话详情（与指定用户的消息）并标记已读
    @GetMapping("/api/thread")
    @ResponseBody
    public java.util.List<Message> thread(@RequestParam Long peerId, Authentication authentication, HttpSession session) {
        User me = resolveCurrentUser(authentication, session);
        if (me == null) return java.util.Collections.emptyList();
        java.util.List<Message> list = messageService.getMessagesBetweenUsers(me.getId(), peerId);
        // 标记我作为接收者的消息为已读
        for (Message m : list) {
            if (m.getReceiver() != null && me.getId().equals(m.getReceiver().getId()) && !m.isRead()) {
                messageService.markAsRead(m.getId());
            }
        }
        return list;
    }

    // 发送消息（支持POST/GET回退）
    @RequestMapping(value = "/api/send-message", method = {org.springframework.web.bind.annotation.RequestMethod.POST, org.springframework.web.bind.annotation.RequestMethod.GET})
    @ResponseBody
    public Message send(Authentication authentication, HttpSession session,
                        @RequestParam Long receiverId,
                        @RequestParam(required = false) Long houseId,
                        @RequestParam String content) {
        System.out.println("HTTP API: 收到发送消息请求. receiver=" + receiverId + ", content=" + content);
        User me = resolveCurrentUser(authentication, session);
        if (me == null) {
            System.out.println("HTTP API: 未登录");
            throw new RuntimeException("未登录");
        }
        System.out.println("HTTP API: 发送者=" + me.getId());
        Message msg = messageService.saveMessage(me.getId(), receiverId, houseId, content);
        System.out.println("HTTP API: 消息保存成功, ID=" + msg.getId());
        return msg;
    }

    private User resolveCurrentUser(Authentication authentication, HttpSession session) {
        User currentUser = null;
        if (authentication != null && authentication.isAuthenticated() &&
                !authentication.getName().equals("anonymousUser")) {
            String username = authentication.getName();
            currentUser = userService.findByUsername(username).orElse(null);
        }
        if (currentUser == null) {
            currentUser = (User) session.getAttribute("user");
        }
        return currentUser;
    }
}
