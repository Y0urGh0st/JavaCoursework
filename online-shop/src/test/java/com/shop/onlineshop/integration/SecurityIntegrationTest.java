package com.shop.onlineshop.integration;

import com.shop.onlineshop.entity.Category;
import com.shop.onlineshop.entity.User;
import com.shop.onlineshop.repository.CategoryRepository;
import com.shop.onlineshop.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SecurityIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        categoryRepository.deleteAll();
        userRepository.deleteAll();

        categoryRepository.saveAll(List.of(
                Category.builder()
                        .name("Мишки")
                        .description("Ігрові мишки")
                        .build(),
                Category.builder()
                        .name("Клавіатури")
                        .description("Механічні клавіатури")
                        .build()
        ));

        userRepository.save(
                User.builder()
                        .firstName("Марія")
                        .lastName("Іванова")
                        .email("user1@example.com")
                        .phone("+380111111111")
                        .shippingAddress("Kyiv")
                        .registeredAt(LocalDateTime.now())
                        .build()
        );
    }

    @Test
    void publicEndpoint_shouldBeAccessible_withoutToken() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk());
    }

    @Test
    void protectedEndpoint_shouldReturnUnauthorized_withoutToken() throws Exception {
        mockMvc.perform(get("/api/orders/my"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void adminEndpoint_shouldReturnForbidden_forRegisteredUser() throws Exception {
        String requestBody = """
                {
                  "name": "Навушники",
                  "description": "Ігрові навушники"
                }
                """;

        mockMvc.perform(post("/api/categories")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_register_user")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminEndpoint_shouldBeAccessible_forAdministrator() throws Exception {
        String requestBody = """
                {
                  "name": "Навушники",
                  "description": "Ігрові навушники"
                }
                """;

        mockMvc.perform(post("/api/categories")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_administrator")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Навушники"));
    }

    @Test
    void userEndpoint_shouldBeAccessible_forRegisteredUser() throws Exception {
        mockMvc.perform(get("/api/orders/my")
                        .with(jwt().jwt(jwt -> jwt
                                        .subject("user1@example.com")
                                        .claim("email", "user1@example.com"))
                                .authorities(new SimpleGrantedAuthority("ROLE_register_user"))))
                .andExpect(status().isOk());
    }
}