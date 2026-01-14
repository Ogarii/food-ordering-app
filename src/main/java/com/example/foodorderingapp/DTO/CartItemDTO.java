package com.example.foodorderingapp.DTO;

import lombok.Data;

@Data
public class CartItemDTO {
    private Long menuItemId;
    private Integer quantity;
}