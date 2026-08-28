package intisoft2025.aprenderspringsecurity.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * TRADUCCIÓN: "Controlador de Pruebas" (TestController)
 * 
 * Controlador demostrativo para probar diferentes niveles de seguridad,
 * roles y formas de obtener el usuario autenticado desde el JWT.
 */
@RestController
public class TestController {

    /**
     * TRADUCCIÓN: "Saludo Público" (holaPublico)
     * 
     * Endpoint totalmente PÚBLICO (configurado en permitAll en SecurityConfig).
     * No requiere token Bearer en la cabecera.
     */
    @GetMapping("/api/publico/hola")
    public ResponseEntity<String> holaPublico() {
        return ResponseEntity.ok("🌐 ¡Hola! Este endpoint es PÚBLICO y cualquiera puede verlo sin autenticarse.");
    }

    /**
     * TRADUCCIÓN: "Mi Información Personal" (miInformacion)
     * 
     * Endpoint PRIVADO para CUALQUIER usuario con token válido (USER, ADMIN, SUPERADMIN).
     * Usa la forma recomendada: @AuthenticationPrincipal UserDetails.
     */
    @GetMapping("/api/privado/quien-soy")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> miInformacion(@AuthenticationPrincipal UserDetails userDetails) {
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("mensaje", "Token válido y autenticación exitosa.");
        respuesta.put("username", userDetails.getUsername());
        respuesta.put("roles", userDetails.getAuthorities());
        return ResponseEntity.ok(respuesta);
    }

    /**
     * TRADUCCIÓN: "Panel Exclusivo de Administrador" (panelAdmin)
     * 
     * Endpoint protegido exclusivamente para usuarios con rol 'ADMIN'.
     * Si un usuario con rol 'USER' intenta acceder, recibirá HTTP 403 Forbidden.
     */
    @PostMapping("/api/privado/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> panelAdmin(Authentication authentication) {
        return ResponseEntity.ok("👑 Bienvenido al panel de control, Administrador: " + authentication.getName());
    }

    /**
     * TRADUCCIÓN: "Área Compartida" (areaCompartida)
     * 
     * Endpoint protegido que permite el acceso a usuarios con rol 'USER' o 'ADMIN'.
     */
    @GetMapping("/api/privado/recursos")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<String> areaCompartida(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok("📂 Recursos compartidos cargados para: " + userDetails.getUsername());
    }
}
