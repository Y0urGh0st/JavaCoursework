package com.shop.onlineshop.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    @NotNull(message = "Category must not be null")
    private Category category;

    @NotBlank(message = "Product name must not be blank")
    @Nationalized
    @Column(nullable = false, length = 255)
    private String name;

    @NotBlank(message = "SKU must not be blank")
    @Column(nullable = false, unique = true, length = 100)
    private String sku;

    @Nationalized
    @Column(columnDefinition = "nvarchar(max)")
    private String description;

    @Nationalized
    @Column(columnDefinition = "nvarchar(max)")
    private String specs;

    @NotNull(message = "Price must not be null")
    @DecimalMin(value = "0.0", inclusive = true, message = "Price must be greater than or equal to 0")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(precision = 5, scale = 2)
    private BigDecimal discount;

    @Column(name = "image_url", length = 255)
    private String imageUrl;

    @NotNull(message = "In stock must not be null")
    @Column(name = "in_stock", nullable = false)
    private Boolean inStock;

    @NotNull(message = "Created at must not be null")
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}