package org.example.zufangzi.controller;

import org.example.zufangzi.model.House;
import org.example.zufangzi.model.User;
import org.example.zufangzi.service.HouseService;
import org.example.zufangzi.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;
import java.util.List;

@Controller
public class MainController {

    @Autowired
    private HouseService houseService;
    
    @Autowired
    private UserService userService;

    @GetMapping({"/", "/home"})
    public String home(Model model, Authentication authentication, HttpSession session) {
        // 获取推荐房源（最新的几个房源）
        List<House> recommendedHouses = houseService.findAllAvailable();
        // 只取前4个作为推荐
        if (recommendedHouses.size() > 4) {
            recommendedHouses = recommendedHouses.subList(0, 4);
        }
        model.addAttribute("recommendedHouses", recommendedHouses);
        
        // 获取当前登录用户信息
        User user = null;
        
        // 首先检查Spring Security认证状态
        if (authentication != null && authentication.isAuthenticated() && 
            !authentication.getName().equals("anonymousUser")) {
            String username = authentication.getName();
            user = userService.findByUsername(username).orElse(null);
        }
        
        // 如果Spring Security没有用户，检查session中的用户（微信登录）
        if (user == null) {
            user = (User) session.getAttribute("user");
        }
        
        if (user != null) {
            model.addAttribute("user", user);
            String loginType = (String) session.getAttribute("loginType");
            model.addAttribute("loginType", loginType != null ? loginType : "normal");
        }
        
        return "index";
    }
}