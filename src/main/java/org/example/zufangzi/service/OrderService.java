package org.example.zufangzi.service;

import org.example.zufangzi.model.Order;
import org.example.zufangzi.model.User;

import java.util.List;

public interface OrderService {
    Order createOrder(Long houseId, User buyer, Integer leaseTerm);
    List<Order> getOrdersByBuyer(User buyer);
    List<Order> getOrdersBySeller(User seller);
    List<Order> getAllUserOrders(User user);
    Order getOrderById(Long id);
    void cancelOrder(Long orderId, User operator);
    void payOrder(Long orderId);
    void deleteOrder(Long orderId, User operator);
}
