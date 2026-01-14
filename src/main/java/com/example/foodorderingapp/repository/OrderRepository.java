package com.example.foodorderingapp.repository;

import com.example.foodorderingapp.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByRestaurantId(Long restaurantId);
    List<Order> findByRestaurantIdAndStatus(Long restaurantId, Order.OrderStatus status);
    List<Order> findByRestaurantIdAndOrderTimeBetween(Long restaurantId, LocalDateTime start, LocalDateTime end);
    Optional<Order> findByOrderNumber(String orderNumber);
}