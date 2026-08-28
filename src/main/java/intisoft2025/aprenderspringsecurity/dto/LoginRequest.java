package intisoft2025.aprenderspringsecurity.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * TRADUCCIÓN: "Solicitud de Inicio de Sesión" (LoginRequest)
 * 
 * DTO (Data Transfer Object) para transportar las credenciales
 * enviadas por el cliente en el cuerpo (JSON) del request POST /api/auth/login.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {
    private String username;
    private String password;
}
