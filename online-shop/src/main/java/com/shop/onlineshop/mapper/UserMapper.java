package com.shop.onlineshop.mapper;

import com.shop.onlineshop.dto.response.UserResponse;
import com.shop.onlineshop.entity.User;

public class UserMapper {

    private UserMapper() {
    }

    public static UserResponse toResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .shippingAddress(user.getShippingAddress())
                .registeredAt(user.getRegisteredAt())
                .build();
    }
}