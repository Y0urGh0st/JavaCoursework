package com.shop.onlineshop.mapper;

import com.shop.onlineshop.dto.request.CategoryRequest;
import com.shop.onlineshop.dto.response.CategoryResponse;
import com.shop.onlineshop.entity.Category;

public class CategoryMapper {

    private CategoryMapper() {
    }

    public static CategoryResponse toResponse(Category category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .build();
    }

    public static Category toEntity(CategoryRequest request) {
        return Category.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();
    }
}