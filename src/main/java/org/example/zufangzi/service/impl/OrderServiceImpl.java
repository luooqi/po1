package org.example.zufangzi.service.impl;

import org.example.zufangzi.model.House;
import org.example.zufangzi.model.Order;
import org.example.zufangzi.model.User;
import org.example.zufangzi.repository.HouseRepository;
import org.example.zufangzi.repository.OrderRepository;
import org.example.zufangzi.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private HouseRepository houseRepository;

    @Override
    @Transactional
    public Order createOrder(Long houseId, User buyer, Integer leaseTerm) {
        House house = houseRepository.findById(houseId)
                .orElseThrow(() -> new RuntimeException("房源不存在"));

        if ("SOLDED".equals(house.getStatus())) {
            throw new RuntimeException("房源已售出，无法创建订单");
        }

        if (house.getSeller().getId().equals(buyer.getId())) {
            throw new RuntimeException("不能预订自己的房源");
        }

        Order order = new Order();
        order.setOrderNo(UUID.randomUUID().toString().replace("-", ""));
        order.setBuyer(buyer);
        order.setSeller(house.getSeller());
        order.setHouse(house);
        order.setLeaseTerm(leaseTerm);
        order.setStatus("PENDING"); // 默认待支付/待确认
        
        // 计算金额：月租金 * 租期
        if (house.getPrice() != null && leaseTerm != null) {
             order.setAmount(house.getPrice().multiply(new BigDecimal(leaseTerm)));
        } else {
             order.setAmount(BigDecimal.ZERO);
        }

        return orderRepository.save(order);
    }

    @Override
    public List<Order> getOrdersByBuyer(User buyer) {
        return orderRepository.findByBuyer(buyer);
    }

    @Override
    public List<Order> getOrdersBySeller(User seller) {
        return orderRepository.findBySeller(seller);
    }

    @Override
    public Order getOrderById(Long id) {
        return orderRepository.findById(id).orElse(null);
    }

    @Override
    public List<Order> getAllUserOrders(User user) {
        return orderRepository.findByBuyerOrSeller(user, user);
    }

    @Override
    @Transactional
    public void cancelOrder(Long orderId, User operator) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        if (!order.getBuyer().getId().equals(operator.getId()) && !order.getSeller().getId().equals(operator.getId())) {
            throw new RuntimeException("无权操作此订单");
        }

        // 允许取消的状态：PENDING
        if (!"PENDING".equals(order.getStatus())) {
            throw new RuntimeException("当前状态无法取消");
        }

        order.setStatus("CANCELLED");
        orderRepository.save(order);
    }

    @Override
    @Transactional
    public void payOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        if (!"PENDING".equals(order.getStatus())) {
            throw new RuntimeException("订单已支付或已取消");
        }

        order.setStatus("PAID");
        orderRepository.save(order);

        // 更新房源状态为已成交
        House house = order.getHouse();
        if (house != null) {
            house.setStatus("SOLDED");
            houseRepository.save(house);
        }
    }

    @Override
    @Transactional
    public void deleteOrder(Long orderId, User operator) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        if (!order.getBuyer().getId().equals(operator.getId()) && !order.getSeller().getId().equals(operator.getId())) {
            throw new RuntimeException("无权操作此订单");
        }

        // 仅允许删除已取消的订单
        if (!"CANCELLED".equals(order.getStatus())) {
            throw new RuntimeException("只能删除已取消的订单");
        }

        orderRepository.delete(order);
    }
}
