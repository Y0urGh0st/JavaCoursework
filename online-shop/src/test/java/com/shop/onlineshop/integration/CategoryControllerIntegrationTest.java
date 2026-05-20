package com.shop.onlineshop.integration;

import com.shop.onlineshop.entity.Category;
import com.shop.onlineshop.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CategoryControllerIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoryRepository categoryRepository;

    @BeforeEach
    void setUp() {
        categoryRepository.deleteAll();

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
    }

    @Test
    void getAllCategories_shouldReturnAllCategories() throws Exception {
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void createCategory_shouldCreateCategory_whenAdministrator() throws Exception {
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
                .andExpect(jsonPath("$.name").value("Навушники"))
                .andExpect(jsonPath("$.description").value("Ігрові навушники"));

        assertEquals(3, categoryRepository.findAll().size());
    }

    @Test
    void createCategory_shouldReturnForbidden_whenRegisteredUser() throws Exception {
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
    void createCategory_shouldReturnConflict_whenCategoryNameAlreadyExists() throws Exception {
        String requestBody = """
                {
                  "name": "Мишки",
                  "description": "Дубль"
                }
                """;

        mockMvc.perform(post("/api/categories")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_administrator")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Category with this name already exists"));
    }

    @Test
    void createCategory_shouldReturnUnauthorized_whenNoToken() throws Exception {
        String requestBody = """
                {
                  "name": "Навушники",
                  "description": "Ігрові навушники"
                }
                """;

        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isUnauthorized());
    }
}