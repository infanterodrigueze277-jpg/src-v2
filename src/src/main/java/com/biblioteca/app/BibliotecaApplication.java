package com.biblioteca.app;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.biblioteca.app.modelo.Role;
import com.biblioteca.app.repositorio.RoleRepositorio;
import com.biblioteca.app.servicio.UsuarioServicio;

@SpringBootApplication
public class BibliotecaApplication {


    public static void main(String[] args) {
        SpringApplication.run(BibliotecaApplication.class, args);
    }

    // Crea roles y usuario admin/bibliotecario inicial al arrancar si no existen
    @Bean
    public CommandLineRunner init(RoleRepositorio roleRepo, UsuarioServicio usuarioServicio) {
        return args -> {
            try {
                // Crear roles si no existen - buscar por ROLE_USUARIO
                if (roleRepo.findByNombre("ROLE_USUARIO").isEmpty()) {
                    Role adminRole = new Role("ROLE_ADMIN");
                    adminRole.setDescripcion("Administrador del sistema con acceso completo");
                    roleRepo.save(adminRole);

                    Role bibliotecarioRole = new Role("ROLE_BIBLIOTECARIO");
                    bibliotecarioRole.setDescripcion("Bibliotecario con permisos de gestión de libros y préstamos");
                    roleRepo.save(bibliotecarioRole);

                    Role usuarioRole = new Role("ROLE_USUARIO");
                    usuarioRole.setDescripcion("Usuario estándar con permisos básicos");
                    roleRepo.save(usuarioRole);

                    System.out.println("✓ Roles creados exitosamente");
                }

                // crear admin si no existe
                usuarioServicio.crearUsuarioAdminSiNoExiste("admin", "admin@local", "admin123");
                System.out.println("✓ Usuario admin disponible");

                // crear bibliotecario si no existe
                usuarioServicio.crearUsuarioBibliotecarioSiNoExiste("bibliotecario", "biblio@local", "biblio123");
                System.out.println("✓ Usuario bibliotecario disponible");
            } catch (Exception e) {
                System.err.println("✗ Error en inicialización: " + e.getMessage());
            }
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
