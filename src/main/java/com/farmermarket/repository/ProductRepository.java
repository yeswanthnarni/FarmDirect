package com.farmermarket.repository;

import com.farmermarket.model.Product;
import com.farmermarket.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByFarmer(User farmer);

    List<Product> findByStatus(Product.ProductStatus status);

    List<Product> findByCategory(String category);

    List<Product> findByStatusAndCategory(Product.ProductStatus status, String category);

    @Query("SELECT p FROM Product p WHERE p.status = 'AVAILABLE' AND " +
           "(LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.category) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Product> searchProducts(String keyword);

    List<Product> findByFarmerAndStatus(User farmer, Product.ProductStatus status);
}
