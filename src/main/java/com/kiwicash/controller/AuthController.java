package com.kiwicash.controller;

import com.google.firebase.auth.FirebaseAuthException;
import com.kiwicash.dto.LoginRequest;
import com.kiwicash.dto.RegisterRequest;
import com.kiwicash.entity.User;
import com.kiwicash.service.FirebaseAuthService;
import com.kiwicash.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.concurrent.ExecutionException;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final FirebaseAuthService firebaseAuthService;
    private final UserService userService;

    public AuthController(FirebaseAuthService firebaseAuthService, UserService userService) {
        this.firebaseAuthService = firebaseAuthService;
        this.userService = userService;
    }

    @GetMapping("/login")
    public String showLoginPage(Model model) {
        model.addAttribute("loginRequest", new LoginRequest());
        return "login";
    }

    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute RegisterRequest registerRequest,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        try {
            // Para demo, verificamos si es el primer usuario
            boolean isFirstUser = checkIfFirstUser();
            String role = isFirstUser ? "ADMIN" : "USER";
            
            User user = firebaseAuthService.registerUser(
                    registerRequest.getEmail(),
                    registerRequest.getPassword(),
                    registerRequest.getFirstName(),
                    registerRequest.getLastName(),
                    registerRequest.getPhone(),
                    role
            );

            userService.createUser(user);
            
            // Guardar en sesión (CORREGIDO)
            session.setAttribute("user", user);
            session.setAttribute("userId", user.getUid());
            session.setAttribute("userRole", user.getRole());

            redirectAttributes.addFlashAttribute("success", 
                    "¡Registro exitoso! Bienvenido a KIWICASH " + user.getFirstName());
            
            // Redirigir según el rol
            if (user.isAdmin()) {
                return "redirect:/admin/dashboard";
            } else {
                return "redirect:/shop";
            }
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", 
                    "Error en el registro: " + e.getMessage());
            return "redirect:/auth/register";
        }
    }

    @PostMapping("/login")
    public String loginUser(@ModelAttribute LoginRequest loginRequest,
                           HttpSession session,
                           RedirectAttributes redirectAttributes,
                           Model model) {
        try {
            User user = firebaseAuthService.loginUser(
                    loginRequest.getEmail(), 
                    loginRequest.getPassword()
            );

            // Obtener usuario completo de Firestore
            User fullUser = userService.getUserById(user.getUid());
            if (fullUser == null) {
                // Si no existe en Firestore, crearlo como USER
                fullUser = new User(user.getUid(), user.getEmail(), user.getFirstName(), 
                                  user.getLastName(), user.getPhone(), "USER");
                userService.createUser(fullUser);
            }

            // Guardar en sesión
            session.setAttribute("user", fullUser);
            session.setAttribute("userId", fullUser.getUid());
            session.setAttribute("userRole", fullUser.getRole());

            redirectAttributes.addFlashAttribute("success", 
                    "¡Bienvenido de nuevo " + fullUser.getFirstName() + "!");
            
            // Redirigir según el rol
            if (fullUser.isAdmin()) {
                return "redirect:/admin/dashboard";
            } else {
                return "redirect:/shop";
            }
            
        } catch (Exception e) {
            model.addAttribute("error", "Error en el login: " + e.getMessage());
            return "login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        redirectAttributes.addFlashAttribute("success", "Sesión cerrada correctamente");
        return "redirect:/auth/login";
    }

    private boolean checkIfFirstUser() {
        try {
            // Verificar si hay usuarios en la base de datos
            // Por ahora, siempre retornamos false para testing
            // En producción, implementar lógica real
            return false;
        } catch (Exception e) {
            return false;
        }
    }
}