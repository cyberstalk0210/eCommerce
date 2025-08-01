package com.example.ecommerceordermanagementsystem.mapper;

import com.example.ecommerceordermanagementsystem.dto.OrderResponse;
import com.example.ecommerceordermanagementsystem.entities.Order;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {OrderItemMapper.class})
public interface OrderMapper {
    OrderResponse toOrderResponse(Order order);
}
