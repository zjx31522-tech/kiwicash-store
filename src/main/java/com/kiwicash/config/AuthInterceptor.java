package com.kiwicash.config;

import com.kiwicash.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, 
                           HttpServletResponse response, 
                           Object handler) throws Exception {
        
        HttpSession session = request.getSession();
        String requestURI = request.getRequestURI();

        // URLs públicas que no requieren autenticación
        if (requestURI.startsWith("/auth/") || 
            requestURI.startsWith("/css/") || 
            requestURI.startsWith("/js/") ||
            requestURI.equals("/") ||
            requestURI.startsWith("/images/")) {
            return true;
        }

        // Verificar si el usuario está autenticado
        User user = (User) session.getAttribute("user");
        if (user == null) {
            response.sendRedirect("/auth/login");
            return false;
        }

        // Verificar acceso de administrador para rutas /admin/**
        if (requestURI.startsWith("/admin/") && !user.isAdmin()) {
            response.sendRedirect("/shop");
            return false;
        }

        return true;
    }
}