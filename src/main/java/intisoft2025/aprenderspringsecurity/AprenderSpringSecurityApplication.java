package intisoft2025.aprenderspringsecurity;

import intisoft2025.aprenderspringsecurity.entity.Empleado;
import intisoft2025.aprenderspringsecurity.entity.Rol;
import intisoft2025.aprenderspringsecurity.repository.EmpleadoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class AprenderSpringSecurityApplication implements CommandLineRunner {

    private final EmpleadoRepository empleadoRepository;
    private final PasswordEncoder passwordEncoder;

    public AprenderSpringSecurityApplication(EmpleadoRepository empleadoRepository, PasswordEncoder passwordEncoder){
        this.empleadoRepository = empleadoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public static void main(String[] args) {
        SpringApplication.run(AprenderSpringSecurityApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        Empleado emp1 = new Empleado();
        emp1.setNombre("Carlos Pérez");
        emp1.setUsername("carlos");
        emp1.setPassword(passwordEncoder.encode("1234"));
        emp1.setRol(Rol.USER);
        empleadoRepository.save(emp1);

        Empleado admin = new Empleado();
        admin.setNombre("Ana López (Admin)");
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRol(Rol.ADMIN);
        empleadoRepository.save(admin);

        Empleado emp2 = new Empleado();
        emp2.setNombre("EDE ANDER");
        emp2.setUsername("ander");
        emp2.setPassword(passwordEncoder.encode("ander123"));
        emp2.setRol(Rol.USER);
        empleadoRepository.save(emp2);

        System.out.println(" Empleados de prueba insertados en la Base de Datos H2.");

    }
}
