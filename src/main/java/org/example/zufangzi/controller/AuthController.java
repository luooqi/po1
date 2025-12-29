package org.example.zufangzi.controller;


import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.example.zufangzi.model.User;
import org.example.zufangzi.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Controller
@RequestMapping("/auth")
@Slf4j
public class AuthController {

    // 手动添加log变量（@Slf4j注解处理器问题的临时解决方案）
    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private UserService userService;
    
    // 存储二维码令牌和对应的登录状态
    private static final Map<String, QrLoginStatus> qrTokenMap = new ConcurrentHashMap<>();
    
    // 二维码登录状态类
    private static class QrLoginStatus {
        private boolean loggedIn = false;
        private User user = null;
        private long createTime = System.currentTimeMillis();
        
        public boolean isExpired() {
            return System.currentTimeMillis() - createTime > 120000; // 120秒过期
        }
        
        // getters and setters
        public boolean isLoggedIn() { return loggedIn; }
        public void setLoggedIn(boolean loggedIn) { this.loggedIn = loggedIn; }
        public User getUser() { return user; }
        public void setUser(User user) { this.user = user; }
    }

    // 登录页面
    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error", required = false) String error,
                            Model model) {
        if (error != null) {
            model.addAttribute("error", "用户名或密码错误");
        }
        return "auth/login";
    }

    // 注册页面
    @GetMapping("/register")
    public String registerPage() {
        return "auth/register";
    }

    // 处理注册
    @PostMapping("/register")
    public String register(User user, Model model) {
        try {
            userService.register(user);
            model.addAttribute("success", "注册成功，请登录");
            return "auth/login";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("user", user);
            return "auth/register";
        }
    }

    // 扫码登录页面
    @GetMapping("/qr-login")
    public String qrLoginPage(Model model) {
        // 生成二维码相关逻辑将在前端实现
        return "auth/qr-login";
    }

    // 生成二维码令牌
    @GetMapping("/generate-qr-token")
    @ResponseBody
    public String generateQrToken() {
        // 生成更短的token以减少二维码数据量
        String token = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        qrTokenMap.put(token, new QrLoginStatus());
        log.info("Generated QR token: {}", token);
        return token;
    }
    
    // 检查二维码登录状态
    @GetMapping("/check-qr-login")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> checkQrLogin(@RequestParam String token, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        QrLoginStatus status = qrTokenMap.get(token);
        if (status == null || status.isExpired()) {
            qrTokenMap.remove(token);
            response.put("loggedIn", false);
            response.put("error", "Token expired or invalid");
            return ResponseEntity.ok(response);
        }
        
        if (status.isLoggedIn() && status.getUser() != null) {
            // 设置用户会话
            session.setAttribute("user", status.getUser());
            session.setAttribute("userId", status.getUser().getId());
            qrTokenMap.remove(token); // 清除已使用的令牌
            response.put("loggedIn", true);
            log.info("QR login successful for user: {}", status.getUser().getUsername());
        } else {
            response.put("loggedIn", false);
        }
        
        return ResponseEntity.ok(response);
    }
    
    // 验证扫码登录（用于手机端扫码后的验证）
    @GetMapping("/verify-qr")
    public String verifyQrCode(@RequestParam String token, Model model) {
        QrLoginStatus status = qrTokenMap.get(token);
        if (status == null || status.isExpired()) {
            qrTokenMap.remove(token);
            model.addAttribute("error", "二维码已过期或无效");
            return "auth/qr-verify";
        }
        
        model.addAttribute("token", token);
        return "auth/qr-verify";
    }
    
    // 处理扫码登录验证
    @PostMapping("/verify-qr")
    public String processQrVerify(@RequestParam String token, 
                                  @RequestParam String username, 
                                  @RequestParam String password, 
                                  Model model) {
        try {
            QrLoginStatus status = qrTokenMap.get(token);
            if (status == null || status.isExpired()) {
                qrTokenMap.remove(token);
                model.addAttribute("error", "二维码已过期或无效");
                return "auth/qr-verify";
            }
            
            // 验证用户凭据
            User user = userService.authenticate(username, password);
            if (user != null) {
                status.setLoggedIn(true);
                status.setUser(user);
                model.addAttribute("success", "登录成功，请返回电脑端");
                return "auth/qr-success";
            } else {
                model.addAttribute("error", "用户名或密码错误");
                model.addAttribute("token", token);
                return "auth/qr-verify";
            }
        } catch (Exception e) {
            log.error("QR verification error", e);
            model.addAttribute("error", "登录失败：" + e.getMessage());
            model.addAttribute("token", token);
            return "auth/qr-verify";
        }
    }
}
