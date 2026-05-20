package com.shop.onlineshop.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MyOrderResponse {
    private Integer id;
    private Integer userId;
    private String userEmail;
    private LocalDateTime createdAt;
    private BigDecimal totalAmount;
    private String paymentMethod;
    private String status;
    private LocalDateTime statusUpdatedAt;
    private List<OrderItemShortResponse> items;
}