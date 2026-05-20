package com.shop.onlineshop.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.hibernate.annotations.Nationalized;

@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "Category name must not be blank")
    @Nationalized
    @Column(nullable = false, unique = true, length = 255)
    private String name;

    @Nationalized
    @Column(columnDefinition = "nvarchar(max)")
    private String description;
}