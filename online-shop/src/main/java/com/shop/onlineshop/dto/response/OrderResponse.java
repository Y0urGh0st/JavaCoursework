package com.shop.onlineshop.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponse {

    private Integer id;
    private Integer userId;
    private String userEmail;
    private LocalDateTime createdAt;
    private BigDecimal totalAmount;
    private String paymentMethod;
    private String status;
    private LocalDateTime statusUpdatedAt;
}