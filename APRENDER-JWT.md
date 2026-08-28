# Aprender Spring Security con JWT

Guía paso a paso para este proyecto. Partimos de lo que **ya funciona** (httpBasic + `CustomUserDetailsService`) y llegamos a autenticación **stateless con JWT**.

---

## Lo que ya dominas (base)

| Pieza | Archivo | Para qué sirve |
|-------|---------|----------------|
| Usuario de dominio | `Empleado` + `Rol` | Tu modelo real (username, password, rol) |
| Puente con SS | `CustomUserDetailsService` | Convierte `Empleado` → `UserDetails` |
| Reglas HTTP | `SecurityConfig` | Quién entra a qué URL |
| Cifrado | `PasswordEncoder` (BCrypt) | Guardar/comparar contraseñas |
| Roles en métodos | `@PreAuthorize` en `TestController` | Autorización fina |

**Idea clave:** Spring Security no “conoce” a tu `Empleado` solo. Lo conoce porque tú lo traduces a `UserDetails`. Eso **se reutiliza igual con JWT**.

---

## ¿Por qué dejar httpBasic y usar JWT?

| httpBasic | JWT |
|-----------|-----|
| Envías usuario/contraseña en **cada** request | Login **una vez** → recibes un token |
| Ideal para pruebas rápidas / APIs internas | Ideal para APIs REST, SPAs, apps móviles |
| El servidor “recuerda” vía sesión o reauth | **Stateless**: el token lleva la identidad |
| Simple de configurar | Más piezas, pero el flujo es claro |

Con JWT el servidor **no guarda sesión**. En cada request valida la firma del token y arma el `Authentication` en el `SecurityContext`.

---

## Mapa mental del flujo JWT

```
1) Cliente POST /api/auth/login  { username, password }
2) SS autentica (AuthenticationManager + UserDetailsService + PasswordEncoder)
3) Si OK → JwtService genera token (header.payload.signature)
4) Cliente guarda el token
5) Cliente llama APIs con:  Authorization: Bearer <token>
6) JwtAuthFilter lee el header → valida token → carga UserDetails → setAuthentication
7) SecurityFilterChain aplica tus reglas (permitAll / authenticated / roles)
```

---

## Plan de aprendizaje (pasos)

Marca cada paso cuando lo completes. **Un paso a la vez.** No saltes: cada uno se apoya en el anterior.

### Paso 0 — Entender el cambio de arquitectura
- [ ] Repasar qué hace hoy `httpBasic` en `SecurityConfig`
- [ ] Entender **stateless**: `SessionCreationPolicy.STATELESS`
- [ ] Entender que el filtro JWT se inserta **antes** de `UsernamePasswordAuthenticationFilter`

**Resultado:** sabes *por qué* vamos a tocar el `SecurityFilterChain`.

---

### Paso 1 — Dependencias JWT
- [ ] Añadir librería JWT al `pom.xml` (jjwt u otra compatible con tu versión de Boot)
- [ ] Verificar que el proyecto compile

**Resultado:** puedes importar clases para crear/firmar/parsear tokens.

---

### Paso 2 — Configuración del secreto y tiempos
- [ ] Propiedades en `application.properties` / `application.yml`:
  - secreto de firma
  - tiempo de expiración del access token
- [ ] (Opcional) clase `@ConfigurationProperties` para leerlas tipadas

**Resultado:** el secreto y la expiración no están hardcodeados en el servicio.

---

### Paso 3 — `JwtService` (generar y validar)
- [x] Crear `JwtService` con métodos claros:
  - `generateToken(UserDetails)` / `generateToken(username, claims)`
  - `extractUsername(token)`
  - `isTokenValid(token, UserDetails)` (firma + expiración + subject)
- [x] Probar mentalmente el contenido del payload: `sub`, `iat`, `exp`, roles (si los metes)

**Resultado:** tienes la “fábrica” de tokens, aún sin login ni filtro.

---

### Paso 4 — DTOs y endpoint de login
- [x] `LoginRequest` (username, password)
- [x] `LoginResponse` (token, y opcionalmente username/rol)
- [x] `AuthController` → `POST /api/auth/login`
- [x] Usar `AuthenticationManager` para autenticar (no comparar passwords a mano)
- [x] Si autenticación OK → llamar a `JwtService` y devolver el token

