package org.example.zufangzi.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class QrController {
    
    // 最短的二维码路径
    @GetMapping("/qr")
    public String qrRedirect(@RequestParam("t") String token, Model model) {
        // 重定向到完整的验证页面
        return "redirect:/auth/verify-qr?token=" + token;
    }
}