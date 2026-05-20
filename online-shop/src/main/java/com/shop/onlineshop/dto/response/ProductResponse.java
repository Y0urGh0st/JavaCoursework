package com.shop.onlineshop.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductResponse {

    private Integer id;
    private String categoryName;
    private String name;
    private String sku;
    private String description;
    private String specs;
    private BigDecimal price;
    private BigDecimal discount;
    private String imageUrl;
    private Boolean inStock;
}