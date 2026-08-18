package intisoft2025.aprenderspringsecurity.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/api/publico/hola")
    public String holaPublico() {
        return "🌐 ¡Hola! Este endpoint es PÚBLICO y cualquiera puede verlo sin autenticarse.";
    }

    @PostMapping("/api/privado/perfil")
    @PreAuthorize("hasRole('ADMIN')")
    public String perfilPrivado(Authentication authentication) {
        return "¡Bienvenido " + authentication.getName() + "! Accediste a un endpoint PROTEGIDO. Roles: " + authentication.getAuthorities();
    }
}