**Resultado:** Postman/curl: login correcto → JWT; login malo → 401.

---

### Paso 5 — `JwtAuthenticationFilter`
- [x] Extender `OncePerRequestFilter`
- [x] Leer header `Authorization: Bearer ...`
- [x] Si hay token válido y aún no hay `Authentication` en el contexto:
  - extraer username
  - cargar `UserDetails` con `CustomUserDetailsService`
  - crear `UsernamePasswordAuthenticationToken` y ponerla en `SecurityContextHolder`
- [x] Continuar la cadena con `filterChain.doFilter(...)`

**Resultado:** el token “despierta” la identidad del empleado en cada request.

---

### Paso 6 — Reescribir `SecurityConfig` (de httpBasic → JWT)
- [x] Quitar `.httpBasic(...)` (o dejarlo solo temporalmente mientras pruebas)
- [x] `sessionManagement` → `STATELESS`
- [x] `permitAll` para `/api/auth/login` y `/api/publico/**`
- [x] Resto: `authenticated()` (roles siguen con `@PreAuthorize`)
- [x] Registrar `AuthenticationManager` como `@Bean`
- [x] Añadir el filtro: `.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)`

**Resultado:** la API ya no pide Basic Auth; pide Bearer token.

---

### Paso 7 — Probar el flujo completo
- [ ] Público sin token → 200
- [ ] Privado sin token → 401
- [ ] Login → obtener JWT
- [ ] Privado con `Authorization: Bearer <token>` → 200
- [ ] Token de USER en endpoint `@PreAuthorize("hasRole('ADMIN')")` → 403
- [ ] Token expirado / firmado con otro secreto → 401

**Resultado:** entiendes autenticación (quién eres) vs autorización (qué puedes).

---

### Paso 8 — Pulir y consolidar (opcional, cuando domines lo anterior)
- [ ] Manejo claro de errores de auth (mensajes JSON)
- [ ] Roles dentro del JWT vs solo en BD (pros/contras)
- [ ] Refresh token (concepto + cuándo hace falta)
- [ ] Logout / blacklist (por qué con JWT puro es distinto a sesión)
- [ ] CORS si consume un frontend

**Resultado:** pasas de “funciona” a “entiendo los bordes reales”.

---

## Orden de archivos que crearemos / tocaremos

```
pom.xml                          ← Paso 1
application.properties           ← Paso 2
jwt/JwtService.java              ← Paso 3
dto/LoginRequest.java            ← Paso 4
dto/LoginResponse.java           ← Paso 4
controller/AuthController.java   ← Paso 4
jwt/JwtAuthenticationFilter.java← Paso 5
config/SecurityConfig.java       ← Paso 6 (reescritura)
TestController.java              ← Paso 7 (pruebas; puede quedarse igual)
```

`CustomUserDetailsService` **casi no cambia**: sigue siendo el corazón para cargar al empleado.

---

## Reglas de estudio (para no frustrarnos)

1. **Un paso por sesión** (o máximo dos si el anterior quedó claro).
2. Al terminar un paso: **probar** antes de seguir.
3. Si algo falla: mirar primero el filtro y el `SecurityContext`, no “echar más código”.
4. No copies un tutorial entero de golpe: aquí construimos pieza a pieza sobre *tu* proyecto.

---

## Estado actual del progreso

- [x] Base httpBasic + UserDetails + SecurityConfig
- [x] Paso 0 — Arquitectura JWT
- [x] Paso 1 — Dependencias
- [x] Paso 2 — Propiedades
- [x] Paso 3 — JwtService
- [x] Paso 4 — Login
- [x] Paso 5 — Filtro
- [x] Paso 6 — SecurityConfig JWT
- [ ] Paso 7 — Pruebas E2E
- [ ] Paso 8 — Extras

---

## Cómo usaremos este archivo

- Tú dices: **“vamos al Paso N”** y lo implementamos juntos en el código.
- Al cerrar un paso, marcamos el checkbox aquí.
- Si algún día vuelves después de tiempo, este documento es el mapa.

Cuando quieras empezar, escribe: **“Paso 0”** o **“Paso 1”** y arrancamos.
