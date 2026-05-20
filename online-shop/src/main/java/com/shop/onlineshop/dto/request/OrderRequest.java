package com.shop.onlineshop.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderRequest {

    @NotBlank(message = "Payment method must not be blank")
    private String paymentMethod;

    @NotBlank(message = "Status must not be blank")
    private String status;

    @Valid
    @NotEmpty(message = "Order items must not be empty")
    private List<OrderCreateItemRequest> items;
}