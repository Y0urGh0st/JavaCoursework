package com.shop.onlineshop.integration;

import com.shop.onlineshop.entity.Category;
import com.shop.onlineshop.entity.Product;
import com.shop.onlineshop.repository.CategoryRepository;
import com.shop.onlineshop.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ProductControllerIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private Category savedCategory;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
        categoryRepository.deleteAll();

        savedCategory = categoryRepository.save(
                Category.builder()
                        .name("Мишки")
                        .description("Ігрові мишки")
                        .build()
        );

        productRepository.saveAll(List.of(
                Product.builder()
                        .category(savedCategory)
                        .name("Logitech G Pro X Superlight")
                        .sku("LOGI-001")
                        .description("Легка ігрова мишка")
                        .specs("Wireless")
                        .price(new BigDecimal("4999.99"))
                        .discount(new BigDecimal("0.00"))
                        .imageUrl("mouse1.jpg")
                        .inStock(true)
                        .createdAt(LocalDateTime.now())
                        .build(),
                Product.builder()
                        .category(savedCategory)
                        .name("Razer DeathAdder V3")
                        .sku("RAZER-002")
                        .description("Ергономічна мишка")
                        .specs("Wired")
                        .price(new BigDecimal("3499.99"))
                        .discount(new BigDecimal("10.00"))
                        .imageUrl("mouse2.jpg")
                        .inStock(true)
                        .createdAt(LocalDateTime.now())
                        .build()
        ));
    }

    @Test
    void getAllProducts_shouldReturnAllProducts() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getProductById_shouldReturnProductDetails() throws Exception {
        Integer productId = productRepository.findAll().get(0).getId();

        mockMvc.perform(get("/api/products/{id}", productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(productId))
                .andExpect(jsonPath("$.name").exists())
                .andExpect(jsonPath("$.sku").exists());
    }

    @Test
    void createProduct_shouldCreateProduct_whenAdministrator() throws Exception {
        String requestBody = """
                {
                  "categoryId": %d,
                  "name": "HyperX Pulsefire Haste 2",
                  "sku": "HYPERX-003",
                  "description": "Ігрова мишка",
                  "specs": "Wireless",
                  "price": 2899.99,
                  "discount": 0.00,
                  "imageUrl": "mouse3.jpg",
                  "inStock": true,
                  "createdAt": "2026-05-10T20:00:00"
                }
                """.formatted(savedCategory.getId());

        mockMvc.perform(post("/api/products")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_administrator")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("HyperX Pulsefire Haste 2"))
                .andExpect(jsonPath("$.sku").value("HYPERX-003"));

        assertEquals(3, productRepository.findAll().size());
    }

    @Test
    void createProduct_shouldReturnForbidden_whenRegisteredUser() throws Exception {
        String requestBody = """
                {
                  "categoryId": %d,
                  "name": "HyperX Pulsefire Haste 2",
                  "sku": "HYPERX-003",
                  "description": "Ігрова мишка",
                  "specs": "Wireless",
                  "price": 2899.99,
                  "discount": 0.00,
                  "imageUrl": "mouse3.jpg",
                  "inStock": true,
                  "createdAt": "2026-05-10T20:00:00"
                }
                """.formatted(savedCategory.getId());

        mockMvc.perform(post("/api/products")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_register_user")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isForbidden());
    }

    @Test
    void createProduct_shouldReturnConflict_whenSkuAlreadyExists() throws Exception {
        String requestBody = """
                {
                  "categoryId": %d,
                  "name": "Duplicate product",
                  "sku": "LOGI-001",
                  "description": "Дубль",
                  "specs": "Specs",
                  "price": 1000.00,
                  "discount": 0.00,
                  "imageUrl": "duplicate.jpg",
                  "inStock": true,
                  "createdAt": "2026-05-10T20:00:00"
                }
                """.formatted(savedCategory.getId());

        mockMvc.perform(post("/api/products")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_administrator")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict());
    }

    @Test
    void createProduct_shouldReturnUnauthorized_whenNoToken() throws Exception {
        String requestBody = """
                {
                  "categoryId": %d,
                  "name": "HyperX Pulsefire Haste 2",
                  "sku": "HYPERX-003",
                  "description": "Ігрова мишка",
                  "specs": "Wireless",
                  "price": 2899.99,
                  "discount": 0.00,
                  "imageUrl": "mouse3.jpg",
                  "inStock": true,
                  "createdAt": "2026-05-10T20:00:00"
                }
                """.formatted(savedCategory.getId());

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isUnauthorized());
    }
}