package org.example.zufangzi.controller;

import com.fasterxml.jackson.databind.JsonNode;
import org.example.zufangzi.model.User;
import org.example.zufangzi.entity.WeChatUser;
import org.example.zufangzi.service.UserService;
import org.example.zufangzi.util.WeChatOAuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Controller
@RequestMapping("/wechat")
public class WeChatController {
    
    @Value("${wechat.token}")
    private String token;
    
    @Autowired
    private WeChatOAuthUtil weChatOAuthUtil;
    
    @Autowired
    private UserService userService;
    
    // 存储每个state对应的登录状态
    private static final Map<String, User> stateLoginMap = new ConcurrentHashMap<>();
    
    /**
     * 微信服务器验证接口 - /config路径
     */
    @GetMapping("/config")
    public String verifyTokenConfig(@RequestParam(required = false) String signature,
                                   @RequestParam(required = false) String timestamp,
                                   @RequestParam(required = false) String nonce,
                                   @RequestParam(required = false) String echostr) {
        
        // 如果没有验证参数，返回配置状态
        if (signature == null || timestamp == null || nonce == null || echostr == null) {
            return "当前微信Token配置: " + (token != null && !token.isEmpty() ? "已配置" : "未配置");
        }
        
        // 这里应该进行签名验证，简化处理直接返回echostr
        // 实际项目中需要按照微信文档进行SHA1验证
        return echostr;
    }
    
    /**
     * 微信服务器验证接口 - /token路径
     */
    @GetMapping("/token")
    @ResponseBody
    public String verifyToken(@RequestParam(required = false) String signature,
                             @RequestParam(required = false) String timestamp,
                             @RequestParam(required = false) String nonce,
                             @RequestParam(required = false) String echostr) {
        
        // 如果没有验证参数，返回配置状态
        if (signature == null || timestamp == null || nonce == null || echostr == null) {
            return "当前微信Token配置: " + (token != null && !token.isEmpty() ? "已配置" : "未配置");
        }
        
        // 这里应该进行签名验证，简化处理直接返回echostr
        // 实际项目中需要按照微信文档进行SHA1验证
        return echostr;
    }
    
    /**
     * 接收微信消息
     */
    @PostMapping("/config")
    public String receiveMessage(@RequestBody String requestBody) {
        // 处理微信消息的逻辑
        System.out.println("收到微信消息: " + requestBody);
        return "success";
    }
    
