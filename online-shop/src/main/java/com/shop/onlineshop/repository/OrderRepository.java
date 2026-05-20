package com.shop.onlineshop.repository;

import com.shop.onlineshop.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Integer> {
    List<Order> findByUser_Email(String email);
    Optional<Order> findByIdAndUser_Email(Integer id, String email);
}