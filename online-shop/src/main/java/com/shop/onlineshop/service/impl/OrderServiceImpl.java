package com.shop.onlineshop.service.impl;

import com.shop.onlineshop.dto.request.OrderCreateItemRequest;
import com.shop.onlineshop.dto.request.OrderRequest;
import com.shop.onlineshop.dto.response.MyOrderResponse;
import com.shop.onlineshop.dto.response.OrderItemShortResponse;
import com.shop.onlineshop.dto.response.OrderResponse;
import com.shop.onlineshop.entity.Order;
import com.shop.onlineshop.entity.OrderItem;
import com.shop.onlineshop.entity.Product;
import com.shop.onlineshop.entity.User;
import com.shop.onlineshop.exception.ResourceNotFoundException;
import com.shop.onlineshop.mapper.OrderItemMapper;
import com.shop.onlineshop.mapper.OrderMapper;
import com.shop.onlineshop.repository.OrderItemRepository;
import com.shop.onlineshop.repository.OrderRepository;
import com.shop.onlineshop.repository.ProductRepository;
import com.shop.onlineshop.repository.UserRepository;
import com.shop.onlineshop.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(OrderMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Integer id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

        return OrderMapper.toResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse createOrder(OrderRequest request, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

        LocalDateTime now = LocalDateTime.now();

        Order order = Order.builder()
                .user(user)
                .createdAt(now)
                .totalAmount(BigDecimal.ZERO)
                .paymentMethod(request.getPaymentMethod())
                .status(request.getStatus())
                .statusUpdatedAt(now)
                .build();

        Order savedOrder = orderRepository.save(order);

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderCreateItemRequest itemRequest : request.getItems()) {
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product not found with id: " + itemRequest.getProductId()
                    ));

            OrderItem orderItem = OrderItem.builder()
                    .order(savedOrder)
                    .product(product)
                    .quantity(itemRequest.getQuantity())
                    .unitPrice(product.getPrice())
                    .build();

            orderItemRepository.save(orderItem);

            BigDecimal lineTotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(itemRequest.getQuantity()));

            totalAmount = totalAmount.add(lineTotal);
        }

        savedOrder.setTotalAmount(totalAmount);

        return OrderMapper.toResponse(orderRepository.save(savedOrder));
    }


    @Override
    @Transactional
    public void deleteOrder(Integer id) {
        Order existingOrder = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

        orderRepository.delete(existingOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(String email) {
        return orderRepository.findByUser_Email(email)
                .stream()
                .map(OrderMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(Integer id, String status) {
        Order existingOrder = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

        existingOrder.setStatus(status);
        existingOrder.setStatusUpdatedAt(LocalDateTime.now());

        return OrderMapper.toResponse(orderRepository.save(existingOrder));
    }

    @Override
    @Transactional(readOnly = true)
    public MyOrderResponse getMyOrderById(Integer id, String email) {
        Order order = orderRepository.findByIdAndUser_Email(id, email)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found for current user with id: " + id));

        List<OrderItemShortResponse> items = orderItemRepository.findByOrder_Id(order.getId())
                .stream()
                .map(OrderItemMapper::toShortResponse)
                .toList();

        return MyOrderResponse.builder()
                .id(order.getId())
                .userId(order.getUser().getId())
                .userEmail(order.getUser().getEmail())
                .createdAt(order.getCreatedAt())
                .totalAmount(order.getTotalAmount())
                .paymentMethod(order.getPaymentMethod())
                .status(order.getStatus())
                .statusUpdatedAt(order.getStatusUpdatedAt())
                .items(items)
                .build();
    }
}