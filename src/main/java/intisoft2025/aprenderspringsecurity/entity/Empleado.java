package intisoft2025.aprenderspringsecurity.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;


@Entity
@Table(name = "empleados")
@Getter
@Setter
public class Empleado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String username;
    private String password;

    @Enumerated(EnumType.STRING)
    private Rol rol;

    public Empleado(){
        System.out.println("Empleado creado");
    }
}