package com.shop.onlineshop.service.impl;

import com.shop.onlineshop.dto.request.UserProfileUpdateRequest;
import com.shop.onlineshop.dto.request.UserRequest;
import com.shop.onlineshop.dto.response.UserResponse;
import com.shop.onlineshop.entity.User;
import com.shop.onlineshop.exception.ConflictException;
import com.shop.onlineshop.exception.ResourceNotFoundException;
import com.shop.onlineshop.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void getAllUsers_shouldReturnAllUsers() {
        User user1 = User.builder()
                .id(1)
                .firstName("Maria")
                .lastName("Ivanova")
                .email("maria@example.com")
                .phone("+380111111111")
                .shippingAddress("Kyiv")
                .registeredAt(LocalDateTime.now())
                .build();

        User user2 = User.builder()
                .id(2)
                .firstName("Anna")
                .lastName("Petrenko")
                .email("anna@example.com")
                .phone("+380222222222")
                .shippingAddress("Lviv")
                .registeredAt(LocalDateTime.now())
                .build();

        when(userRepository.findAll()).thenReturn(List.of(user1, user2));

        List<UserResponse> result = userService.getAllUsers();

        assertEquals(2, result.size());
        assertEquals("Maria", result.get(0).getFirstName());
        assertEquals("anna@example.com", result.get(1).getEmail());

        verify(userRepository, times(1)).findAll();
    }

    @Test
    void getUserById_shouldReturnUser_whenUserExists() {
        Integer userId = 1;

        User user = User.builder()
                .id(userId)
                .firstName("Maria")
                .lastName("Ivanova")
                .email("maria@example.com")
                .phone("+380111111111")
                .shippingAddress("Kyiv")
                .registeredAt(LocalDateTime.now())
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        UserResponse result = userService.getUserById(userId);

        assertNotNull(result);
        assertEquals(userId, result.getId());
        assertEquals("Maria", result.getFirstName());
        assertEquals("maria@example.com", result.getEmail());

        verify(userRepository, times(1)).findById(userId);
    }

    @Test
    void getUserById_shouldThrowException_whenUserDoesNotExist() {
        Integer userId = 99;

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> userService.getUserById(userId)
        );

        assertEquals("User not found with id: 99", exception.getMessage());
        verify(userRepository, times(1)).findById(userId);
    }

    @Test
    void getCurrentUser_shouldReturnUser_whenUserExistsByEmail() {
        String email = "maria@example.com";

        User user = User.builder()
                .id(1)
                .firstName("Maria")
                .lastName("Ivanova")
                .email(email)
                .phone("+380111111111")
                .shippingAddress("Kyiv")
                .registeredAt(LocalDateTime.now())
                .build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

        UserResponse result = userService.getCurrentUser(email);

        assertNotNull(result);
        assertEquals(email, result.getEmail());
        assertEquals("Maria", result.getFirstName());

        verify(userRepository, times(1)).findByEmail(email);
    }

    @Test
    void getCurrentUser_shouldThrowException_whenUserDoesNotExist() {
        String email = "missing@example.com";

        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> userService.getCurrentUser(email)
        );

        assertEquals("User not found with email: missing@example.com", exception.getMessage());
        verify(userRepository, times(1)).findByEmail(email);
    }

    @Test
    void createUser_shouldCreateUser_whenEmailIsUnique() {
        UserRequest request = UserRequest.builder()
                .firstName("Maria")
                .lastName("Ivanova")
                .email("maria@example.com")
                .phone("+380111111111")
                .shippingAddress("Kyiv")
                .build();

        User savedUser = User.builder()
                .id(1)
                .firstName("Maria")
                .lastName("Ivanova")
                .email("maria@example.com")
                .phone("+380111111111")
                .shippingAddress("Kyiv")
                .registeredAt(LocalDateTime.now())
                .build();

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        UserResponse result = userService.createUser(request);

        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("maria@example.com", result.getEmail());
        assertEquals("Maria", result.getFirstName());

        verify(userRepository, times(1)).existsByEmail(request.getEmail());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void createUser_shouldThrowConflictException_whenEmailAlreadyExists() {
        UserRequest request = UserRequest.builder()
                .firstName("Maria")
                .lastName("Ivanova")
                .email("maria@example.com")
                .phone("+380111111111")
                .shippingAddress("Kyiv")
                .build();

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);

        ConflictException exception = assertThrows(
                ConflictException.class,
                () -> userService.createUser(request)
        );

        assertEquals("User with this email already exists", exception.getMessage());

        verify(userRepository, times(1)).existsByEmail(request.getEmail());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void updateUser_shouldUpdateUser_whenDataIsValid() {
        Integer userId = 1;

        UserRequest request = UserRequest.builder()
                .firstName("Updated")
                .lastName("User")
                .email("updated@example.com")
                .phone("+380999999999")
                .shippingAddress("Odesa")
                .build();

        User existingUser = User.builder()
                .id(userId)
                .firstName("Maria")
                .lastName("Ivanova")
                .email("maria@example.com")
                .phone("+380111111111")
                .shippingAddress("Kyiv")
                .registeredAt(LocalDateTime.now())
                .build();

        User updatedUser = User.builder()
                .id(userId)
                .firstName("Updated")
                .lastName("User")
                .email("updated@example.com")
                .phone("+380999999999")
                .shippingAddress("Odesa")
                .registeredAt(existingUser.getRegisteredAt())
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(userRepository.save(existingUser)).thenReturn(updatedUser);

        UserResponse result = userService.updateUser(userId, request);

        assertNotNull(result);
        assertEquals("Updated", result.getFirstName());
        assertEquals("updated@example.com", result.getEmail());
        assertEquals("Odesa", result.getShippingAddress());

        verify(userRepository, times(1)).findById(userId);
        verify(userRepository, times(1)).existsByEmail(request.getEmail());
        verify(userRepository, times(1)).save(existingUser);
    }

    @Test
    void updateUser_shouldThrowConflictException_whenNewEmailAlreadyExists() {
        Integer userId = 1;

        UserRequest request = UserRequest.builder()
                .firstName("Maria")
                .lastName("Ivanova")
                .email("anna@example.com")
                .phone("+380111111111")
                .shippingAddress("Kyiv")
                .build();

        User existingUser = User.builder()
                .id(userId)
                .firstName("Maria")
                .lastName("Ivanova")
                .email("maria@example.com")
                .phone("+380111111111")
                .shippingAddress("Kyiv")
                .registeredAt(LocalDateTime.now())
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);

        ConflictException exception = assertThrows(
                ConflictException.class,
                () -> userService.updateUser(userId, request)
        );

        assertEquals("User with this email already exists", exception.getMessage());

        verify(userRepository, times(1)).findById(userId);
        verify(userRepository, times(1)).existsByEmail(request.getEmail());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void updateUser_shouldThrowException_whenUserDoesNotExist() {
        Integer userId = 100;

        UserRequest request = UserRequest.builder()
                .firstName("Updated")
                .lastName("User")
                .email("updated@example.com")
                .phone("+380999999999")
                .shippingAddress("Odesa")
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> userService.updateUser(userId, request)
        );

        assertEquals("User not found with id: 100", exception.getMessage());

        verify(userRepository, times(1)).findById(userId);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void updateCurrentUser_shouldUpdateCurrentUser_whenUserExists() {
        String email = "maria@example.com";

        UserProfileUpdateRequest request = UserProfileUpdateRequest.builder()
                .firstName("MariaUpdated")
                .lastName("IvanovaUpdated")
                .phone("+380555555555")
                .shippingAddress("Dnipro")
                .build();

        User existingUser = User.builder()
                .id(1)
                .firstName("Maria")
                .lastName("Ivanova")
                .email(email)
                .phone("+380111111111")
                .shippingAddress("Kyiv")
                .registeredAt(LocalDateTime.now())
                .build();

        User updatedUser = User.builder()
                .id(1)
                .firstName("MariaUpdated")
                .lastName("IvanovaUpdated")
                .email(email)
                .phone("+380555555555")
                .shippingAddress("Dnipro")
                .registeredAt(existingUser.getRegisteredAt())
                .build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(existingUser));
        when(userRepository.save(existingUser)).thenReturn(updatedUser);

        UserResponse result = userService.updateCurrentUser(email, request);

        assertNotNull(result);
        assertEquals("MariaUpdated", result.getFirstName());
        assertEquals("IvanovaUpdated", result.getLastName());
        assertEquals(email, result.getEmail());
        assertEquals("Dnipro", result.getShippingAddress());

        verify(userRepository, times(1)).findByEmail(email);
        verify(userRepository, times(1)).save(existingUser);
    }

    @Test
    void updateCurrentUser_shouldThrowException_whenUserDoesNotExist() {
        String email = "missing@example.com";

        UserProfileUpdateRequest request = UserProfileUpdateRequest.builder()
                .firstName("Updated")
                .lastName("User")
                .phone("+380555555555")
                .shippingAddress("Dnipro")
                .build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> userService.updateCurrentUser(email, request)
        );

        assertEquals("User not found with email: missing@example.com", exception.getMessage());

        verify(userRepository, times(1)).findByEmail(email);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void deleteUser_shouldDeleteUser_whenUserExists() {
        Integer userId = 1;

        User existingUser = User.builder()
                .id(userId)
                .firstName("Maria")
                .lastName("Ivanova")
                .email("maria@example.com")
                .phone("+380111111111")
                .shippingAddress("Kyiv")
                .registeredAt(LocalDateTime.now())
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));

        userService.deleteUser(userId);

        verify(userRepository, times(1)).findById(userId);
        verify(userRepository, times(1)).delete(existingUser);
    }

    @Test
    void deleteUser_shouldThrowException_whenUserDoesNotExist() {
        Integer userId = 100;

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> userService.deleteUser(userId)
        );

        assertEquals("User not found with id: 100", exception.getMessage());

        verify(userRepository, times(1)).findById(userId);
        verify(userRepository, never()).delete(any(User.class));
    }
}