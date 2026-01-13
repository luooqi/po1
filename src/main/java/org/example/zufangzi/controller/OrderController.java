package org.example.zufangzi.controller;

import org.example.zufangzi.model.Order;
import org.example.zufangzi.model.User;
import org.example.zufangzi.service.OrderService;
import org.example.zufangzi.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;

@Controller
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @GetMapping("/my")
    public String myOrders(Authentication auth, HttpSession session, Model model) {
        User user = getCurrentUser(auth, session);
        if (user == null) {
            return "redirect:/auth/login";
        }

        List<Order> orders = orderService.getAllUserOrders(user);
        model.addAttribute("orders", orders);
        model.addAttribute("currentUser", user);
        return "orders/my-orders";
    }

    @PostMapping("/{id}/cancel")
    public String cancelOrder(@PathVariable Long id, Authentication auth, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = getCurrentUser(auth, session);
        if (user == null) return "redirect:/auth/login";

        try {
            orderService.cancelOrder(id, user);
            redirectAttributes.addFlashAttribute("success", "订单已取消");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "取消失败：" + e.getMessage());
        }
        return "redirect:/orders/my";
    }

    @PostMapping("/{id}/delete")
    public String deleteOrder(@PathVariable Long id, Authentication auth, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = getCurrentUser(auth, session);
        if (user == null) return "redirect:/auth/login";

        try {
            orderService.deleteOrder(id, user);
            redirectAttributes.addFlashAttribute("success", "订单已删除");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "删除失败：" + e.getMessage());
        }
        return "redirect:/orders/my";
    }

    @GetMapping("/{id}/pay")
    public String showPayPage(@PathVariable Long id, Authentication auth, HttpSession session, Model model) {
        User user = getCurrentUser(auth, session);
        if (user == null) return "redirect:/auth/login";

        Order order = orderService.getOrderById(id);
        if (order == null || !order.getBuyer().getId().equals(user.getId())) {
            return "redirect:/orders/my";
        }

        model.addAttribute("order", order);
        return "orders/pay";
    }

    @PostMapping("/{id}/pay")
    public String processPayment(@PathVariable Long id, Authentication auth, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = getCurrentUser(auth, session);
        if (user == null) return "redirect:/auth/login";

        try {
            orderService.payOrder(id);
            redirectAttributes.addFlashAttribute("success", "支付成功！");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "支付失败：" + e.getMessage());
        }
        return "redirect:/orders/my";
    }

    @PostMapping("/create")
    public String createOrder(
            @RequestParam("houseId") Long houseId,
            @RequestParam(value = "leaseTerm", defaultValue = "12") Integer leaseTerm,
            Authentication auth,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        
        User user = getCurrentUser(auth, session);
        if (user == null) {
            return "redirect:/auth/login";
        }

        try {
            orderService.createOrder(houseId, user, leaseTerm);
            redirectAttributes.addFlashAttribute("success", "订单创建成功！");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "订单创建失败：" + e.getMessage());
        }

        return "redirect:/orders/my";
    }

    private User getCurrentUser(Authentication auth, HttpSession session) {
        User user = null;
        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
            String username = auth.getName();
            user = userService.findByUsername(username).orElse(null);
        }
        if (user == null) {
            user = (User) session.getAttribute("user");
        }
        return user;
    }
}
