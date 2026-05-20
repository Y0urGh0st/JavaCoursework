package com.shop.onlineshop.service.impl;

import com.shop.onlineshop.dto.request.OrderCreateItemRequest;
import com.shop.onlineshop.dto.request.OrderRequest;
import com.shop.onlineshop.dto.response.MyOrderResponse;
import com.shop.onlineshop.dto.response.OrderResponse;
import com.shop.onlineshop.entity.Category;
import com.shop.onlineshop.entity.Order;
import com.shop.onlineshop.entity.OrderItem;
import com.shop.onlineshop.entity.Product;
import com.shop.onlineshop.entity.User;
import com.shop.onlineshop.exception.ResourceNotFoundException;
import com.shop.onlineshop.repository.OrderItemRepository;
import com.shop.onlineshop.repository.OrderRepository;
import com.shop.onlineshop.repository.ProductRepository;
import com.shop.onlineshop.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderServiceImpl orderService;

    @Test
    void createOrder_shouldCreateOrderWithItemsAndCalculateTotal_whenDataIsValid() {
        String email = "user@example.com";

        User user = User.builder()
                .id(1)
                .firstName("Maria")
                .lastName("Ivanova")
                .email(email)
                .phone("+380991112233")
                .shippingAddress("Kyiv")
                .registeredAt(LocalDateTime.now())
                .build();

        Category category = Category.builder()
                .id(1)
                .name("Мишки")
                .description("Ігрові мишки")
                .build();

        Product product1 = Product.builder()
                .id(10)
                .category(category)
                .name("Logitech G Pro X Superlight")
                .sku("LOGI-001")
                .description("Gaming mouse")
                .specs("Wireless")
                .price(new BigDecimal("4999.99"))
                .discount(BigDecimal.ZERO)
                .imageUrl("mouse1.jpg")
                .inStock(true)
                .createdAt(LocalDateTime.now())
                .build();

        Product product2 = Product.builder()
                .id(20)
                .category(category)
                .name("Razer DeathAdder V3")
                .sku("RAZER-002")
                .description("Gaming mouse")
                .specs("Wired")
                .price(new BigDecimal("2999.50"))
                .discount(BigDecimal.ZERO)
                .imageUrl("mouse2.jpg")
                .inStock(true)
                .createdAt(LocalDateTime.now())
                .build();

        OrderRequest request = OrderRequest.builder()
                .paymentMethod("CARD")
                .status("NEW")
                .items(List.of(
                        OrderCreateItemRequest.builder()
                                .productId(10)
                                .quantity(2)
                                .build(),
                        OrderCreateItemRequest.builder()
                                .productId(20)
                                .quantity(1)
                                .build()
                ))
                .build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(productRepository.findById(10)).thenReturn(Optional.of(product1));
        when(productRepository.findById(20)).thenReturn(Optional.of(product2));

        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            if (order.getId() == null) {
                order.setId(100);
            }
            return order;
        });

        when(orderItemRepository.save(any(OrderItem.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse result = orderService.createOrder(request, email);

        assertNotNull(result);
        assertEquals(100, result.getId());
        assertEquals(1, result.getUserId());
        assertEquals(email, result.getUserEmail());
        assertEquals("CARD", result.getPaymentMethod());
        assertEquals("NEW", result.getStatus());
        assertEquals(new BigDecimal("12999.48"), result.getTotalAmount());

        verify(userRepository, times(1)).findByEmail(email);
        verify(productRepository, times(1)).findById(10);
        verify(productRepository, times(1)).findById(20);
        verify(orderRepository, times(2)).save(any(Order.class));
        verify(orderItemRepository, times(2)).save(any(OrderItem.class));
    }

    @Test
    void createOrder_shouldThrowException_whenUserDoesNotExist() {
        String email = "missing@example.com";

        OrderRequest request = OrderRequest.builder()
                .paymentMethod("CARD")
                .status("NEW")
                .items(List.of(
                        OrderCreateItemRequest.builder()
                                .productId(1)
                                .quantity(1)
                                .build()
                ))
                .build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.createOrder(request, email)
        );

        assertEquals("User not found with email: missing@example.com", exception.getMessage());

        verify(userRepository, times(1)).findByEmail(email);
        verify(orderRepository, never()).save(any(Order.class));
        verify(orderItemRepository, never()).save(any(OrderItem.class));
    }

    @Test
    void createOrder_shouldThrowException_whenProductDoesNotExist() {
        String email = "user@example.com";

        User user = User.builder()
                .id(1)
                .email(email)
                .firstName("Maria")
                .lastName("Ivanova")
                .registeredAt(LocalDateTime.now())
                .build();

        OrderRequest request = OrderRequest.builder()
                .paymentMethod("CARD")
                .status("NEW")
                .items(List.of(
                        OrderCreateItemRequest.builder()
                                .productId(999)
                                .quantity(1)
                                .build()
                ))
                .build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            if (order.getId() == null) {
                order.setId(100);
            }
            return order;
        });
        when(productRepository.findById(999)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.createOrder(request, email)
        );

        assertEquals("Product not found with id: 999", exception.getMessage());

        verify(userRepository, times(1)).findByEmail(email);
        verify(orderRepository, times(1)).save(any(Order.class));
        verify(productRepository, times(1)).findById(999);
        verify(orderItemRepository, never()).save(any(OrderItem.class));
    }

    @Test
    void getMyOrders_shouldReturnOnlyCurrentUsersOrders() {
        String email = "user@example.com";

        User user = User.builder()
                .id(1)
                .email(email)
                .firstName("Maria")
                .lastName("Ivanova")
                .registeredAt(LocalDateTime.now())
                .build();

        Order order1 = Order.builder()
                .id(1)
                .user(user)
                .createdAt(LocalDateTime.now())
                .totalAmount(new BigDecimal("1000.00"))
                .paymentMethod("CARD")
                .status("NEW")
                .statusUpdatedAt(LocalDateTime.now())
                .build();

        Order order2 = Order.builder()
                .id(2)
                .user(user)
                .createdAt(LocalDateTime.now())
                .totalAmount(new BigDecimal("2500.00"))
                .paymentMethod("CASH")
                .status("PROCESSING")
                .statusUpdatedAt(LocalDateTime.now())
                .build();

        when(orderRepository.findByUser_Email(email)).thenReturn(List.of(order1, order2));

        List<OrderResponse> result = orderService.getMyOrders(email);

        assertEquals(2, result.size());
        assertEquals(email, result.get(0).getUserEmail());
        assertEquals(email, result.get(1).getUserEmail());

        verify(orderRepository, times(1)).findByUser_Email(email);
    }

    @Test
    void getMyOrderById_shouldReturnOrderWithItems_whenOrderBelongsToCurrentUser() {
        String email = "user@example.com";

        User user = User.builder()
                .id(1)
                .email(email)
                .firstName("Maria")
                .lastName("Ivanova")
                .registeredAt(LocalDateTime.now())
                .build();

        Category category = Category.builder()
                .id(1)
                .name("Клавіатури")
                .description("Механічні клавіатури")
                .build();

        Product product = Product.builder()
                .id(10)
                .category(category)
                .name("Keychron K8")
                .sku("KEY-001")
                .description("Keyboard")
                .specs("Bluetooth")
                .price(new BigDecimal("3999.99"))
                .discount(BigDecimal.ZERO)
                .imageUrl("keyboard.jpg")
                .inStock(true)
                .createdAt(LocalDateTime.now())
                .build();

        Order order = Order.builder()
                .id(100)
                .user(user)
                .createdAt(LocalDateTime.now())
                .totalAmount(new BigDecimal("7999.98"))
                .paymentMethod("CARD")
                .status("NEW")
                .statusUpdatedAt(LocalDateTime.now())
                .build();

        OrderItem item = OrderItem.builder()
                .id(1)
                .order(order)
                .product(product)
                .quantity(2)
                .unitPrice(new BigDecimal("3999.99"))
                .lineTotal(null)
                .build();

        when(orderRepository.findByIdAndUser_Email(100, email)).thenReturn(Optional.of(order));
        when(orderItemRepository.findByOrder_Id(100)).thenReturn(List.of(item));

        MyOrderResponse result = orderService.getMyOrderById(100, email);

        assertNotNull(result);
        assertEquals(100, result.getId());
        assertEquals(email, result.getUserEmail());
        assertEquals(1, result.getItems().size());
        assertEquals("Keychron K8", result.getItems().get(0).getProductName());
        assertEquals(2, result.getItems().get(0).getQuantity());
        assertEquals(new BigDecimal("7999.98"), result.getItems().get(0).getLineTotal());

        verify(orderRepository, times(1)).findByIdAndUser_Email(100, email);
        verify(orderItemRepository, times(1)).findByOrder_Id(100);
    }

    @Test
    void getMyOrderById_shouldThrowException_whenOrderDoesNotBelongToCurrentUser() {
        Integer orderId = 100;
        String email = "user@example.com";

        when(orderRepository.findByIdAndUser_Email(orderId, email)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.getMyOrderById(orderId, email)
        );

        assertEquals("Order not found for current user with id: 100", exception.getMessage());

        verify(orderRepository, times(1)).findByIdAndUser_Email(orderId, email);
        verify(orderItemRepository, never()).findByOrder_Id(anyInt());
    }
}