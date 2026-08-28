# 📘 Guía Definitiva: Controladores, Argumentos de Seguridad y Datos Personalizados en Spring Security + JWT

Esta guía reúne las mejores prácticas y patrones de diseño para proteger controladores, recibir la información del usuario autenticado y manejar datos personalizados de negocio (como `empresaId`, `tenantId`, sucursal o roles avanzados) en Spring Boot 3 / 4 con JWT.

---

## 📑 Tabla de Contenidos
1. [Protección de Endpoints con `@PreAuthorize`](#1-protección-de-endpoints-con-preauthorize)
2. [Los 2 Tipos de Argumentos en Métodos de Controlador](#2-los-2-tipos-de-argumentos-en-métodos-de-controlador)
   - [`Authentication authentication`](#a-authentication-authentication-el-paquete-completo)
   - [`@AuthenticationPrincipal UserDetails userDetails`](#b-authenticationprincipal-userdetails-el-acceso-directo)
   - [Tabla Comparativa](#tabla-comparativa)
3. [Datos Personalizados de Negocio (Multi-empresa / Tenant)](#3-datos-personalizados-de-negocio-multi-empresa--tenant)
   - [Estrategia 1: Clase Personalizada `UserDetails` (Recomendada)](#estrategia-1-clase-personalizada-userdetails-recomendada)
   - [Estrategia 2: Extra Claims en el Token JWT](#estrategia-2-extra-claims-en-el-token-jwt)
4. [Ejemplo Completo de Endpoints Listos para Replicar](#4-ejemplo-completo-de-endpoints-listos-para-replicar)

---

## 1. Protección de Endpoints con `@PreAuthorize`

Para usar estas anotaciones, asegúrate de tener `@EnableMethodSecurity` en tu `SecurityConfig.java`.

### A. Para un rol exclusivo
```java
@PostMapping("/api/productos/crear")
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<Producto> crearProducto(@RequestBody ProductoDTO dto) {
    return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(dto));
}
```
> **Nota sobre el prefijo `ROLE_`:** Spring Security asocia automáticamente `hasRole('ADMIN')` con la autoridad `ROLE_ADMIN` almacenada en el usuario.

### B. Para múltiples roles permitidos
```java
@GetMapping("/api/reportes/ventas")
@PreAuthorize("hasAnyRole('ADMIN', 'SUPERVISOR', 'GERENTE')")
public ResponseEntity<Reporte> obtenerReporteVentas() {
    return ResponseEntity.ok(reporteService.generar());
}
```

### C. Para cualquier usuario autenticado (sin importar su rol)
```java
@GetMapping("/api/perfil/mi-cuenta")
@PreAuthorize("isAuthenticated()")
public ResponseEntity<PerfilDTO> verMiCuenta(@AuthenticationPrincipal UserDetails user) {
    return ResponseEntity.ok(perfilService.buscarPorUsername(user.getUsername()));
}
```

### D. Proteger toda una clase de controlador
```java
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')") // Todos los endpoints aquí requerirán ADMIN
public class AdminPanelController {
    // ...
}
```

---

## 2. Los 2 Tipos de Argumentos en Métodos de Controlador

Cuando una petición llega con `Authorization: Bearer <token>`, el filtro `JwtAuthenticationFilter` almacena la autenticación en el `SecurityContext`. En los métodos de tu controlador puedes recibir esa información de dos formas:

```
┌─────────────────────────────────────────────────────────────┐
│  Objeto: Authentication (El Sobre de Seguridad Completo)    │
│                                                             │
│  ├─ Principal: [ UserDetails: username, password, roles ]   │ <── @AuthenticationPrincipal
│  ├─ Authorities: [ ROLE_ADMIN, ROLE_USER ]                  │
│  ├─ Details: [ IP remota: 192.168.1.5, Session ID, etc. ]   │
│  ├─ Credentials: [ null ]                                   │
│  └─ isAuthenticated: true                                   │
└─────────────────────────────────────────────────────────────┘
```

---

### A. `Authentication authentication` (El Paquete Completo)

Inyecta el objeto global de seguridad de Spring.

```java
@PostMapping("/api/admin/accion-critica")
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<String> accionCritica(Authentication authentication) {
    String username = authentication.getName();
    var roles = authentication.getAuthorities();
    var detallesWeb = authentication.getDetails(); // Dirección IP, headers, etc.

    return ResponseEntity.ok("Acción registrada para el usuario: " + username);
}
```

* **Cuándo usarlo:**
  - Si necesitas auditar detalles técnicos como la **dirección IP** remota (`authentication.getDetails()`).
  - Si necesitas consultar el estado general de autenticación.

---

### B. `@AuthenticationPrincipal UserDetails userDetails` (El Acceso Directo)

Desempaqueta directamente el `Principal` contenido en la autenticación, entregándolo listo y tipado.

```java
@GetMapping("/api/privado/mis-datos")
@PreAuthorize("isAuthenticated()")
public ResponseEntity<String> misDatos(@AuthenticationPrincipal UserDetails userDetails) {
    return ResponseEntity.ok("Hola " + userDetails.getUsername() + ", tus roles son: " + userDetails.getAuthorities());
}
```

* **Cuándo usarlo (⭐ Recomendado en el 90% de los casos):**
  - Cuando solo requieres saber **quién es el usuario** y sus datos para tu lógica de negocio.
  - Es más limpio, explícito y evita casts manuales `(UserDetails) authentication.getPrincipal()`.

---

### Tabla Comparativa

| Aspecto | `Authentication authentication` | `@AuthenticationPrincipal UserDetails user` |
| :--- | :--- | :--- |
| **Contenido** | Toda la sesión de seguridad y request web | Solo el objeto de identidad del usuario (`Principal`) |
| **Acceso a IP / WebDetails** |  Sí (`authentication.getDetails()`) | ❌ No |
| **Anotación requerida** | ❌ No |  Sí (`@AuthenticationPrincipal`) |
| **Casting necesario** | Sí, si requieres métodos de tu clase propia | ❌ No, se inyecta directamente tipado |
| **Legibilidad** | General | Muy limpio y enfocado a negocio |

---

## 3. Datos Personalizados de Negocio (Multi-empresa / Tenant)

¿Qué pasa si en tus endpoints necesitas saber **a qué empresa (`empresaId`)**, sucursal o país pertenece el usuario autenticado sin tener que volver a consultar la base de datos en cada controlador?

### Estrategia 1: Clase Personalizada `UserDetails` (La Mejor Práctica)

#### Paso 1: Crear la clase `EmpleadoPrincipal` (o `UsuarioPrincipal`)
```java
package intisoft2025.aprenderspringsecurity.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;

public class EmpleadoPrincipal implements UserDetails {

    private final Long id;
    private final String username;
    private final String password;
    private final Long empresaId;       // <-- Dato personalizado de tu negocio
    private final String nombreCompleto; // <-- Otro dato útil
    private final Collection<? extends GrantedAuthority> authorities;

    public EmpleadoPrincipal(
            Long id,
            String username,
            String password,
            Long empresaId,
            String nombreCompleto,
            Collection<? extends GrantedAuthority> authorities
    ) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.empresaId = empresaId;
        this.nombreCompleto = nombreCompleto;
        this.authorities = authorities;
    }

    public Long getId() { return id; }
    public Long getEmpresaId() { return empresaId; }
    public String getNombreCompleto() { return nombreCompleto; }

    @Override
    public String getUsername() { return username; }

    @Override
    public String getPassword() { return password; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }
}
```

#### Paso 2: Devolverlo en `CustomUserDetailsService`
```java
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final EmpleadoRepository empleadoRepository;

    public CustomUserDetailsService(EmpleadoRepository empleadoRepository) {
        this.empleadoRepository = empleadoRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Empleado empleado = empleadoRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        return new EmpleadoPrincipal(
                empleado.getId(),
                empleado.getUsername(),
                empleado.getPassword(),
                empleado.getEmpresa() != null ? empleado.getEmpresa().getId() : null,
                empleado.getNombre(),
                List.of(new SimpleGrantedAuthority("ROLE_" + empleado.getRol().name()))
        );
    }
}
```

#### Paso 3: Consumirlo directo en tus Controladores con `@AuthenticationPrincipal`
```java
@GetMapping("/api/facturas")
@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
public ResponseEntity<List<Factura>> listarFacturasDeMiEmpresa(
        @AuthenticationPrincipal EmpleadoPrincipal user
) {
    // Tienes la empresa y el ID disponibles inmediatamente sin ir a la BD:
    Long empresaId = user.getEmpresaId();
    String nombre = user.getNombreCompleto();

    return ResponseEntity.ok(facturaService.listarPorEmpresa(empresaId));
}
```

---

### Estrategia 2: Extra Claims en el Token JWT

Si deseas que el cliente (frontend como Angular, React o móvil) también pueda leer el `empresaId` directamente decodificando el JWT:

```java
// En JwtService.java
public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
    return Jwts.builder()
            .claims(extraClaims) // Ej: Map.of("empresaId", 42, "email", "carlos@empresa.com")
            .subject(userDetails.getUsername())
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + expirationMs))
            .signWith(secretKey)
            .compact();
}
```

---

## 4. Ejemplo Completo de Endpoints Listos para Replicar

Aquí tienes una plantilla limpia de controlador que puedes usar como referencia en futuros proyectos:

```java
package com.tuempresa.proyecto.controller;

import com.tuempresa.proyecto.dto.ProductoDTO;
import com.tuempresa.proyecto.security.UsuarioPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService productoService;

    // Inyección de dependencias convencional por constructor
    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    // 1. Público: cualquiera puede consultar el catálogo
    @GetMapping("/catalogo")
    public ResponseEntity<List<ProductoDTO>> catalogo() {
        return ResponseEntity.ok(productoService.obtenerCatalogo());
    }

    // 2. Usuarios con rol USER o ADMIN: listar productos de su empresa
    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<ProductoDTO>> listar(@AuthenticationPrincipal UsuarioPrincipal user) {
        return ResponseEntity.ok(productoService.listarPorEmpresa(user.getEmpresaId()));
    }

    // 3. Solo ADMIN: crear nuevo producto auditando quién lo hizo
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductoDTO> crear(
            @RequestBody ProductoDTO dto,
            @AuthenticationPrincipal UsuarioPrincipal admin
    ) {
        dto.setCreadoPorUsuarioId(admin.getId());
        dto.setEmpresaId(admin.getEmpresaId());
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.guardar(dto));
    }

    // 4. Solo ADMIN: eliminar producto
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
```
