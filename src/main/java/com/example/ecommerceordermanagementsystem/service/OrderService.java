package com.example.ecommerceordermanagementsystem.service;

import com.example.ecommerceordermanagementsystem.dto.*;
import com.example.ecommerceordermanagementsystem.entities.Order;
import com.example.ecommerceordermanagementsystem.entities.OrderItem;
import com.example.ecommerceordermanagementsystem.entities.Product;
import com.example.ecommerceordermanagementsystem.entities.enums.OrderStatus;
import com.example.ecommerceordermanagementsystem.exceptions.InsufficientStockException;
import com.example.ecommerceordermanagementsystem.exceptions.ProductNotFoundException;
import com.example.ecommerceordermanagementsystem.mapper.OrderItemMapper;
import com.example.ecommerceordermanagementsystem.mapper.OrderMapper;
import com.example.ecommerceordermanagementsystem.repository.OrderItemRepository;
import com.example.ecommerceordermanagementsystem.repository.OrderRepository;
import com.example.ecommerceordermanagementsystem.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository,
                        OrderItemRepository orderItemRepository,
                        OrderItemMapper orderItemMapper,
                        OrderMapper orderMapper) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.orderItemRepository = orderItemRepository;
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
    }

    @Transactional
    public ApiResponse<?> createOrder(CreateOrderRequest request) {
        if (!request.getCustomerEmail().matches("^[\\w.-]+@[\\w.-]+\\.\\w{2,}$")) {
            throw new IllegalArgumentException("Invalid email format");
        }

        Order order = new Order();
        order.setCustomerName(request.getCustomerName());
        order.setCustomerEmail(request.getCustomerEmail());
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);

        Set<Long> usedProductIds = new HashSet<>();
        BigDecimal totalOrderAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        order.setOrderItems(orderItems);
        order.setTotalAmount(totalOrderAmount);
        order = orderRepository.save(order);

        List<OrderItemResponse> itemResponses = new ArrayList<>();

        for (OrderItemDTO itemDTO : request.getOrderItems()) {
            Long productId = itemDTO.getProductId();

            if (!usedProductIds.add(productId)) {
                throw new IllegalArgumentException("Duplicate product in order: ID " + productId);
            }

            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new ProductNotFoundException("Product not found: ID " + productId));

            if (product.getStock() == 0) {
                throw new InsufficientStockException("Product out of stock: " + product.getProductName());
            }

            if (product.getStock() < itemDTO.getQuantity()) {
                throw new InsufficientStockException("Not enough stock for product: " + product.getProductName());
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(itemDTO.getQuantity());
            orderItem.setUnitPrice(product.getPrice());
            orderItem.setTotalPrice(product.getPrice().multiply(BigDecimal.valueOf(itemDTO.getQuantity())));

            product.setStock(product.getStock() - itemDTO.getQuantity());

            orderItems.add(orderItem);
            orderItemRepository.save(orderItem);
            productRepository.save(product);

            totalOrderAmount = totalOrderAmount.add(orderItem.getTotalPrice());

            itemResponses.add(orderItemMapper.toOrderItemResponse(orderItem));
        }

        order.setOrderItems(orderItems);
        order.setTotalAmount(totalOrderAmount);
        orderRepository.save(order);

        OrderResponse orderResponse = orderMapper.toOrderResponse(order);
        orderResponse.setOrderItems(itemResponses);

        return new ApiResponse<>(true, "Successfully added", orderResponse);
    }

    @Transactional
    public ApiResponse<?> cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: ID " + orderId));

        if (!order.getStatus().equals(OrderStatus.PENDING)) {
            return new ApiResponse<>(false, "Only orders with PENDING status can be cancelled", null);
        }

        List<OrderItem> orderItems = order.getOrderItems();
        for (OrderItem item : orderItems) {
            Product product = item.getProduct();
            product.setStock(product.getStock() + item.getQuantity());
            productRepository.save(product);
        }

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);

        return new ApiResponse<>(true, "Order cancelled and stock restored", 200);
    }
}
