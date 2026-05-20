package com.shop.onlineshop.mapper;

import com.shop.onlineshop.dto.response.OrderResponse;
import com.shop.onlineshop.entity.Order;

public class OrderMapper {

    private OrderMapper() {
    }

    public static OrderResponse toResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .userId(order.getUser().getId())
                .userEmail(order.getUser().getEmail())
                .createdAt(order.getCreatedAt())
                .totalAmount(order.getTotalAmount())
                .paymentMethod(order.getPaymentMethod())
                .status(order.getStatus())
                .statusUpdatedAt(order.getStatusUpdatedAt())
                .build();
    }
}