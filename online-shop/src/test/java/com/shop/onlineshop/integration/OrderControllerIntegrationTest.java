package com.shop.onlineshop.integration;

import com.shop.onlineshop.entity.Category;
import com.shop.onlineshop.entity.Order;
import com.shop.onlineshop.entity.OrderItem;
import com.shop.onlineshop.entity.Product;
import com.shop.onlineshop.entity.User;
import com.shop.onlineshop.repository.CategoryRepository;
import com.shop.onlineshop.repository.OrderItemRepository;
import com.shop.onlineshop.repository.OrderRepository;
import com.shop.onlineshop.repository.ProductRepository;
import com.shop.onlineshop.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class OrderControllerIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private User user1;
    private User user2;
    private Product product1;
    private Product product2;

    @BeforeEach
    void setUp() {
        orderItemRepository.deleteAll();
        orderRepository.deleteAll();
        productRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();

        user1 = userRepository.save(
                User.builder()
                        .firstName("Марія")
                        .lastName("Іванова")
                        .email("user1@example.com")
                        .phone("+380111111111")
                        .shippingAddress("Kyiv")
                        .registeredAt(LocalDateTime.now())
                        .build()
        );

        user2 = userRepository.save(
                User.builder()
                        .firstName("Анна")
                        .lastName("Петренко")
                        .email("user2@example.com")
                        .phone("+380222222222")
                        .shippingAddress("Lviv")
                        .registeredAt(LocalDateTime.now())
                        .build()
        );

        Category category = categoryRepository.save(
                Category.builder()
                        .name("Мишки")
                        .description("Ігрові мишки")
                        .build()
        );

        product1 = productRepository.save(
                Product.builder()
                        .category(category)
                        .name("Logitech G Pro X Superlight")
                        .sku("LOGI-001")
                        .description("Легка ігрова мишка")
                        .specs("Wireless")
                        .price(new BigDecimal("4999.99"))
                        .discount(BigDecimal.ZERO)
                        .imageUrl("mouse1.jpg")
                        .inStock(true)
                        .createdAt(LocalDateTime.now())
                        .build()
        );

        product2 = productRepository.save(
                Product.builder()
                        .category(category)
                        .name("Razer DeathAdder V3")
                        .sku("RAZER-002")
                        .description("Ергономічна мишка")
                        .specs("Wired")
                        .price(new BigDecimal("2999.50"))
                        .discount(BigDecimal.ZERO)
                        .imageUrl("mouse2.jpg")
                        .inStock(true)
                        .createdAt(LocalDateTime.now())
                        .build()
        );
    }

    @Test
    void createOrder_shouldCreateOrderWithItems() throws Exception {
        String requestBody = """
                {
                  "paymentMethod": "CARD",
                  "status": "NEW",
                  "items": [
                    {
                      "productId": %d,
                      "quantity": 2
                    },
                    {
                      "productId": %d,
                      "quantity": 1
                    }
                  ]
                }
                """.formatted(product1.getId(), product2.getId());

        mockMvc.perform(post("/api/orders")
                        .with(jwt().jwt(jwt -> jwt
                                        .subject("user1@example.com")
                                        .claim("email", "user1@example.com"))
                                .authorities(new SimpleGrantedAuthority("ROLE_register_user")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userEmail").value("user1@example.com"))
                .andExpect(jsonPath("$.paymentMethod").value("CARD"))
                .andExpect(jsonPath("$.status").value("NEW"))
                .andExpect(jsonPath("$.totalAmount").value(12999.48));

        mockMvc.perform(get("/api/orders/my")
                        .with(jwt().jwt(jwt -> jwt
                                        .subject("user1@example.com")
                                        .claim("email", "user1@example.com"))
                                .authorities(new SimpleGrantedAuthority("ROLE_register_user"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void getMyOrders_shouldReturnOnlyCurrentUsersOrders() throws Exception {
        Order order1 = orderRepository.save(
                Order.builder()
                        .user(user1)
                        .createdAt(LocalDateTime.now())
                        .totalAmount(new BigDecimal("1000.00"))
                        .paymentMethod("CARD")
                        .status("NEW")
                        .statusUpdatedAt(LocalDateTime.now())
                        .build()
        );

        Order order2 = orderRepository.save(
                Order.builder()
                        .user(user1)
                        .createdAt(LocalDateTime.now())
                        .totalAmount(new BigDecimal("2500.00"))
                        .paymentMethod("CASH")
                        .status("PROCESSING")
                        .statusUpdatedAt(LocalDateTime.now())
                        .build()
        );

        orderRepository.save(
                Order.builder()
                        .user(user2)
                        .createdAt(LocalDateTime.now())
                        .totalAmount(new BigDecimal("999.00"))
                        .paymentMethod("CARD")
                        .status("NEW")
                        .statusUpdatedAt(LocalDateTime.now())
                        .build()
        );

        mockMvc.perform(get("/api/orders/my")
                        .with(jwt().jwt(jwt -> jwt
                                        .subject("user1@example.com")
                                        .claim("email", "user1@example.com"))
                                .authorities(new SimpleGrantedAuthority("ROLE_register_user"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        // just to suppress unused warning in some IDE setups
        if (order1 == null || order2 == null) {
            throw new IllegalStateException();
        }
    }

    @Test
    void getMyOrderById_shouldReturnOrderWithItems() throws Exception {
        Order order = orderRepository.save(
                Order.builder()
                        .user(user1)
                        .createdAt(LocalDateTime.now())
                        .totalAmount(new BigDecimal("7999.98"))
                        .paymentMethod("CARD")
                        .status("NEW")
                        .statusUpdatedAt(LocalDateTime.now())
                        .build()
        );

        orderItemRepository.save(
                OrderItem.builder()
                        .order(order)
                        .product(product1)
                        .quantity(2)
                        .unitPrice(new BigDecimal("3999.99"))
                        .lineTotal(null)
                        .build()
        );

        mockMvc.perform(get("/api/orders/my/{id}", order.getId())
                        .with(jwt().jwt(jwt -> jwt
                                        .subject("user1@example.com")
                                        .claim("email", "user1@example.com"))
                                .authorities(new SimpleGrantedAuthority("ROLE_register_user"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(order.getId()))
                .andExpect(jsonPath("$.userEmail").value("user1@example.com"))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].productName").value("Logitech G Pro X Superlight"))
                .andExpect(jsonPath("$.items[0].quantity").value(2))
                .andExpect(jsonPath("$.items[0].lineTotal").value(7999.98));
    }

    @Test
    void getMyOrderById_shouldReturnNotFound_whenOrderBelongsToAnotherUser() throws Exception {
        Order чужийOrder = orderRepository.save(
                Order.builder()
                        .user(user2)
                        .createdAt(LocalDateTime.now())
                        .totalAmount(new BigDecimal("1500.00"))
                        .paymentMethod("CARD")
                        .status("NEW")
                        .statusUpdatedAt(LocalDateTime.now())
                        .build()
        );

        mockMvc.perform(get("/api/orders/my/{id}", чужийOrder.getId())
                        .with(jwt().jwt(jwt -> jwt
                                        .subject("user1@example.com")
                                        .claim("email", "user1@example.com"))
                                .authorities(new SimpleGrantedAuthority("ROLE_register_user"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void createOrder_shouldReturnUnauthorized_whenNoToken() throws Exception {
        String requestBody = """
                {
                  "paymentMethod": "CARD",
                  "status": "NEW",
                  "items": [
                    {
                      "productId": %d,
                      "quantity": 1
                    }
                  ]
                }
                """.formatted(product1.getId());

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isUnauthorized());
    }
}