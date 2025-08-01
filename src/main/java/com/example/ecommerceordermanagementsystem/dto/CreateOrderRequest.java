package com.example.ecommerceordermanagementsystem.dto;

import lombok.Data;

import java.util.List;


@Data
public class CreateOrderRequest {

    private String customerName;
    private String customerEmail;
    private List<OrderItemDTO> orderItems;

}
