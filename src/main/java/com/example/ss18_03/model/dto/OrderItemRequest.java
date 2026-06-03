package com.example.ss18_03.model.dto;



import lombok.Data;

@Data
public class OrderItemRequest {
    private Long productId;
    private Integer quantity;
}