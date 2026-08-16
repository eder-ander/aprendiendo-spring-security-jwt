package intisoft2025.aprenderspringsecurity.repository;

import intisoft2025.aprenderspringsecurity.entity.Empleado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmpleadoRepository extends JpaRepository<Empleado, Long> {
    Optional<Empleado> findByUsername(String username);
}
