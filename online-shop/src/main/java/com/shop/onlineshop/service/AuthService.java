package com.shop.onlineshop.service;

import com.shop.onlineshop.dto.request.RegisterRequest;
import com.shop.onlineshop.dto.response.UserResponse;

public interface AuthService {
    UserResponse register(RegisterRequest request);
    void changePassword(String email, String newPassword);
}