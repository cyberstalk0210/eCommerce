package com.example.ecommerceordermanagementsystem.mapper;

import com.example.ecommerceordermanagementsystem.dto.OrderItemResponse;
import com.example.ecommerceordermanagementsystem.entities.OrderItem;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderItemMapper {


    OrderItemResponse toOrderItemResponse(OrderItem orderItem);
}
