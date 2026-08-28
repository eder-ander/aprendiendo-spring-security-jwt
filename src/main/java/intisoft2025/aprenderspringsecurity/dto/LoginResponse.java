package intisoft2025.aprenderspringsecurity.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * TRADUCCIÓN: "Respuesta de Inicio de Sesión" (LoginResponse)
 * 
 * DTO que devuelve el servidor tras una autenticación exitosa,
 * conteniendo el token JWT y datos útiles del usuario.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    private String token;
    private String username;
    private String rol;
}
