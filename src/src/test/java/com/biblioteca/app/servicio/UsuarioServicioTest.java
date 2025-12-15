package com.biblioteca.app.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import com.biblioteca.app.modelo.Role;
import com.biblioteca.app.modelo.Usuario;
import com.biblioteca.app.repositorio.RoleRepositorio;
import com.biblioteca.app.repositorio.UsuarioRepositorio;

@SpringBootTest
@ActiveProfiles("test")
class UsuarioServicioTest {

    @Autowired
    UsuarioServicio usuarioServicio;
    @Autowired
    UsuarioRepositorio usuarioRepo;
    @Autowired
    RoleRepositorio roleRepo;
    @Autowired
    PasswordEncoder passwordEncoder;

    @BeforeEach
    void setup() {
        // Ensure roles exist
        if (roleRepo.findByNombre("ROLE_USUARIO").isEmpty()) {
            roleRepo.save(new Role("ROLE_USUARIO"));
        }
        if (roleRepo.findByNombre("ROLE_ADMIN").isEmpty()) {
            roleRepo.save(new Role("ROLE_ADMIN"));
        }
    }

    @Test
    void registrarUsuario_ok() {
        Usuario u = new Usuario();
        u.setUsername("testuser");
        u.setEmail("test@local");
        u.setPassword("secret");

        Usuario saved = usuarioServicio.registrarUsuario(u, "ROLE_USUARIO");

        assertNotNull(saved.getId());
        assertNotEquals("secret", saved.getPassword());
        assertTrue(passwordEncoder.matches("secret", saved.getPassword()));
        assertEquals(1, saved.getRoles().size());
        assertTrue(saved.getRoles().stream().map(Role::getNombre).anyMatch("ROLE_USUARIO"::equals));
    }

    @Test
    void registrarUsuario_duplicado_username() {
        Usuario u1 = new Usuario();
        u1.setUsername("dupuser");
        u1.setEmail("dup1@local");
        u1.setPassword("x");
        usuarioServicio.registrarUsuario(u1, "ROLE_USUARIO");

        Usuario u2 = new Usuario();
        u2.setUsername("dupuser");
        u2.setEmail("dup2@local");
        u2.setPassword("y");
        RuntimeException ex = assertThrows(RuntimeException.class, () -> usuarioServicio.registrarUsuario(u2, "ROLE_USUARIO"));
        assertTrue(ex.getMessage().toLowerCase().contains("usuario"));
    }

    @Test
    void registrarUsuario_duplicado_email() {
        Usuario u1 = new Usuario();
        u1.setUsername("dupemail1");
        u1.setEmail("dup@local");
        u1.setPassword("x");
        usuarioServicio.registrarUsuario(u1, "ROLE_USUARIO");

        Usuario u2 = new Usuario();
        u2.setUsername("dupemail2");
        u2.setEmail("dup@local");
        u2.setPassword("y");
        RuntimeException ex = assertThrows(RuntimeException.class, () -> usuarioServicio.registrarUsuario(u2, "ROLE_USUARIO"));
        assertTrue(ex.getMessage().toLowerCase().contains("email"));
    }
}
