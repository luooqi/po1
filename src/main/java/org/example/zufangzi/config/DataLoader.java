package org.example.zufangzi.config;

import org.example.zufangzi.model.User;
import org.example.zufangzi.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private UserService userService;

    @Override
    public void run(String... args) throws Exception {
        // 检查是否已存在测试用户
        if (userService.findByUsername("testuser").isEmpty()) {
            // 创建测试用户
            User testUser = new User();
            testUser.setUsername("testuser");
            testUser.setPassword("123456");
            testUser.setName("测试用户");
            testUser.setPhone("13800138000");
            testUser.setEmail("test@example.com");
            testUser.setRole("BUYER");
            
            try {
                userService.register(testUser);
                System.out.println("测试用户创建成功: testuser / 123456");
            } catch (Exception e) {
                System.out.println("测试用户创建失败: " + e.getMessage());
            }
        }
    }
}