package com.example.foodorderingapp.controller;

import com.example.foodorderingapp.model.MenuItem;
import com.example.foodorderingapp.model.Order;
import com.example.foodorderingapp.model.Restaurant;
import com.example.foodorderingapp.repository.MenuItemRepository;
import com.example.foodorderingapp.service.MenuService;
import com.example.foodorderingapp.service.OrderService;
import com.example.foodorderingapp.service.RestaurantService;
import com.example.foodorderingapp.util.FileUploadUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.RequestContextUtils;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/restaurant")
public class RestaurantController {

    @Autowired
    private RestaurantService restaurantService;

    @Autowired
    private MenuService menuService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private MenuItemRepository menuItemRepository;

    @GetMapping("/login")
    public String showLoginPage(HttpServletRequest request, Model model) {
        // Check for flash messages
        var flashMap = RequestContextUtils.getInputFlashMap(request);
        if (flashMap != null) {
            if (flashMap.containsKey("success")) {
                model.addAttribute("success", flashMap.get("success"));
            }
            if (flashMap.containsKey("error")) {
                model.addAttribute("error", flashMap.get("error"));
            }
        }
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        HttpSession session,
                        Model model,
                        RedirectAttributes redirectAttributes) {
        Optional<Restaurant> restaurant = restaurantService.login(email, password);

        if (restaurant.isPresent()) {
            session.setAttribute("restaurantId", restaurant.get().getId());
            session.setAttribute("restaurantName", restaurant.get().getName());
            redirectAttributes.addFlashAttribute("success", "Login successful!");
            return "redirect:/restaurant/dashboard";
        } else {
            model.addAttribute("error", "Invalid email or password");
            return "login";
        }
    }

    @GetMapping("/dashboard")
    public String showDashboard(HttpSession session, Model model, HttpServletRequest request) {
        Long restaurantId = (Long) session.getAttribute("restaurantId");

        if (restaurantId == null) {
            return "redirect:/restaurant/login";
        }

        // Check for flash messages
        var flashMap = RequestContextUtils.getInputFlashMap(request);
        if (flashMap != null) {
            if (flashMap.containsKey("success")) {
                model.addAttribute("success", flashMap.get("success"));
            }
        }

        Restaurant restaurant = restaurantService.getRestaurantById(restaurantId)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        List<Order> recentOrders = orderService.getOrdersByRestaurant(restaurantId);
        List<MenuItem> menuItems = menuService.getMenuByRestaurant(restaurantId);

        long pendingOrders = recentOrders.stream()
                .filter(o -> o.getStatus() == Order.OrderStatus.PENDING)
                .count();

        model.addAttribute("restaurant", restaurant);
        model.addAttribute("totalOrders", recentOrders.size());
        model.addAttribute("pendingOrders", pendingOrders);
        model.addAttribute("totalMenuItems", menuItems.size());
        model.addAttribute("recentOrders", recentOrders);

        return "dashboard";
    }

    @GetMapping("/menu")
    public String showMenu(HttpSession session, Model model, HttpServletRequest request) {
        Long restaurantId = (Long) session.getAttribute("restaurantId");

        if (restaurantId == null) {
            return "redirect:/restaurant/login";
        }

        // Check for flash messages
        var flashMap = RequestContextUtils.getInputFlashMap(request);
        if (flashMap != null) {
            if (flashMap.containsKey("success")) {
                model.addAttribute("success", flashMap.get("success"));
            }
            if (flashMap.containsKey("error")) {
                model.addAttribute("error", flashMap.get("error"));
            }
        }

        Restaurant restaurant = restaurantService.getRestaurantById(restaurantId)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        List<MenuItem> menuItems = menuService.getMenuByRestaurant(restaurantId);
        model.addAttribute("restaurant", restaurant);
        model.addAttribute("menuItems", menuItems);
        return "menu";
    }

    @GetMapping("/menu/add")
    public String showAddMenuItemForm(HttpSession session, Model model, HttpServletRequest request) {
        Long restaurantId = (Long) session.getAttribute("restaurantId");

        if (restaurantId == null) {
            return "redirect:/restaurant/login";
        }

        // Check for flash messages
        var flashMap = RequestContextUtils.getInputFlashMap(request);
        if (flashMap != null) {
            if (flashMap.containsKey("error")) {
                model.addAttribute("error", flashMap.get("error"));
            }
        }

        model.addAttribute("menuItem", new MenuItem());
        return "add-item";
    }

