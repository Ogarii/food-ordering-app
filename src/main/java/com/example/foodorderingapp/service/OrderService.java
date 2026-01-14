package com.example.foodorderingapp.service;

import com.example.foodorderingapp.model.MenuItem;
import com.example.foodorderingapp.model.Order;
import com.example.foodorderingapp.model.OrderItem;
import com.example.foodorderingapp.model.Restaurant;
import com.example.foodorderingapp.repository.MenuItemRepository;
import com.example.foodorderingapp.repository.OrderRepository;
import com.example.foodorderingapp.repository.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private RestaurantRepository restaurantRepository;
    
    @Autowired
    private MenuItemRepository menuItemRepository;
    
    @Transactional
    public Order createOrder(Long restaurantId, Order order, List<OrderItem> orderItems) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));
        
        order.setRestaurant(restaurant);
        order.setOrderNumber(generateOrderNumber());
        order.setOrderTime(LocalDateTime.now());
        order.setStatus(Order.OrderStatus.PENDING);
        
        // Calculate total
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem item : orderItems) {
            MenuItem menuItem = menuItemRepository.findById(item.getMenuItem().getId())
                    .orElseThrow(() -> new RuntimeException("Menu item not found"));
            
            item.setOrder(order);
            item.setMenuItem(menuItem);
            item.setPrice(menuItem.getPrice());
            total = total.add(menuItem.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }
        
        order.setTotalAmount(total);
        order.setOrderItems(orderItems);
        
        return orderRepository.save(order);
    }
    
    public List<Order> getOrdersByRestaurant(Long restaurantId) {
        return orderRepository.findByRestaurantId(restaurantId);
    }
    
    public List<Order> getOrdersByRestaurantAndStatus(Long restaurantId, Order.OrderStatus status) {
        return orderRepository.findByRestaurantIdAndStatus(restaurantId, status);
    }
    
    public Optional<Order> getOrder(Long id) {
        return orderRepository.findById(id);
    }
    
    public Order updateOrderStatus(Long id, Order.OrderStatus status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        
        order.setStatus(status);
        
        if (status == Order.OrderStatus.CONFIRMED) {
            order.setEstimatedDeliveryTime(LocalDateTime.now().plusMinutes(45));
        }
        
        return orderRepository.save(order);
    }
    
    private String generateOrderNumber() {
        return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}