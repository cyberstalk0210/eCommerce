package com.example.ecommerceordermanagementsystem.repository;

import com.example.ecommerceordermanagementsystem.entities.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {


}
