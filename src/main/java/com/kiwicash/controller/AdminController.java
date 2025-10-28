package com.kiwicash.controller;

import com.kiwicash.entity.Product;
import com.kiwicash.service.ProductService;
import com.kiwicash.service.OrderService;
import com.kiwicash.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.concurrent.ExecutionException;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ProductService productService;
    private final OrderService orderService;
    private final UserService userService;

    public AdminController(ProductService productService, OrderService orderService, UserService userService) {
        this.productService = productService;
        this.orderService = orderService;
        this.userService = userService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpSession session) throws ExecutionException, InterruptedException {
        checkAdminAccess(session);
        
        model.addAttribute("totalProducts", productService.getAllProducts().size());
        model.addAttribute("totalOrders", orderService.getAllOrders().size());
        model.addAttribute("recentOrders", orderService.getAllOrders().stream().limit(5).toList());
        
        return "admin/dashboard";
    }

    @GetMapping("/products")
    public String products(Model model, HttpSession session) throws ExecutionException, InterruptedException {
        checkAdminAccess(session);
        
        model.addAttribute("products", productService.getAllProducts());
        model.addAttribute("categories", productService.getCategories());
        model.addAttribute("product", new Product()); // Para el formulario
        return "admin/products";
    }

    @PostMapping("/products")
    public String createProduct(@ModelAttribute Product product,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) throws ExecutionException, InterruptedException {
        checkAdminAccess(session);
        
        productService.createProduct(product);
        redirectAttributes.addFlashAttribute("success", "Producto creado exitosamente");
        return "redirect:/admin/products";
    }

    @PostMapping("/products/{id}/delete")
    public String deleteProduct(@PathVariable String id,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) throws ExecutionException, InterruptedException {
        checkAdminAccess(session);
        
        productService.deleteProduct(id);
        redirectAttributes.addFlashAttribute("success", "Producto eliminado exitosamente");
        return "redirect:/admin/products";
    }

    @GetMapping("/orders")
    public String orders(Model model, HttpSession session) throws ExecutionException, InterruptedException {
        checkAdminAccess(session);
        
        model.addAttribute("orders", orderService.getAllOrders());
        return "admin/orders";
    }

    @PostMapping("/orders/{id}/status")
    public String updateOrderStatus(@PathVariable String id,
                                   @RequestParam String status,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) throws ExecutionException, InterruptedException {
        checkAdminAccess(session);
        
        orderService.updateOrderStatus(id, status);
        redirectAttributes.addFlashAttribute("success", "Estado del pedido actualizado");
        return "redirect:/admin/orders";
    }

    private void checkAdminAccess(HttpSession session) {
        String userRole = (String) session.getAttribute("userRole");
        if (!"ADMIN".equals(userRole)) {
            throw new SecurityException("Acceso denegado. Se requieren privilegios de administrador.");
        }
    }
}