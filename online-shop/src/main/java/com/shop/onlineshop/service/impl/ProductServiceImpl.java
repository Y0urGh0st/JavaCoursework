package com.shop.onlineshop.service.impl;

import com.shop.onlineshop.dto.request.ProductRequest;
import com.shop.onlineshop.dto.response.ProductResponse;
import com.shop.onlineshop.entity.Category;
import com.shop.onlineshop.entity.Product;
import com.shop.onlineshop.exception.ConflictException;
import com.shop.onlineshop.exception.ResourceNotFoundException;
import com.shop.onlineshop.mapper.ProductMapper;
import com.shop.onlineshop.repository.CategoryRepository;
import com.shop.onlineshop.repository.ProductRepository;
import com.shop.onlineshop.repository.specification.ProductSpecifications;
import com.shop.onlineshop.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Override
    public List<ProductResponse> getAllProducts(
            String categoryName,
            String name,
            Boolean inStock,
            BigDecimal minPrice,
            BigDecimal maxPrice
    ) {
        Specification<Product> specification = Specification
                .where(ProductSpecifications.hasCategoryName(categoryName))
                .and(ProductSpecifications.nameContains(name))
                .and(ProductSpecifications.hasStock(inStock))
                .and(ProductSpecifications.priceGreaterThanOrEqual(minPrice))
                .and(ProductSpecifications.priceLessThanOrEqual(maxPrice));

        return productRepository.findAll(specification)
                .stream()
                .map(ProductMapper::toResponse)
                .toList();
    }

    @Override
    public ProductResponse getProductById(Integer id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        return ProductMapper.toResponse(product);
    }

    @Override
    public ProductResponse createProduct(ProductRequest request) {
        if (productRepository.existsBySku(request.getSku())) {
            throw new ConflictException("Product with this SKU already exists");
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));

        Product product = Product.builder()
                .category(category)
                .name(request.getName())
                .sku(request.getSku())
                .description(request.getDescription())
                .specs(request.getSpecs())
                .price(request.getPrice())
                .discount(request.getDiscount())
                .imageUrl(request.getImageUrl())
                .inStock(request.getInStock())
                .createdAt(request.getCreatedAt())
                .build();

        return ProductMapper.toResponse(productRepository.save(product));
    }

    @Override
    public ProductResponse updateProduct(Integer id, ProductRequest request) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        if (!existingProduct.getSku().equals(request.getSku())
                && productRepository.existsBySku(request.getSku())) {
            throw new ConflictException("Product with this SKU already exists");
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));

        existingProduct.setCategory(category);
        existingProduct.setName(request.getName());
        existingProduct.setSku(request.getSku());
        existingProduct.setDescription(request.getDescription());
        existingProduct.setSpecs(request.getSpecs());
        existingProduct.setPrice(request.getPrice());
        existingProduct.setDiscount(request.getDiscount());
        existingProduct.setImageUrl(request.getImageUrl());
        existingProduct.setInStock(request.getInStock());
        existingProduct.setCreatedAt(request.getCreatedAt());

        return ProductMapper.toResponse(productRepository.save(existingProduct));
    }

    @Override
    public void deleteProduct(Integer id) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        productRepository.delete(existingProduct);
    }
}