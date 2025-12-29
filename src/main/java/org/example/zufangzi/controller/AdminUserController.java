package org.example.zufangzi.controller;

import org.example.zufangzi.model.User;
import org.example.zufangzi.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String role,
                       Model model) {
        List<User> users = userService.findAll();
        if (keyword != null && !keyword.trim().isEmpty()) {
            String k = keyword.trim().toLowerCase();
            users = users.stream().filter(u ->
                    (u.getUsername() != null && u.getUsername().toLowerCase().contains(k)) ||
                    (u.getName() != null && u.getName().toLowerCase().contains(k)) ||
                    (u.getPhone() != null && u.getPhone().toLowerCase().contains(k)) ||
                    (u.getEmail() != null && u.getEmail().toLowerCase().contains(k))
            ).collect(Collectors.toList());
        }
        if (role != null && !role.isEmpty()) {
            users = users.stream().filter(u -> role.equals(u.getRole())).collect(Collectors.toList());
        }
        model.addAttribute("users", users);
        model.addAttribute("keyword", keyword);
        model.addAttribute("role", role);
        return "admin/users/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        User user = userService.findById(id);
        if (user == null) {
            model.addAttribute("error", "用户不存在");
            return "error";
        }
        model.addAttribute("user", user);
        return "admin/users/detail";
    }

    @PostMapping("/{id}/enable")
    public String setEnable(@PathVariable Long id, @RequestParam boolean enabled) {
        userService.setEnabled(id, enabled);
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/role")
    public String setRole(@PathVariable Long id, @RequestParam String role) {
        userService.setRole(id, role);
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return "redirect:/admin/users";
    }
}

