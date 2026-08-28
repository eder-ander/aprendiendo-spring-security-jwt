package intisoft2025.aprenderspringsecurity.controller;

import intisoft2025.aprenderspringsecurity.dto.LoginRequest;
import intisoft2025.aprenderspringsecurity.dto.LoginResponse;
import intisoft2025.aprenderspringsecurity.jwt.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * TRADUCCIÓN: "Controlador de Autenticación" (AuthController)
 * 
 * Expone los endpoints públicos para autenticarse y obtener tokens JWT.
 */
@RestController
@RequestMapping("/api/auth")

public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService){
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    /**
     * TRADUCCIÓN: "Iniciar Sesión" (login)
     * 1. Recibe las credenciales (username y password) del cliente en LoginRequest.
     * 2. Delega al AuthenticationManager la autenticación:
     *    - Llama internamente a CustomUserDetailsService para buscar al usuario.
     *    - Compara las contraseñas con PasswordEncoder (BCrypt).
     * 3. Si las credenciales son válidas, genera el token JWT con JwtService.
     * 4. Retorna el token y los datos básicos en LoginResponse.
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        // 1. Delegamos la autenticación al AuthenticationManager
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        // 2. Obtenemos el UserDetails autenticado
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        // 3. Generamos el token JWT
        String token = jwtService.generateToken(userDetails);

        // 4. Obtenemos el primer rol para informarlo en la respuesta (opcional)
        String rol = userDetails.getAuthorities().stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .orElse("ROLE_USER");

        // 5. Retornamos la respuesta con el token
        return ResponseEntity.ok(new LoginResponse(token, userDetails.getUsername(), rol));
    }
}
