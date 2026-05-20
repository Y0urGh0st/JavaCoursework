package com.shop.onlineshop.controller;

import com.shop.onlineshop.dto.request.ChangePasswordRequest;
import com.shop.onlineshop.dto.request.UserProfileUpdateRequest;
import com.shop.onlineshop.dto.request.UserRequest;
import com.shop.onlineshop.dto.response.UserResponse;
import com.shop.onlineshop.service.AuthService;
import com.shop.onlineshop.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final AuthService authService;
    @GetMapping
    @PreAuthorize("hasRole('administrator')")
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('administrator')")
    public UserResponse getUserById(@PathVariable Integer id) {
        return userService.getUserById(id);
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('register_user', 'administrator')")
    public UserResponse getCurrentUser(@AuthenticationPrincipal Jwt jwt) {
        return userService.getCurrentUser(jwt.getClaimAsString("email"));
    }

    @PostMapping
    @PreAuthorize("hasRole('administrator')")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(@RequestBody @Valid UserRequest request) {
        return userService.createUser(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('administrator')")
    public UserResponse updateUser(@PathVariable Integer id, @RequestBody @Valid UserRequest request) {
        return userService.updateUser(id, request);
    }

    @PutMapping("/me")
    @PreAuthorize("hasAnyRole('register_user', 'administrator')")
    public UserResponse updateCurrentUser(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody @Valid UserProfileUpdateRequest request
    ) {
        return userService.updateCurrentUser(jwt.getClaimAsString("email"), request);
    }

    @PutMapping("/me/password")
    @PreAuthorize("hasAnyRole('register_user', 'administrator')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeMyPassword(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody @Valid ChangePasswordRequest request
    ) {
        authService.changePassword(jwt.getClaimAsString("email"), request.getNewPassword());
    }
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('administrator')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Integer id) {
        userService.deleteUser(id);
    }
}