    /**
     * 生成微信授权状态码
     */
    @GetMapping("/generate-state")
    @ResponseBody
    public Map<String, Object> generateWeChatState() {
        Map<String, Object> result = new HashMap<>();
        try {
            String state = UUID.randomUUID().toString().replace("-", "");
            result.put("success", true);
            result.put("state", state);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "生成微信状态码失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 获取微信授权登录URL
     */
    @GetMapping("/login")
    @ResponseBody
    public Map<String, Object> getWeChatLoginUrl() {
        Map<String, Object> result = new HashMap<>();
        try {
            String state = UUID.randomUUID().toString().replace("-", "");
            String authorizeUrl = weChatOAuthUtil.getAuthorizeUrl(state);
            
            result.put("success", true);
            result.put("authorizeUrl", authorizeUrl);
            result.put("state", state);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "生成微信登录URL失败: " + e.getMessage());
        }
        return result;
    }
    
    /**
     * 微信授权回调接口
     */
    @GetMapping("/callback")
    public String weChatCallback(@RequestParam String code,
                               @RequestParam String state,
                               HttpSession session,
                               Model model) {
        try {
            // 1. 通过code获取access_token
            String accessTokenResponse = weChatOAuthUtil.getAccessToken(code);
            JsonNode tokenNode = weChatOAuthUtil.parseAccessTokenResponse(accessTokenResponse);
            
            String accessToken = tokenNode.get("access_token").asText();
            String openId = tokenNode.get("openid").asText();
            
            // 2. 通过access_token获取用户信息
            WeChatUser weChatUser = weChatOAuthUtil.getUserInfo(accessToken, openId);
            
            // 3. 查找用户
            User user = userService.findByWeChatOpenId(openId);
            
            if (user == null) {
                // 新用户：将微信信息存储到session，跳转到注册页面
                session.setAttribute("wechatUser", weChatUser);
                session.setAttribute("wechatOpenId", openId);
                session.setAttribute("wechatState", state);
                
                // 传递微信用户信息到注册页面
                model.addAttribute("wechatUser", weChatUser);
                model.addAttribute("openId", openId);
                
                // 跳转到微信用户注册页面
                return "auth/wechat-register";
            } else {
                // 已注册用户：更新用户信息并登录
                user.setNickname(weChatUser.getNickname());
                user.setAvatar(weChatUser.getHeadimgurl());
                userService.save(user);
                
                // 设置session
                session.setAttribute("user", user);
                session.setAttribute("loginType", "wechat");
                
                // 将登录状态保存到stateLoginMap，供网页端轮询检查
                stateLoginMap.put(state, user);
                
                // 传递用户信息到授权确认页面
                model.addAttribute("user", user);
                model.addAttribute("isNewUser", false);
                model.addAttribute("wechatUser", weChatUser);
                
                // 显示授权确认页面
                return "auth/wechat-auth-success";
            }
            
        } catch (Exception e) {
            System.err.println("微信授权登录失败: " + e.getMessage());
            e.printStackTrace();
            // 重定向到登录页面并显示错误信息
            model.addAttribute("error", "微信授权登录失败: " + e.getMessage());
            return "auth/login";
        }
    }
    
    /**
     * 检查微信登录状态（用于扫码登录轮询）
     */
    @GetMapping("/check-login")
    @ResponseBody
    public Map<String, Object> checkWeChatLogin(@RequestParam String state, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        
        // 检查stateLoginMap中是否有对应state的登录状态
        User user = stateLoginMap.get(state);
        
        if (user != null) {
            // 找到登录状态，设置session并返回成功
            session.setAttribute("user", user);
            session.setAttribute("loginType", "wechat");
            
            result.put("loggedIn", true);
            result.put("user", user);
            result.put("loginType", "wechat");
            
            // 清除已使用的state，避免重复使用
            stateLoginMap.remove(state);
        } else {
            result.put("loggedIn", false);
        }
        
        return result;
    }

    /**
     * 检查微信登录状态
     */
    @GetMapping("/status")
    @ResponseBody
    public Map<String, Object> checkWeChatLoginStatus(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        User user = (User) session.getAttribute("user");
        String loginType = (String) session.getAttribute("loginType");
        
        if (user != null && "wechat".equals(loginType)) {
            result.put("loggedIn", true);
            result.put("user", user);
            result.put("loginType", "wechat");
        } else {
            result.put("loggedIn", false);
        }
        
        return result;
    }
    
    /**
     * 处理微信用户注册（创建新账户）
     */
    @PostMapping("/register")
    public String registerWeChatUser(@RequestParam String registerType,
                                   @RequestParam String openId,
                                   @RequestParam String username,
                                   @RequestParam String phone,
                                   @RequestParam(required = false) String email,
                                   @RequestParam String role,
                                   HttpSession session,
                                   Model model) {
        try {
            // 获取session中的微信用户信息
            WeChatUser weChatUser = (WeChatUser) session.getAttribute("wechatUser");
            String wechatState = (String) session.getAttribute("wechatState");
            
            if (weChatUser == null) {
                model.addAttribute("error", "微信授权信息已过期，请重新扫码");
                return "auth/login";
            }
            
            // 检查用户名是否已存在
            if (userService.findByUsername(username).isPresent()) {
                model.addAttribute("error", "用户名已存在，请选择其他用户名");
                model.addAttribute("wechatUser", weChatUser);
                model.addAttribute("openId", openId);
                return "auth/wechat-register";
            }
            
            // 创建新用户
            User user = new User();
            user.setUsername(username);
            user.setPassword(""); // 微信登录用户无需密码
            user.setPhone(phone);
            user.setEmail(email != null ? email : "");
            user.setRole(role);
            user.setWeChatOpenId(openId);
            user.setNickname(weChatUser.getNickname());
            user.setAvatar(weChatUser.getHeadimgurl());
            
            userService.save(user);
            
            // 设置session
            session.setAttribute("user", user);
            session.setAttribute("loginType", "wechat");
            
            // 将登录状态保存到stateLoginMap，供网页端轮询检查
            if (wechatState != null) {
                stateLoginMap.put(wechatState, user);
            }
            
            // 清除临时session数据
            session.removeAttribute("wechatUser");
            session.removeAttribute("wechatOpenId");
            session.removeAttribute("wechatState");
            
            // 传递用户信息到成功页面
            model.addAttribute("user", user);
            model.addAttribute("isNewUser", true);
            model.addAttribute("wechatUser", weChatUser);
            
            return "auth/wechat-auth-success";
            
        } catch (Exception e) {
            model.addAttribute("error", "注册失败: " + e.getMessage());
            model.addAttribute("wechatUser", session.getAttribute("wechatUser"));
            model.addAttribute("openId", openId);
            return "auth/wechat-register";
        }
    }
    
    /**
     * 处理微信绑定到现有账户
     */
    @PostMapping("/bind")
    public String bindWeChatUser(@RequestParam String openId,
                               @RequestParam String username,
                               @RequestParam String password,
                               HttpSession session,
                               Model model) {
        try {
            // 获取session中的微信用户信息
            WeChatUser weChatUser = (WeChatUser) session.getAttribute("wechatUser");
            String wechatState = (String) session.getAttribute("wechatState");
            
            if (weChatUser == null) {
                model.addAttribute("error", "微信授权信息已过期，请重新扫码");
                return "auth/login";
            }
            
            // 验证用户名和密码
            Optional<User> userOpt = userService.findByUsername(username);
            if (!userOpt.isPresent()) {
                model.addAttribute("error", "用户名不存在");
                model.addAttribute("wechatUser", weChatUser);
                model.addAttribute("openId", openId);
                return "auth/wechat-register";
            }
            
            User user = userOpt.get();
            if (!userService.checkPassword(user, password)) {
                model.addAttribute("error", "用户名或密码错误");
                model.addAttribute("wechatUser", weChatUser);
                model.addAttribute("openId", openId);
                return "auth/wechat-register";
            }
            
            // 检查该微信号是否已绑定其他账户
            User existingWeChatUser = userService.findByWeChatOpenId(openId);
            if (existingWeChatUser != null && !existingWeChatUser.getId().equals(user.getId())) {
                model.addAttribute("error", "该微信号已绑定其他账户");
                model.addAttribute("wechatUser", weChatUser);
                model.addAttribute("openId", openId);
                return "auth/wechat-register";
            }
            
            // 绑定微信到现有账户
            user.setWeChatOpenId(openId);
            user.setNickname(weChatUser.getNickname());
            user.setAvatar(weChatUser.getHeadimgurl());
            userService.save(user);
            
            // 设置session
            session.setAttribute("user", user);
            session.setAttribute("loginType", "wechat");
            
            // 将登录状态保存到stateLoginMap，供网页端轮询检查
            if (wechatState != null) {
                stateLoginMap.put(wechatState, user);
            }
            
            // 清除临时session数据
            session.removeAttribute("wechatUser");
            session.removeAttribute("wechatOpenId");
            session.removeAttribute("wechatState");
            
            // 传递用户信息到成功页面
            model.addAttribute("user", user);
            model.addAttribute("isNewUser", false);
            model.addAttribute("wechatUser", weChatUser);
            
            return "auth/wechat-auth-success";
            
        } catch (Exception e) {
            model.addAttribute("error", "绑定失败: " + e.getMessage());
            model.addAttribute("wechatUser", session.getAttribute("wechatUser"));
            model.addAttribute("openId", openId);
            return "auth/wechat-register";
        }
    }
}