package org.example.zufangzi.repository;

import org.example.zufangzi.model.Order;
import org.example.zufangzi.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByBuyer(User buyer);
    List<Order> findBySeller(User seller);
    List<Order> findByBuyerOrSeller(User buyer, User seller);
}
