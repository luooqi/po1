package org.example.zufangzi.controller;

import org.example.zufangzi.model.User;
import org.example.zufangzi.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpSession;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Controller
@RequestMapping("/user")
@Slf4j
public class UserController {

    // 手动添加log变量（@Slf4j注解处理器问题的临时解决方案）
    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    // 用户资料页面
    @GetMapping("/profile")
    public String profilePage(Authentication auth, HttpSession session, Model model) {
        User user = null;
        
        // 首先检查Spring Security认证状态
        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
            String username = auth.getName();
            user = userService.findByUsername(username).orElse(null);
        }
        
        // 如果Spring Security没有用户，检查session中的用户（微信登录）
        if (user == null) {
            user = (User) session.getAttribute("user");
        }
        
        // 如果都没有用户，重定向到登录页面
        if (user == null) {
            return "redirect:/auth/login";
        }
        
        model.addAttribute("user", user);
        String loginType = (String) session.getAttribute("loginType");
        model.addAttribute("loginType", loginType != null ? loginType : "normal");
        return "user/profile";
    }

    // 更新用户资料
    @PostMapping("/profile/update")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateProfile(
            @RequestBody User userUpdate,
            Authentication auth,
            HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            User currentUser = null;
            
            // 首先检查Spring Security认证状态
            if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
                String username = auth.getName();
                currentUser = userService.findByUsername(username).orElse(null);
            }
            
            // 如果Spring Security没有用户，检查session中的用户（微信登录）
            if (currentUser == null) {
                currentUser = (User) session.getAttribute("user");
            }
            
            if (currentUser == null) {
                response.put("success", false);
                response.put("message", "用户未登录");
                return ResponseEntity.status(401).body(response);
            }
            
            // 更新用户信息
            currentUser.setName(userUpdate.getName());
            currentUser.setPhone(userUpdate.getPhone());
            currentUser.setEmail(userUpdate.getEmail());
            currentUser.setRole(userUpdate.getRole());
            
            User updatedUser = userService.updateUser(currentUser);
            
            // 如果是微信登录用户，更新session中的用户信息
            if (session.getAttribute("loginType") != null && 
                "wechat".equals(session.getAttribute("loginType"))) {
                session.setAttribute("user", updatedUser);
            }
            
            response.put("success", true);
            response.put("message", "资料更新成功");
            response.put("user", updatedUser);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("更新用户资料失败", e);
            response.put("success", false);
            response.put("message", "更新失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // 上传头像
    @PostMapping("/avatar/upload")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> uploadAvatar(
            @RequestParam("avatar") MultipartFile file,
            Authentication auth,
            HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            if (file.isEmpty()) {
                response.put("success", false);
                response.put("message", "请选择文件");
                return ResponseEntity.badRequest().body(response);
            }
            
            User currentUser = null;
            
            // 首先检查Spring Security认证状态
            if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
                String username = auth.getName();
                currentUser = userService.findByUsername(username).orElse(null);
            }
            
            // 如果Spring Security没有用户，检查session中的用户（微信登录）
            if (currentUser == null) {
                currentUser = (User) session.getAttribute("user");
            }
            
            if (currentUser == null) {
                response.put("success", false);
                response.put("message", "用户未登录");
                return ResponseEntity.status(401).body(response);
            }
            
            // 检查文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                response.put("success", false);
                response.put("message", "只能上传图片文件");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 创建上传目录
            String uploadDir = System.getProperty("user.dir") + "/uploads/avatars/";
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            // 生成文件名
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String filename = UUID.randomUUID().toString() + extension;
            
            // 保存文件
            Path filePath = Paths.get(uploadDir + filename);
            Files.copy(file.getInputStream(), filePath);
            
            // 更新用户头像路径
            String avatarPath = "avatars/" + filename;
            currentUser.setAvatar(avatarPath);
            User updatedUser = userService.updateUser(currentUser);
            
            // 如果是微信登录用户，更新session中的用户信息
            if (session.getAttribute("loginType") != null && 
                "wechat".equals(session.getAttribute("loginType"))) {
                session.setAttribute("user", updatedUser);
            }
            
            response.put("success", true);
            response.put("message", "头像上传成功");
            response.put("avatarUrl", "/housing/uploads/" + avatarPath);
            
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            log.error("头像上传失败", e);
            response.put("success", false);
            response.put("message", "上传失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}