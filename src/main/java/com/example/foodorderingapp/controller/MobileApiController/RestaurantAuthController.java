package com.example.foodorderingapp.controller.MobileApiController;

import com.example.foodorderingapp.model.Restaurant;
import com.example.foodorderingapp.service.RestaurantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/restaurants")
public class RestaurantAuthController {

    private final RestaurantService restaurantService;

    @Autowired
    public RestaurantAuthController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    /**
     * Register a new restaurant
     * POST /api/restaurants/signup
     */
    @PostMapping("/signup")
    public ResponseEntity<?> registerRestaurant(@Valid @RequestBody Restaurant restaurant) {


        if (restaurantService.getRestaurantByEmail(restaurant.getEmail()).isPresent()) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("Email already registered");
        }

        try {
            Restaurant savedRestaurant = restaurantService.createRestaurant(restaurant);
            
            // In real production → NEVER return the password!
            savedRestaurant.setPassword(null);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(savedRestaurant);
            
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error during registration: " + e.getMessage());
        }
    }
}