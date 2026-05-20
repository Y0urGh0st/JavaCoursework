package com.shop.onlineshop.service;

import com.shop.onlineshop.dto.request.UserProfileUpdateRequest;
import com.shop.onlineshop.dto.request.UserRequest;
import com.shop.onlineshop.dto.response.UserResponse;

import java.util.List;

public interface UserService {
    List<UserResponse> getAllUsers();
    UserResponse getUserById(Integer id);
    UserResponse createUser(UserRequest request);
    UserResponse updateUser(Integer id, UserRequest request);
    void deleteUser(Integer id);
    UserResponse getCurrentUser(String email);
    UserResponse updateCurrentUser(String email, UserProfileUpdateRequest request);
}