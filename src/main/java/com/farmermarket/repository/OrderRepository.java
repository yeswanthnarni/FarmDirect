package com.farmermarket.repository;

import com.farmermarket.model.Order;
import com.farmermarket.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByBuyerOrderByOrderedAtDesc(User buyer);

    List<Order> findByStatus(Order.OrderStatus status);

    List<Order> findAllByOrderByOrderedAtDesc();
}
