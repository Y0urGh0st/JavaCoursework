package com.shop.onlineshop.mapper;

import com.shop.onlineshop.dto.response.OrderItemResponse;
import com.shop.onlineshop.dto.response.OrderItemShortResponse;
import com.shop.onlineshop.entity.OrderItem;

import java.math.BigDecimal;

public class OrderItemMapper {

    private OrderItemMapper() {
    }

    public static OrderItemResponse toResponse(OrderItem orderItem) {
        BigDecimal lineTotal = orderItem.getLineTotal();

        if (lineTotal == null && orderItem.getUnitPrice() != null && orderItem.getQuantity() != null) {
            lineTotal = orderItem.getUnitPrice().multiply(BigDecimal.valueOf(orderItem.getQuantity()));
        }

        return OrderItemResponse.builder()
                .id(orderItem.getId())
                .orderId(orderItem.getOrder().getId())
                .productId(orderItem.getProduct().getId())
                .productName(orderItem.getProduct().getName())
                .quantity(orderItem.getQuantity())
                .unitPrice(orderItem.getUnitPrice())
                .lineTotal(lineTotal)
                .build();
    }

    public static OrderItemShortResponse toShortResponse(OrderItem orderItem) {
        BigDecimal lineTotal = orderItem.getLineTotal();

        if (lineTotal == null && orderItem.getUnitPrice() != null && orderItem.getQuantity() != null) {
            lineTotal = orderItem.getUnitPrice().multiply(BigDecimal.valueOf(orderItem.getQuantity()));
        }

        return OrderItemShortResponse.builder()
                .id(orderItem.getId())
                .productId(orderItem.getProduct().getId())
                .productName(orderItem.getProduct().getName())
                .quantity(orderItem.getQuantity())
                .unitPrice(orderItem.getUnitPrice())
                .lineTotal(lineTotal)
                .build();
    }
}