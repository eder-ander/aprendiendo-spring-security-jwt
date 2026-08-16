package intisoft2025.aprenderspringsecurity.service;

import intisoft2025.aprenderspringsecurity.entity.Empleado;
import intisoft2025.aprenderspringsecurity.repository.EmpleadoRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final EmpleadoRepository empleadoRepository;

    public CustomUserDetailsService(EmpleadoRepository empleadoRepository){
        this.empleadoRepository = empleadoRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        //BUSCAMOS EMPLEADO POR USERNAME EN LA BASE DE DATOS
        Empleado empleado = empleadoRepository.findByUsername(username).
                orElseThrow(() -> new UsernameNotFoundException("No se encontro usuario con username = " + username));

        //CONVERTIMOS EL EMPLEADO A UN USERDATAILS DE SPRING SECURITY

        return User.builder()
                .username(empleado.getUsername())
                .password(empleado.getPassword())
                .roles(empleado.getRol().name())
                .build();

    }
}
