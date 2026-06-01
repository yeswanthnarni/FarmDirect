package com.farmermarket.controller;

import com.farmermarket.model.*;
import com.farmermarket.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final ProductService productService;
    private final OrderService orderService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalFarmers", userService.countFarmers());
        model.addAttribute("totalBuyers", userService.countBuyers());
        model.addAttribute("totalProducts", productService.countAllProducts());
        model.addAttribute("totalOrders", orderService.countAllOrders());
        model.addAttribute("pendingFarmers", userService.getPendingFarmers());
        model.addAttribute("recentOrders", orderService.getAllOrders().stream().limit(5).toList());
        return "admin/dashboard";
    }

    // ---- FARMER MANAGEMENT ----

    @GetMapping("/farmers")
    public String manageFarmers(Model model) {
        model.addAttribute("farmers", userService.getAllFarmers());
        return "admin/farmers";
    }

    @PostMapping("/farmers/approve/{id}")
    public String approveFarmer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        userService.approveFarmer(id);
        redirectAttributes.addFlashAttribute("success", "Farmer approved successfully!");
        return "redirect:/admin/farmers";
    }

    @PostMapping("/farmers/reject/{id}")
    public String rejectFarmer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        userService.rejectFarmer(id);
        redirectAttributes.addFlashAttribute("success", "Farmer registration rejected.");
        return "redirect:/admin/farmers";
    }

    // ---- BUYER MANAGEMENT ----

    @GetMapping("/buyers")
    public String manageBuyers(Model model) {
        model.addAttribute("buyers", userService.getAllBuyers());
        return "admin/buyers";
    }

    // ---- PRODUCT MANAGEMENT ----

    @GetMapping("/products")
    public String manageProducts(Model model) {
        model.addAttribute("products", productService.getAllAvailableProducts());
        return "admin/products";
    }

    @PostMapping("/products/delete/{id}")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productService.deleteProduct(id);
        redirectAttributes.addFlashAttribute("success", "Product removed.");
        return "redirect:/admin/products";
    }

    // ---- ORDER MANAGEMENT ----

    @GetMapping("/orders")
    public String manageOrders(Model model) {
        model.addAttribute("orders", orderService.getAllOrders());
        return "admin/orders";
    }

    @PostMapping("/orders/status/{id}")
    public String updateOrderStatus(@PathVariable Long id,
                                     @RequestParam Order.OrderStatus status,
                                     RedirectAttributes redirectAttributes) {
        orderService.updateOrderStatus(id, status);
        redirectAttributes.addFlashAttribute("success", "Order status updated.");
        return "redirect:/admin/orders";
    }

    // ---- USER DELETE ----

    @PostMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        userService.deleteUser(id);
        redirectAttributes.addFlashAttribute("success", "User deleted.");
        return "redirect:/admin/farmers";
    }
}
