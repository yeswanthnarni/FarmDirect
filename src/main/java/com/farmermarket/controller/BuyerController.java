package com.farmermarket.controller;

import com.farmermarket.model.*;
import com.farmermarket.service.*;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/buyer")
@RequiredArgsConstructor
public class BuyerController {

    private final UserService userService;
    private final ProductService productService;
    private final OrderService orderService;

    private User getCurrentBuyer(UserDetails userDetails) {
        return userService.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private Cart getCart(HttpSession session) {
        Cart cart = (Cart) session.getAttribute("cart");
        if (cart == null) {
            cart = new Cart();
            session.setAttribute("cart", cart);
        }
        return cart;
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails,
                             HttpSession session, Model model) {
        User buyer = getCurrentBuyer(userDetails);
        List<Product> products = productService.getAllAvailableProducts();
        Cart cart = getCart(session);

        model.addAttribute("buyer", buyer);
        model.addAttribute("products", products);
        model.addAttribute("cart", cart);
        model.addAttribute("categories", new String[]{"Vegetables", "Fruits", "Grains", "Dairy", "Spices", "Pulses", "Others"});
        return "buyer/dashboard";
    }

    @GetMapping("/products")
    public String browseProducts(@RequestParam(required = false) String category,
                                  @RequestParam(required = false) String search,
                                  HttpSession session, Model model) {
        List<Product> products;
        if (search != null && !search.isEmpty()) {
            products = productService.searchProducts(search);
        } else if (category != null && !category.isEmpty()) {
            products = productService.getProductsByCategory(category);
        } else {
            products = productService.getAllAvailableProducts();
        }

        Cart cart = getCart(session);
        model.addAttribute("products", products);
        model.addAttribute("cart", cart);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("searchQuery", search);
        model.addAttribute("categories", new String[]{"Vegetables", "Fruits", "Grains", "Dairy", "Spices", "Pulses", "Others"});
        return "buyer/products";
    }

    // ---- CART ----

    @PostMapping("/cart/add/{productId}")
    public String addToCart(@PathVariable Long productId,
                             @RequestParam(defaultValue = "1") int quantity,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        Product product = productService.getProductById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        Cart cart = getCart(session);
        cart.addItem(product, quantity);
        redirectAttributes.addFlashAttribute("success", product.getName() + " added to cart!");
        return "redirect:/buyer/products";
    }

    @GetMapping("/cart")
    public String viewCart(HttpSession session, Model model) {
        Cart cart = getCart(session);
        model.addAttribute("cart", cart);
        return "buyer/cart";
    }

    @PostMapping("/cart/update/{productId}")
    public String updateCart(@PathVariable Long productId,
                              @RequestParam int quantity,
                              HttpSession session) {
        Cart cart = getCart(session);
        cart.updateQuantity(productId, quantity);
        return "redirect:/buyer/cart";
    }

    @PostMapping("/cart/remove/{productId}")
    public String removeFromCart(@PathVariable Long productId, HttpSession session) {
        Cart cart = getCart(session);
        cart.removeItem(productId);
        return "redirect:/buyer/cart";
    }

    // ---- ORDERS ----

    @GetMapping("/checkout")
    public String checkoutPage(@AuthenticationPrincipal UserDetails userDetails,
                                 HttpSession session, Model model) {
        Cart cart = getCart(session);
        if (cart.getCartItems().isEmpty()) {
            return "redirect:/buyer/cart";
        }
        User buyer = getCurrentBuyer(userDetails);
        model.addAttribute("cart", cart);
        model.addAttribute("buyer", buyer);
        return "buyer/checkout";
    }

    @PostMapping("/checkout/place")
    public String placeOrder(@AuthenticationPrincipal UserDetails userDetails,
                               @RequestParam String deliveryAddress,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        try {
            User buyer = getCurrentBuyer(userDetails);
            Cart cart = getCart(session);
            Order order = orderService.placeOrder(cart, buyer, deliveryAddress);
            cart.clear();
            session.setAttribute("cart", cart);
            redirectAttributes.addFlashAttribute("success",
                "Order placed successfully! Order #" + order.getOrderNumber());
            return "redirect:/buyer/orders";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/buyer/checkout";
        }
    }

    @GetMapping("/orders")
    public String myOrders(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User buyer = getCurrentBuyer(userDetails);
        model.addAttribute("orders", orderService.getOrdersByBuyer(buyer));
        model.addAttribute("buyer", buyer);
        return "buyer/orders";
    }

    @GetMapping("/orders/{id}")
    public String orderDetail(@PathVariable Long id, Model model) {
        Order order = orderService.getOrderById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        model.addAttribute("order", order);
        return "buyer/order-detail";
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User buyer = getCurrentBuyer(userDetails);
        model.addAttribute("buyer", buyer);
        return "buyer/profile";
    }
}
