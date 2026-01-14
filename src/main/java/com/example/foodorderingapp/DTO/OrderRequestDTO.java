package com.example.foodorderingapp.DTO;

import com.example.foodorderingapp.DTO.CartItemDTO;
import lombok.Data;
import java.util.List;

@Data
public class OrderRequestDTO {

    private String customerName;

    private String customerPhone;

    private String customerAddress;

    private String customerEmail;

    private String specialInstructions;

    private List<CartItemDTO> items;
}