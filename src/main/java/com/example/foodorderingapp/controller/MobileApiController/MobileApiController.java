package com.example.foodorderingapp.controller.MobileApiController;

import com.example.foodorderingapp.DTO.OrderRequestDTO;
import com.example.foodorderingapp.model.MenuItem;
import com.example.foodorderingapp.model.Order;
import com.example.foodorderingapp.model.OrderItem;
import com.example.foodorderingapp.service.MenuService;
import com.example.foodorderingapp.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class MobileApiController {
    
    @Autowired
    private MenuService menuService;
    
    @Autowired
    private OrderService orderService;
    
    // Get available restaurants
    @GetMapping("/restaurants")
    public ResponseEntity<?> getRestaurants() {
        // For simplicity, return dummy data
        // In real app, use restaurant service
        return ResponseEntity.ok().body("""
            [
                {"id": 1, "name": "Pizza Palace", "description": "Best pizza in town"},
                {"id": 2, "name": "Burger Barn", "description": "Juicy burgers and fries"},
                {"id": 3, "name": "Sushi Spot", "description": "Fresh sushi and Japanese cuisine"}
            ]
            """);
    }
    
    // Get menu for a specific restaurant
    @GetMapping("/restaurants/{restaurantId}/menu")
    public ResponseEntity<?> getRestaurantMenu(@PathVariable Long restaurantId) {
        List<MenuItem> menuItems = menuService.getAvailableMenuByRestaurant(restaurantId);
        return ResponseEntity.ok(menuItems);
    }
    
    // Create new order
    @PostMapping("/restaurants/{restaurantId}/order")
    public ResponseEntity<?> createOrder(@PathVariable Long restaurantId,
                                        @RequestBody OrderRequestDTO orderRequest) {
        try {
            Order order = new Order();
            order.setCustomerName(orderRequest.getCustomerName());
            order.setCustomerPhone(orderRequest.getCustomerPhone());
            order.setCustomerAddress(orderRequest.getCustomerAddress());
            order.setCustomerEmail(orderRequest.getCustomerEmail());
            order.setSpecialInstructions(orderRequest.getSpecialInstructions());
            
            List<OrderItem> orderItems = new ArrayList<>();
            for (var cartItem : orderRequest.getItems()) {
                OrderItem orderItem = new OrderItem();
                MenuItem menuItem = new MenuItem();
                menuItem.setId(cartItem.getMenuItemId());
                orderItem.setMenuItem(menuItem);
                orderItem.setQuantity(cartItem.getQuantity());
                orderItems.add(orderItem);
            }
            
            Order createdOrder = orderService.createOrder(restaurantId, order, orderItems);
            return ResponseEntity.ok(createdOrder);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error creating order: " + e.getMessage());
        }
    }
    
    // Get order status
    @GetMapping("/orders/{orderNumber}")
    public ResponseEntity<?> getOrderStatus(@PathVariable String orderNumber) {
        // In real app, implement this
        return ResponseEntity.ok().body("""
            {"orderNumber": "%s", "status": "PREPARING", "estimatedTime": "30 minutes"}
            """.formatted(orderNumber));
    }
    
    // Health check endpoint
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("API is running");
    }
}