    @PostMapping("/menu/add")
    public String addMenuItem(@ModelAttribute MenuItem menuItem,
                              @RequestParam("image") MultipartFile imageFile,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {

        Long restaurantId = (Long) session.getAttribute("restaurantId");
        if (restaurantId == null) {
            return "redirect:/restaurant/login";
        }

        try {
            // Validate image
            if (!FileUploadUtil.isValidImageFile(imageFile)) {
                redirectAttributes.addFlashAttribute("error", "Please upload a valid image file (JPG, PNG, GIF)");
                return "redirect:/restaurant/menu/add";
            }

            // Validate file size (10MB)
            if (imageFile.getSize() > 10 * 1024 * 1024) {
                redirectAttributes.addFlashAttribute("error", "Image size must be less than 10MB");
                return "redirect:/restaurant/menu/add";
            }

            // Save image file
            String uploadDir = System.getProperty("user.dir") + "/uploads/menu-images/";
            String filename = FileUploadUtil.saveFile(uploadDir, imageFile);

            // Set image URL
            menuItem.setImageUrl("/images/" + filename);

            // Save menu item
            menuService.addMenuItem(restaurantId, menuItem);

            redirectAttributes.addFlashAttribute("success", "Menu item added successfully!");

        } catch (IOException e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Failed to upload image: " + e.getMessage());
            return "redirect:/restaurant/menu/add";
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Error adding menu item: " + e.getMessage());
            return "redirect:/restaurant/menu/add";
        }

        return "redirect:/restaurant/menu";
    }

    @GetMapping("/menu/{id}/edit")
    public String showEditMenuItemForm(@PathVariable Long id,
                                       HttpSession session,
                                       Model model,
                                       HttpServletRequest request,
                                       RedirectAttributes redirectAttributes) { // FIXED: Added redirectAttributes parameter
        Long restaurantId = (Long) session.getAttribute("restaurantId");

        if (restaurantId == null) {
            return "redirect:/restaurant/login";
        }

        MenuItem menuItem = menuItemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Menu item not found"));

        // Verify that this menu item belongs to the logged-in restaurant
        if (!menuItem.getRestaurant().getId().equals(restaurantId)) {
            redirectAttributes.addFlashAttribute("error", "You don't have permission to edit this item");
            return "redirect:/restaurant/menu";
        }

        // Check for flash messages
        var flashMap = RequestContextUtils.getInputFlashMap(request);
        if (flashMap != null) {
            if (flashMap.containsKey("error")) {
                model.addAttribute("error", flashMap.get("error"));
            }
        }

        model.addAttribute("menuItem", menuItem);
        return "edit-item";
    }

    @PostMapping("/menu/{id}/edit")
    public String updateMenuItem(@PathVariable Long id,
                                 @ModelAttribute MenuItem menuItem,
                                 @RequestParam(value = "image", required = false) MultipartFile imageFile,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        Long restaurantId = (Long) session.getAttribute("restaurantId");

        if (restaurantId == null) {
            return "redirect:/restaurant/login";
        }

        try {
            MenuItem existingItem = menuItemRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Menu item not found"));

            // Verify ownership
            if (!existingItem.getRestaurant().getId().equals(restaurantId)) {
                redirectAttributes.addFlashAttribute("error", "You don't have permission to edit this item");
                return "redirect:/restaurant/menu";
            }

            // Update image if new one is provided
            if (imageFile != null && !imageFile.isEmpty()) {
                if (!FileUploadUtil.isValidImageFile(imageFile)) {
                    redirectAttributes.addFlashAttribute("error", "Please upload a valid image file (JPG, PNG, GIF)");
                    return "redirect:/restaurant/menu/" + id + "/edit";
                }

                // Validate file size (10MB)
                if (imageFile.getSize() > 10 * 1024 * 1024) {
                    redirectAttributes.addFlashAttribute("error", "Image size must be less than 10MB");
                    return "redirect:/restaurant/menu/" + id + "/edit";
                }

                // Save new image file
                String uploadDir = System.getProperty("user.dir") + "/uploads/menu-images/";
                String filename = FileUploadUtil.saveFile(uploadDir, imageFile);
                menuItem.setImageUrl("/images/" + filename);
            } else {
                // Keep existing image
                menuItem.setImageUrl(existingItem.getImageUrl());
            }

            // Update menu item
            menuService.updateMenuItem(id, menuItem);
            redirectAttributes.addFlashAttribute("success", "Menu item updated successfully!");

        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "Failed to upload image: " + e.getMessage());
            return "redirect:/restaurant/menu/" + id + "/edit";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating menu item: " + e.getMessage());
            return "redirect:/restaurant/menu/" + id + "/edit";
        }

        return "redirect:/restaurant/menu";
    }

    @PostMapping("/menu/{id}/delete")
    public String deleteMenuItem(@PathVariable Long id,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        Long restaurantId = (Long) session.getAttribute("restaurantId");

        if (restaurantId == null) {
            return "redirect:/restaurant/login";
        }

        try {
            MenuItem menuItem = menuItemRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Menu item not found"));

            // Verify ownership
            if (!menuItem.getRestaurant().getId().equals(restaurantId)) {
                redirectAttributes.addFlashAttribute("error", "You don't have permission to delete this item");
                return "redirect:/restaurant/menu";
            }

            // Delete the menu item
            menuService.deleteMenuItem(id);
            redirectAttributes.addFlashAttribute("success", "Menu item deleted successfully!");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting menu item: " + e.getMessage());
        }

        return "redirect:/restaurant/menu";
    }

    @GetMapping("/orders")
    public String showOrders(HttpSession session, Model model, HttpServletRequest request) {
        Long restaurantId = (Long) session.getAttribute("restaurantId");

        if (restaurantId == null) {
            return "redirect:/restaurant/login";
        }

        // Check for flash messages
        var flashMap = RequestContextUtils.getInputFlashMap(request);
        if (flashMap != null) {
            if (flashMap.containsKey("success")) {
                model.addAttribute("success", flashMap.get("success"));
            }
        }

        List<Order> orders = orderService.getOrdersByRestaurant(restaurantId);
        model.addAttribute("orders", orders);
        return "orders";
    }

    @PostMapping("/orders/{id}/update-status")
    public String updateOrderStatus(@PathVariable Long id,
                                    @RequestParam Order.OrderStatus status,
                                    HttpSession session,
                                    RedirectAttributes redirectAttributes) {
        Long restaurantId = (Long) session.getAttribute("restaurantId");

        if (restaurantId == null) {
            return "redirect:/restaurant/login";
        }

        try {
            orderService.updateOrderStatus(id, status);
            redirectAttributes.addFlashAttribute("success", "Order status updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update order status: " + e.getMessage());
        }

        return "redirect:/restaurant/orders";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        redirectAttributes.addFlashAttribute("success", "Logged out successfully!");
        return "redirect:/restaurant/login";
    }
}