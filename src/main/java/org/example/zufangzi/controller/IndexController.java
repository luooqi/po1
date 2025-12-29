package org.example.zufangzi.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class IndexController {

    // 处理 /index 请求，返回 index 视图
    @GetMapping("/index")
    public String index() {
        // 假设 index1.html 放在 templates 目录下
        return "index";
    }
}
