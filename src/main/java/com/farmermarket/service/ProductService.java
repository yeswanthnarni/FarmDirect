package com.farmermarket.service;

import com.farmermarket.model.Product;
import com.farmermarket.model.User;
import com.farmermarket.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    private final String uploadDir = "src/main/resources/static/images/products/";

    public Product addProduct(Product product, User farmer, MultipartFile image) throws IOException {
        product.setFarmer(farmer);
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());

        if (image != null && !image.isEmpty()) {
            String fileName = UUID.randomUUID() + "_" + image.getOriginalFilename();
            Path uploadPath = Paths.get(uploadDir);
            Files.createDirectories(uploadPath);
            Files.copy(image.getInputStream(), uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            product.setImagePath("/images/products/" + fileName);
        }

        return productRepository.save(product);
    }

    public Product updateProduct(Product product, MultipartFile image) throws IOException {
        product.setUpdatedAt(LocalDateTime.now());

        if (image != null && !image.isEmpty()) {
            String fileName = UUID.randomUUID() + "_" + image.getOriginalFilename();
            Path uploadPath = Paths.get(uploadDir);
            Files.createDirectories(uploadPath);
            Files.copy(image.getInputStream(), uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            product.setImagePath("/images/products/" + fileName);
        }

        return productRepository.save(product);
    }

    public List<Product> getAllAvailableProducts() {
        return productRepository.findByStatus(Product.ProductStatus.AVAILABLE);
    }

    public List<Product> getProductsByFarmer(User farmer) {
        return productRepository.findByFarmer(farmer);
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    public List<Product> searchProducts(String keyword) {
        return productRepository.searchProducts(keyword);
    }

    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByStatusAndCategory(Product.ProductStatus.AVAILABLE, category);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    public Product toggleStatus(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        if (product.getStatus() == Product.ProductStatus.AVAILABLE) {
            product.setStatus(Product.ProductStatus.INACTIVE);
        } else {
            product.setStatus(Product.ProductStatus.AVAILABLE);
        }
        return productRepository.save(product);
    }

    public long countAllProducts() {
        return productRepository.count();
    }
}
