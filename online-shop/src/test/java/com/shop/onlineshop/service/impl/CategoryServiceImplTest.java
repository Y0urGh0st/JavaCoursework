package com.shop.onlineshop.service.impl;

import com.shop.onlineshop.dto.request.CategoryRequest;
import com.shop.onlineshop.dto.response.CategoryResponse;
import com.shop.onlineshop.entity.Category;
import com.shop.onlineshop.exception.ConflictException;
import com.shop.onlineshop.exception.ResourceNotFoundException;
import com.shop.onlineshop.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    @Test
    void getAllCategories_shouldReturnAllCategories() {
        Category category1 = Category.builder()
                .id(1)
                .name("Мишки")
                .description("Ігрові мишки")
                .build();

        Category category2 = Category.builder()
                .id(2)
                .name("Клавіатури")
                .description("Механічні клавіатури")
                .build();

        when(categoryRepository.findAll()).thenReturn(List.of(category1, category2));

        List<CategoryResponse> result = categoryService.getAllCategories();

        assertEquals(2, result.size());
        assertEquals("Мишки", result.get(0).getName());
        assertEquals("Клавіатури", result.get(1).getName());

        verify(categoryRepository, times(1)).findAll();
    }

    @Test
    void getCategoryById_shouldReturnCategory_whenCategoryExists() {
        Integer categoryId = 1;

        Category category = Category.builder()
                .id(categoryId)
                .name("Навушники")
                .description("Ігрові навушники")
                .build();

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));

        CategoryResponse result = categoryService.getCategoryById(categoryId);

        assertNotNull(result);
        assertEquals(categoryId, result.getId());
        assertEquals("Навушники", result.getName());

        verify(categoryRepository, times(1)).findById(categoryId);
    }

    @Test
    void getCategoryById_shouldThrowException_whenCategoryDoesNotExist() {
        Integer categoryId = 99;

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> categoryService.getCategoryById(categoryId)
        );

        assertEquals("Category not found with id: 99", exception.getMessage());
        verify(categoryRepository, times(1)).findById(categoryId);
    }

    @Test
    void createCategory_shouldCreateCategory_whenNameIsUnique() {
        CategoryRequest request = CategoryRequest.builder()
                .name("Геймпади")
                .description("Контролери")
                .build();

        Category savedCategory = Category.builder()
                .id(1)
                .name("Геймпади")
                .description("Контролери")
                .build();

        when(categoryRepository.existsByName(request.getName())).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenReturn(savedCategory);

        CategoryResponse result = categoryService.createCategory(request);

        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("Геймпади", result.getName());

        verify(categoryRepository, times(1)).existsByName(request.getName());
        verify(categoryRepository, times(1)).save(any(Category.class));
    }

    @Test
    void createCategory_shouldThrowConflictException_whenNameAlreadyExists() {
        CategoryRequest request = CategoryRequest.builder()
                .name("Мишки")
                .description("Дубль")
                .build();

        when(categoryRepository.existsByName(request.getName())).thenReturn(true);

        ConflictException exception = assertThrows(
                ConflictException.class,
                () -> categoryService.createCategory(request)
        );

        assertEquals("Category with this name already exists", exception.getMessage());

        verify(categoryRepository, times(1)).existsByName(request.getName());
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void updateCategory_shouldUpdateCategory_whenDataIsValid() {
        Integer categoryId = 1;

        CategoryRequest request = CategoryRequest.builder()
                .name("Оновлена категорія")
                .description("Новий опис")
                .build();

        Category existingCategory = Category.builder()
                .id(categoryId)
                .name("Стара категорія")
                .description("Старий опис")
                .build();

        Category updatedCategory = Category.builder()
                .id(categoryId)
                .name("Оновлена категорія")
                .description("Новий опис")
                .build();

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(existingCategory));
        when(categoryRepository.existsByName(request.getName())).thenReturn(false);
        when(categoryRepository.save(existingCategory)).thenReturn(updatedCategory);

        CategoryResponse result = categoryService.updateCategory(categoryId, request);

        assertNotNull(result);
        assertEquals("Оновлена категорія", result.getName());
        assertEquals("Новий опис", result.getDescription());

        verify(categoryRepository, times(1)).findById(categoryId);
        verify(categoryRepository, times(1)).existsByName(request.getName());
        verify(categoryRepository, times(1)).save(existingCategory);
    }

    @Test
    void updateCategory_shouldThrowConflictException_whenNewNameAlreadyExists() {
        Integer categoryId = 1;

        CategoryRequest request = CategoryRequest.builder()
                .name("Клавіатури")
                .description("Новий опис")
                .build();

        Category existingCategory = Category.builder()
                .id(categoryId)
                .name("Мишки")
                .description("Старий опис")
                .build();

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(existingCategory));
        when(categoryRepository.existsByName(request.getName())).thenReturn(true);

        ConflictException exception = assertThrows(
                ConflictException.class,
                () -> categoryService.updateCategory(categoryId, request)
        );

        assertEquals("Category with this name already exists", exception.getMessage());

        verify(categoryRepository, times(1)).findById(categoryId);
        verify(categoryRepository, times(1)).existsByName(request.getName());
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void deleteCategory_shouldDeleteCategory_whenCategoryExists() {
        Integer categoryId = 1;

        Category existingCategory = Category.builder()
                .id(categoryId)
                .name("Мишки")
                .description("Ігрові мишки")
                .build();

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(existingCategory));

        categoryService.deleteCategory(categoryId);

        verify(categoryRepository, times(1)).findById(categoryId);
        verify(categoryRepository, times(1)).delete(existingCategory);
    }

    @Test
    void deleteCategory_shouldThrowException_whenCategoryDoesNotExist() {
        Integer categoryId = 100;

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> categoryService.deleteCategory(categoryId)
        );

        assertEquals("Category not found with id: 100", exception.getMessage());

        verify(categoryRepository, times(1)).findById(categoryId);
        verify(categoryRepository, never()).delete(any(Category.class));
    }
}