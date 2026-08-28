# 🛡️ Aprender Spring Security + JWT (Stateless)

Proyecto formativo y práctico de **Spring Boot 4 (Java 21)** para dominar la transición desde una autenticación básica tradicional (**HTTP Basic**) hacia una arquitectura desacoplada y sin estado (**Stateless con JWT**).

---

## 🚀 Tecnologías y Stack

- **Java:** 21 (LTS)
- **Spring Boot:** 4.1.0
- **Spring Security:** 6+ / 7
- **JWT (Java JWT - JJWT):** 0.12.7 (`jjwt-api`, `jjwt-impl`, `jjwt-jackson`)
- **Persistencia:** Spring Data JPA + Base de Datos H2 (en memoria)
- **Herramientas:** Maven, Lombok

---

## 🗺️ Mapa de Aprendizaje Paso a Paso

El proyecto fue construido y refactorizado de manera progresiva, siguiendo el siguiente orden lógico:

```
Paso 0: Arquitectura Stateless (Conceptos de por qué JWT y el ciclo de vida)
  │
Paso 1: Dependencias JJWT en pom.xml
  │
Paso 2: Configuración de secreto y expiración en application.properties
  │
Paso 3: JwtService (Fábrica: Generar, extraer claims, validar expiración y firma)
  │
Paso 4: DTOs (LoginRequest / LoginResponse) + AuthController + AuthenticationManager
  │
Paso 5: JwtAuthenticationFilter (OncePerRequestFilter para cabecera Bearer)
  │
Paso 6: SecurityConfig (Desactivar CSRF, SessionCreationPolicy.STATELESS, addFilterBefore)
  │
Paso 7: Controladores, Autorización fina (@PreAuthorize) y @AuthenticationPrincipal
```

---

## 👥 Usuarios de Prueba (Cargados al Iniciar)

Al arrancar la aplicación, un `CommandLineRunner` inserta automáticamente los siguientes usuarios con contraseñas encriptadas con **BCrypt**:

| Username | Contraseña (texto plano) | Rol | Permisos |
| :--- | :--- | :--- | :--- |
| `carlos` | `1234` | `ROLE_USER` | Consultar empleados y recursos compartidos |
| `admin` | `admin123` | `ROLE_ADMIN` | Crear, listar, eliminar empleados y panel admin |
| `ander` | `ander123` | `ROLE_USER` | Consultar empleados y recursos compartidos |

---

## 📡 Catálogo de Endpoints REST

### 1. Autenticación y Endpoints Públicos (Sin Token)

| Método | Endpoint | Descripción | Acceso |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Inicia sesión y devuelve un token JWT | `permitAll` |
| `GET` | `/api/publico/hola` | Saludo público informativo | `permitAll` |

### 2. Endpoints de Demostración de Seguridad (`TestController`)

| Método | Endpoint | Seguridad / Anotación | Acceso Permitido |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/privado/quien-soy` | `@PreAuthorize("isAuthenticated()")` | Cualquier usuario logueado |
| `POST` | `/api/privado/admin` | `@PreAuthorize("hasRole('ADMIN')")` | Solo usuarios con rol `ADMIN` |
| `GET` | `/api/privado/recursos` | `@PreAuthorize("hasAnyRole('USER', 'ADMIN')")` | Usuarios con rol `USER` o `ADMIN` |

### 3. Gestión de Empleados (`EmpleadoController`)

| Método | Endpoint | Seguridad / Anotación | Acceso Permitido |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/empleados` | `@PreAuthorize("hasAnyRole('USER', 'ADMIN')")` | `USER` y `ADMIN` |
| `GET` | `/api/empleados/{id}` | `@PreAuthorize("hasAnyRole('USER', 'ADMIN')")` | `USER` y `ADMIN` |
| `POST` | `/api/empleados` | `@PreAuthorize("hasRole('ADMIN')")` | Solo `ADMIN` (audita con `@AuthenticationPrincipal`) |
| `DELETE` | `/api/empleados/{id}` | `@PreAuthorize("hasRole('ADMIN')")` | Solo `ADMIN` (audita con `@AuthenticationPrincipal`) |

---

## 🧪 Cómo Ejecutar y Probar con `curl`

### 1. Iniciar la aplicación
```bash
./mvnw spring-boot:run
```

### 2. Iniciar Sesión (Obtener Token)
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "admin", "password": "admin123"}'
```
**Respuesta:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsImlhdCI6...",
  "username": "admin",
  "rol": "ROLE_ADMIN"
}
```

### 3. Consumir un Endpoint Privado con el Token Bearer
```bash
export TOKEN="<pega_aqui_el_token>"

curl -X GET http://localhost:8080/api/privado/quien-soy \
  -H "Authorization: Bearer $TOKEN"
```

### 4. Probar Control de Roles (403 Forbidden vs 200 OK)
Si intentas acceder a `/api/privado/admin` con el token del usuario `carlos` (`ROLE_USER`):
```bash
curl -X POST http://localhost:8080/api/privado/admin \
  -H "Authorization: Bearer $TOKEN_CARLOS"
# Resultado: 403 Forbidden
```

---

## 🏗️ Estructura del Código Fuente

```
src/main/java/intisoft2025/aprenderspringsecurity/
├── AprenderSpringSecurityApplication.java   # Main + Seed de usuarios H2
├── config/
│   └── SecurityConfig.java                  # FilterChain, STATELESS, BCrypt, addFilterBefore
├── controller/
│   ├── AuthController.java                  # POST /api/auth/login
│   ├── EmpleadoController.java              # CRUD protegido de empleados
│   └── TestController.java                  # Endpoints de pruebas de roles
├── dto/
│   ├── LoginRequest.java                    # Request con username y password
│   └── LoginResponse.java                   # Response con JWT, username y rol
├── entity/
│   ├── Empleado.java                        # Entidad JPA
│   └── Rol.java                             # Enum (USER, ADMIN, SUPERADMIN)
├── jwt/
│   ├── JwtAuthenticationFilter.java         # Filtro OncePerRequestFilter (Bearer token)
│   └── JwtService.java                      # Generación, firma y validación de tokens
├── repository/
│   └── EmpleadoRepository.java              # Repositorio JPA
└── service/
    ├── CustomUserDetailsService.java        # Conversor Empleado -> UserDetails
    └── EmpleadoService.java                 # Lógica de negocio de empleados
```

---

## 📖 Documentación Adicional en este Repositorio

- **[APRENDER-JWT.md](APRENDER-JWT.md):** Mapa de ruta formativo paso a paso con checkboxes de progreso.
- **[GUIA-CONTROLADORES-Y-CUSTOM-USERDETAILS.md](GUIA-CONTROLADORES-Y-CUSTOM-USERDETAILS.md):** Guía avanzada sobre argumentos de controlador (`Authentication` vs `@AuthenticationPrincipal`) y manejo de usuarios multi-empresa.
- **[PROMPT-TRASPASO-JWT.md](PROMPT-TRASPASO-JWT.md):** Prompt para transferir el contexto a otros agentes o modelos de IA.
