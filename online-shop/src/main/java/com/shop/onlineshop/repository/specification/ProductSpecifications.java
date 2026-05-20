package com.shop.onlineshop.repository.specification;

import com.shop.onlineshop.entity.Product;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public class ProductSpecifications {

    private ProductSpecifications() {
    }

    public static Specification<Product> hasCategoryName(String categoryName) {
        return (root, query, cb) ->
                (categoryName == null || categoryName.isBlank())
                        ? null
                        : cb.like(
                        cb.lower(root.get("category").get("name")),
                        "%" + categoryName.toLowerCase() + "%"
                );
    }

    public static Specification<Product> nameContains(String name) {
        return (root, query, cb) ->
                (name == null || name.isBlank())
                        ? null
                        : cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
    }

    public static Specification<Product> hasStock(Boolean inStock) {
        return (root, query, cb) ->
                inStock == null ? null : cb.equal(root.get("inStock"), inStock);
    }

    public static Specification<Product> priceGreaterThanOrEqual(BigDecimal minPrice) {
        return (root, query, cb) ->
                minPrice == null ? null : cb.greaterThanOrEqualTo(root.get("price"), minPrice);
    }

    public static Specification<Product> priceLessThanOrEqual(BigDecimal maxPrice) {
        return (root, query, cb) ->
                maxPrice == null ? null : cb.lessThanOrEqualTo(root.get("price"), maxPrice);
    }
}