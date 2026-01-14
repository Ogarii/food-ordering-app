package com.example.foodorderingapp.DTO;

import com.example.foodorderingapp.model.Order;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderDTO {
    private Long id;
    private String orderNumber;
    private Long restaurantId;
    private String restaurantName;
    private String customerName;
    private String customerPhone;
    private String customerAddress;
    private String customerEmail;
    private Order.OrderStatus status;
    private BigDecimal totalAmount;
    private String specialInstructions;
    private LocalDateTime orderTime;
    private LocalDateTime estimatedDeliveryTime;
    private List<OrderItemDTO> items;
}