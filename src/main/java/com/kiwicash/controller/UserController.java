package com.kiwicash.controller;

import com.kiwicash.entity.Product;
import com.kiwicash.service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.ExecutionException;

@Controller
@RequestMapping("/shop")
public class UserController {

    private final ProductService productService;

    public UserController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public String shop(Model model, HttpSession session) throws ExecutionException, InterruptedException {
        checkUserAccess(session);
        
        model.addAttribute("products", productService.getAllProducts());
        model.addAttribute("categories", productService.getCategories());
        return "user/shop";
    }

    @GetMapping("/category/{category}")
    public String shopByCategory(@PathVariable String category, 
                                Model model, 
                                HttpSession session) throws ExecutionException, InterruptedException {
        checkUserAccess(session);
        
        model.addAttribute("products", productService.getProductsByCategory(category));
        model.addAttribute("categories", productService.getCategories());
        model.addAttribute("selectedCategory", category);
        return "user/shop";
    }

    @GetMapping("/product/{id}")
    public String productDetail(@PathVariable String id, 
                               Model model, 
                               HttpSession session) throws ExecutionException, InterruptedException {
        checkUserAccess(session);
        
        Product product = productService.getProductById(id);
        if (product == null) {
            return "redirect:/shop";
        }
        
        model.addAttribute("product", product);
        return "user/product-detail";
    }

    @GetMapping("/cart")
    public String cart(HttpSession session) {
        checkUserAccess(session);
        return "user/cart";
    }

    @GetMapping("/checkout")
    public String checkout(HttpSession session) {
        checkUserAccess(session);
        return "user/checkout";
    }

    private void checkUserAccess(HttpSession session) {
        if (session.getAttribute("userId") == null) {
            throw new SecurityException("Debe iniciar sesión para acceder a esta página");
        }
    }
}