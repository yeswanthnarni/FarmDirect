package com.farmermarket.controller;

import com.farmermarket.model.*;
import com.farmermarket.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/farmer")
@RequiredArgsConstructor
public class FarmerController {

    private final UserService userService;
    private final ProductService productService;

    private User getCurrentFarmer(UserDetails userDetails) {
        return userService.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User farmer = getCurrentFarmer(userDetails);

        // Check if approved
        if (farmer.getStatus() != User.AccountStatus.APPROVED) {
            return "farmer/pending";
        }

        model.addAttribute("farmer", farmer);
        model.addAttribute("products", productService.getProductsByFarmer(farmer));
        return "farmer/dashboard";
    }

    @GetMapping("/products")
    public String myProducts(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User farmer = getCurrentFarmer(userDetails);
        model.addAttribute("farmer", farmer);
        model.addAttribute("products", productService.getProductsByFarmer(farmer));
        return "farmer/products";
    }

    @GetMapping("/products/add")
    public String addProductForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", getCategories());
        model.addAttribute("units", getUnits());
        return "farmer/add-product";
    }

    @PostMapping("/products/add")
    public String addProduct(@AuthenticationPrincipal UserDetails userDetails,
                              @ModelAttribute Product product,
                              @RequestParam("imageFile") MultipartFile imageFile,
                              RedirectAttributes redirectAttributes) {
        try {
            User farmer = getCurrentFarmer(userDetails);
            productService.addProduct(product, farmer, imageFile);
            redirectAttributes.addFlashAttribute("success", "Product added successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to add product: " + e.getMessage());
        }
        return "redirect:/farmer/products";
    }

    @GetMapping("/products/edit/{id}")
    public String editProductForm(@PathVariable Long id, Model model) {
        Product product = productService.getProductById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        model.addAttribute("product", product);
        model.addAttribute("categories", getCategories());
        model.addAttribute("units", getUnits());
        return "farmer/edit-product";
    }

    @PostMapping("/products/edit/{id}")
    public String editProduct(@PathVariable Long id,
                               @ModelAttribute Product product,
                               @RequestParam("imageFile") MultipartFile imageFile,
                               RedirectAttributes redirectAttributes) {
        try {
            product.setId(id);
            productService.updateProduct(product, imageFile);
            redirectAttributes.addFlashAttribute("success", "Product updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update: " + e.getMessage());
        }
        return "redirect:/farmer/products";
    }

    @PostMapping("/products/delete/{id}")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productService.deleteProduct(id);
        redirectAttributes.addFlashAttribute("success", "Product deleted.");
        return "redirect:/farmer/products";
    }

    @PostMapping("/products/toggle/{id}")
    public String toggleProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productService.toggleStatus(id);
        redirectAttributes.addFlashAttribute("success", "Product status updated.");
        return "redirect:/farmer/products";
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User farmer = getCurrentFarmer(userDetails);
        model.addAttribute("farmer", farmer);
        return "farmer/profile";
    }

    private String[] getCategories() {
        return new String[]{"Vegetables", "Fruits", "Grains", "Dairy", "Spices", "Pulses", "Others"};
    }

    private String[] getUnits() {
        return new String[]{"kg", "gram", "litre", "ml", "dozen", "piece", "bundle"};
    }
}
