package com.farmermarket.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String fullName;

    @Email
    @NotBlank
    @Column(unique = true)
    private String email;

    @NotBlank
    private String password;

    private String phone;

    private String address;

    @Enumerated(EnumType.STRING)
    private Role role;

    @Enumerated(EnumType.STRING)
    private AccountStatus status = AccountStatus.PENDING;

    private LocalDateTime createdAt = LocalDateTime.now();

    // For farmers - their products
    @OneToMany(mappedBy = "farmer", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Product> products;

    // For buyers - their orders
    @OneToMany(mappedBy = "buyer", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Order> orders;

    public enum Role {
        FARMER, BUYER, ADMIN
    }

    public enum AccountStatus {
        PENDING, APPROVED, REJECTED
    }
}
