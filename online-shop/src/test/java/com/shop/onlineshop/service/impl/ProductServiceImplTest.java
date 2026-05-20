package com.shop.onlineshop.service.impl;

import com.shop.onlineshop.dto.request.ProductRequest;
import com.shop.onlineshop.dto.response.ProductResponse;
import com.shop.onlineshop.entity.Category;
import com.shop.onlineshop.entity.Product;
import com.shop.onlineshop.exception.ConflictException;
import com.shop.onlineshop.exception.ResourceNotFoundException;
import com.shop.onlineshop.repository.CategoryRepository;
import com.shop.onlineshop.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    @Test
    void getAllProducts_shouldReturnAllProducts_whenFiltersAreEmpty() {
        Category category = Category.builder()
                .id(1)
                .name("Мишки")
                .description("Ігрові мишки")
                .build();

        Product product1 = Product.builder()
                .id(1)
                .category(category)
                .name("Logitech G Pro X Superlight")
                .sku("LOGI-001")
                .description("Легка ігрова мишка")
                .specs("Wireless")
                .price(new BigDecimal("4999.99"))
                .discount(new BigDecimal("0.00"))
                .imageUrl("mouse1.jpg")
                .inStock(true)
                .createdAt(LocalDateTime.now())
                .build();

        Product product2 = Product.builder()
                .id(2)
                .category(category)
                .name("Razer DeathAdder V3")
                .sku("RAZER-002")
                .description("Ергономічна мишка")
                .specs("Wired")
                .price(new BigDecimal("3499.99"))
                .discount(new BigDecimal("10.00"))
                .imageUrl("mouse2.jpg")
                .inStock(true)
                .createdAt(LocalDateTime.now())
                .build();

        when(productRepository.findAll(any(Specification.class))).thenReturn(List.of(product1, product2));

        List<ProductResponse> result = productService.getAllProducts(null, null, null, null, null);

        assertEquals(2, result.size());
        assertEquals("Logitech G Pro X Superlight", result.get(0).getName());
        assertEquals("Razer DeathAdder V3", result.get(1).getName());
        assertEquals("Мишки", result.get(0).getCategoryName());

        verify(productRepository, times(1)).findAll(any(Specification.class));
    }

    @Test
    void getProductById_shouldReturnProduct_whenProductExists() {
        Integer productId = 1;

        Category category = Category.builder()
                .id(1)
                .name("Клавіатури")
                .description("Механічні клавіатури")
                .build();

        Product product = Product.builder()
                .id(productId)
                .category(category)
                .name("Keychron K8")
                .sku("KEY-001")
                .description("Бездротова клавіатура")
                .specs("TKL, Bluetooth")
                .price(new BigDecimal("3999.99"))
                .discount(new BigDecimal("5.00"))
                .imageUrl("keyboard.jpg")
                .inStock(true)
                .createdAt(LocalDateTime.now())
                .build();

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        ProductResponse result = productService.getProductById(productId);

        assertNotNull(result);
        assertEquals(productId, result.getId());
        assertEquals("Keychron K8", result.getName());
        assertEquals("Клавіатури", result.getCategoryName());

        verify(productRepository, times(1)).findById(productId);
    }

    @Test
    void getProductById_shouldThrowException_whenProductDoesNotExist() {
        Integer productId = 99;

        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> productService.getProductById(productId)
        );

        assertEquals("Product not found with id: 99", exception.getMessage());
        verify(productRepository, times(1)).findById(productId);
    }

    @Test
    void createProduct_shouldCreateProduct_whenDataIsValid() {
        Integer categoryId = 1;

        Category category = Category.builder()
                .id(categoryId)
                .name("Навушники")
                .description("Ігрові навушники")
                .build();

        ProductRequest request = ProductRequest.builder()
                .categoryId(categoryId)
                .name("HyperX Cloud III")
                .sku("HX-001")
                .description("Ігрові навушники")
                .specs("7.1 Surround")
                .price(new BigDecimal("4599.99"))
                .discount(new BigDecimal("0.00"))
                .imageUrl("headset.jpg")
                .inStock(true)
                .createdAt(LocalDateTime.now())
                .build();

        Product savedProduct = Product.builder()
                .id(1)
                .category(category)
                .name("HyperX Cloud III")
                .sku("HX-001")
                .description("Ігрові навушники")
                .specs("7.1 Surround")
                .price(new BigDecimal("4599.99"))
                .discount(new BigDecimal("0.00"))
                .imageUrl("headset.jpg")
                .inStock(true)
                .createdAt(request.getCreatedAt())
                .build();

        when(productRepository.existsBySku(request.getSku())).thenReturn(false);
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));
        when(productRepository.save(any(Product.class))).thenReturn(savedProduct);

        ProductResponse result = productService.createProduct(request);

        assertNotNull(result);
        assertEquals("HyperX Cloud III", result.getName());
        assertEquals("Навушники", result.getCategoryName());
        assertEquals("HX-001", result.getSku());

        verify(productRepository, times(1)).existsBySku(request.getSku());
        verify(categoryRepository, times(1)).findById(categoryId);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void createProduct_shouldThrowConflictException_whenSkuAlreadyExists() {
        ProductRequest request = ProductRequest.builder()
                .categoryId(1)
                .name("Duplicate product")
                .sku("DUP-001")
                .description("Duplicate")
                .specs("Specs")
                .price(new BigDecimal("1000.00"))
                .discount(new BigDecimal("0.00"))
                .imageUrl("duplicate.jpg")
                .inStock(true)
                .createdAt(LocalDateTime.now())
                .build();

        when(productRepository.existsBySku(request.getSku())).thenReturn(true);

        ConflictException exception = assertThrows(
                ConflictException.class,
                () -> productService.createProduct(request)
        );

        assertEquals("Product with this SKU already exists", exception.getMessage());

        verify(productRepository, times(1)).existsBySku(request.getSku());
        verify(categoryRepository, never()).findById(anyInt());
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void createProduct_shouldThrowException_whenCategoryDoesNotExist() {
        ProductRequest request = ProductRequest.builder()
                .categoryId(10)
                .name("New product")
                .sku("NEW-001")
                .description("Description")
                .specs("Specs")
                .price(new BigDecimal("2500.00"))
                .discount(new BigDecimal("0.00"))
                .imageUrl("new.jpg")
                .inStock(true)
                .createdAt(LocalDateTime.now())
                .build();

        when(productRepository.existsBySku(request.getSku())).thenReturn(false);
        when(categoryRepository.findById(request.getCategoryId())).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> productService.createProduct(request)
        );

        assertEquals("Category not found with id: 10", exception.getMessage());

        verify(productRepository, times(1)).existsBySku(request.getSku());
        verify(categoryRepository, times(1)).findById(request.getCategoryId());
        verify(productRepository, never()).save(any(Product.class));
    }
}