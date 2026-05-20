package com.shop.onlineshop.mapper;

import com.shop.onlineshop.dto.response.ProductResponse;
import com.shop.onlineshop.entity.Product;

public class ProductMapper {

    private ProductMapper() {
    }

    public static ProductResponse toResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .categoryName(product.getCategory().getName())
                .name(product.getName())
                .sku(product.getSku())
                .description(product.getDescription())
                .specs(product.getSpecs())
                .price(product.getPrice())
                .discount(product.getDiscount())
                .imageUrl(product.getImageUrl())
                .inStock(product.getInStock())
                .build();
    }
}