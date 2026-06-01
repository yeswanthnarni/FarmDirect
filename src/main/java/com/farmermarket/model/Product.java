package com.farmermarket.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;

    @NotBlank
    private String description;

    @NotNull
    @DecimalMin("0.1")
    private BigDecimal price; // Farmer sets this price

    @NotBlank
    private String unit; // kg, dozen, piece, litre

    @NotNull
    @Min(0)
    private Integer quantity; // available stock

    private String category; // Vegetables, Fruits, Grains, Dairy, etc.

    private String imagePath; // product image

    @Enumerated(EnumType.STRING)
    private ProductStatus status = ProductStatus.AVAILABLE;

    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt = LocalDateTime.now();

    // Each product belongs to a farmer
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "farmer_id")
    private User farmer;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL)
    private List<OrderItem> orderItems;

    public enum ProductStatus {
        AVAILABLE, OUT_OF_STOCK, INACTIVE
    }
}
