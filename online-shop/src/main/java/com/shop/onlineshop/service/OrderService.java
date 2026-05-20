package com.shop.onlineshop.service;

import com.shop.onlineshop.dto.request.OrderRequest;
import com.shop.onlineshop.dto.response.MyOrderResponse;
import com.shop.onlineshop.dto.response.OrderResponse;

import java.util.List;

public interface OrderService {
    List<OrderResponse> getAllOrders();
    OrderResponse getOrderById(Integer id);
    OrderResponse createOrder(OrderRequest request, String email);
    void deleteOrder(Integer id);
    OrderResponse updateOrderStatus(Integer id, String status);
    List<OrderResponse> getMyOrders(String email);
    MyOrderResponse getMyOrderById(Integer id, String email);
}