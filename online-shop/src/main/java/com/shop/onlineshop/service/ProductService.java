package com.shop.onlineshop.service;

import com.shop.onlineshop.dto.request.ProductRequest;
import com.shop.onlineshop.dto.response.ProductResponse;

import java.math.BigDecimal;
import java.util.List;

public interface ProductService {
    List<ProductResponse> getAllProducts(
            String categoryName,
            String name,
            Boolean inStock,
            BigDecimal minPrice,
            BigDecimal maxPrice
    );
    ProductResponse getProductById(Integer id);
    ProductResponse createProduct(ProductRequest request);
    ProductResponse updateProduct(Integer id, ProductRequest request);
    void deleteProduct(Integer id);
}