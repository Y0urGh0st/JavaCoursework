package com.shop.onlineshop.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Nationalized;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Nationalized
    @Column(name = "first_name", nullable = false, length = 255)
    private String firstName;

    @Nationalized
    @Column(name = "last_name", nullable = false, length = 255)
    private String lastName;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(length = 50)
    private String phone;

    @Nationalized
    @Column(name = "shipping_address", columnDefinition = "nvarchar(max)")
    private String shippingAddress;

    @Column(name = "registered_at", nullable = false)
    private LocalDateTime registeredAt;
}