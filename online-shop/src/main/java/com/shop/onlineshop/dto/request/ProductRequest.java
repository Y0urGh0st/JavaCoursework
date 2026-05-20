package com.shop.onlineshop.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductRequest {

    @NotNull(message = "Category id must not be null")
    private Integer categoryId;

    @NotBlank(message = "Product name must not be blank")
    private String name;

    @NotBlank(message = "SKU must not be blank")
    private String sku;

    private String description;
    private String specs;

    @NotNull(message = "Price must not be null")
    @DecimalMin(value = "0.0", inclusive = true, message = "Price must be greater than or equal to 0")
    private BigDecimal price;

    private BigDecimal discount;
    private String imageUrl;

    @NotNull(message = "In stock must not be null")
    private Boolean inStock;

    @NotNull(message = "Created at must not be null")
    private LocalDateTime createdAt;
}