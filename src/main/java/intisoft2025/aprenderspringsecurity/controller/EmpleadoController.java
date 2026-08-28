package intisoft2025.aprenderspringsecurity.controller;

import intisoft2025.aprenderspringsecurity.entity.Empleado;
import intisoft2025.aprenderspringsecurity.service.EmpleadoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * TRADUCCIÓN: "Controlador de Empleados" (EmpleadoController)
 * 
 * Expone las operaciones CRUD sobre la entidad Empleado, protegidas
 * según el rol del usuario autenticado (USER o ADMIN).
 */
@RestController
@RequestMapping("/api/empleados")
public class EmpleadoController {

    private final EmpleadoService empleadoService;

    /**
     * TRADUCCIÓN: Constructor de EmpleadoController (Inyección de dependencias convencional)
     */
    public EmpleadoController(EmpleadoService empleadoService) {
        this.empleadoService = empleadoService;
    }

    /**
     * TRADUCCIÓN: "Listar Todos los Empleados" (listar)
     * 
     * Permitido para usuarios con rol 'USER' o 'ADMIN'.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<Empleado>> listar() {
        return ResponseEntity.ok(empleadoService.listarTodos());
    }

    /**
     * TRADUCCIÓN: "Buscar Empleado por Identificador" (buscarPorId)
     * 
     * Permitido para usuarios con rol 'USER' o 'ADMIN'.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Empleado> buscarPorId(@PathVariable Long id) {
        return empleadoService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * TRADUCCIÓN: "Crear Nuevo Empleado" (crear)
     * 
     * Solo los usuarios con rol 'ADMIN' pueden crear nuevos empleados.
     * Obtenemos @AuthenticationPrincipal para saber qué administrador realizó el registro.
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Empleado> crear(
            @RequestBody Empleado empleado,
            @AuthenticationPrincipal UserDetails adminLogueado
    ) {
        System.out.println("📝 Creando empleado por el administrador: " + adminLogueado.getUsername());
        Empleado nuevoEmpleado = empleadoService.guardar(empleado);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoEmpleado);
    }

    /**
     * TRADUCCIÓN: "Eliminar Empleado" (eliminar)
     * 
     * Solo los usuarios con rol 'ADMIN' pueden eliminar empleados.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails adminLogueado
    ) {
        System.out.println("🗑️ Eliminando empleado ID " + id + " por el administrador: " + adminLogueado.getUsername());
        empleadoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
