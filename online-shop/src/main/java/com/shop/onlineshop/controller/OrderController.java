package com.shop.onlineshop.controller;

import com.shop.onlineshop.dto.request.OrderRequest;
import com.shop.onlineshop.dto.request.OrderStatusUpdateRequest;
import com.shop.onlineshop.dto.response.MyOrderResponse;
import com.shop.onlineshop.dto.response.OrderResponse;
import com.shop.onlineshop.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.oauth2.jwt.Jwt;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    @PreAuthorize("hasRole('administrator')")
    public List<OrderResponse> getAllOrders() {
        return orderService.getAllOrders();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('administrator')")
    public OrderResponse getOrderById(@PathVariable Integer id) {
        return orderService.getOrderById(id);
    }

    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('register_user', 'administrator')")
    public List<OrderResponse> getMyOrders(@AuthenticationPrincipal Jwt jwt) {
        return orderService.getMyOrders(jwt.getClaimAsString("email"));
    }

    @GetMapping("/my/{id}")
    @PreAuthorize("hasAnyRole('register_user', 'administrator')")
    public MyOrderResponse getMyOrderById(
            @PathVariable Integer id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return orderService.getMyOrderById(id, jwt.getClaimAsString("email"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(
            @RequestBody @Valid OrderRequest request,
            @org.springframework.security.core.annotation.AuthenticationPrincipal Jwt jwt
    ) {
        return orderService.createOrder(request, jwt.getClaimAsString("email"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('administrator')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOrder(@PathVariable Integer id) {
        orderService.deleteOrder(id);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('administrator')")
    public OrderResponse updateOrderStatus(
            @PathVariable Integer id,
            @RequestBody @Valid OrderStatusUpdateRequest request
    ) {
        return orderService.updateOrderStatus(id, request.getStatus());
    }
}