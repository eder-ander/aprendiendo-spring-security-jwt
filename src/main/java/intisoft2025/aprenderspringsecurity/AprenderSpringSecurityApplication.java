package intisoft2025.aprenderspringsecurity;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AprenderSpringSecurityApplication implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(AprenderSpringSecurityApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("Backend Iniciado :)");
    }
}
