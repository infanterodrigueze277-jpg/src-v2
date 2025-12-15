package com.biblioteca.app.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import com.biblioteca.app.modelo.Autor;
import com.biblioteca.app.modelo.Categoria;
import com.biblioteca.app.modelo.Libro;
import com.biblioteca.app.modelo.Prestamo;
import com.biblioteca.app.modelo.Role;
import com.biblioteca.app.modelo.Usuario;
import com.biblioteca.app.repositorio.AutorRepositorio;
import com.biblioteca.app.repositorio.CategoriaRepositorio;
import com.biblioteca.app.repositorio.LibroRepositorio;
import com.biblioteca.app.repositorio.PrestamoRepositorio;
import com.biblioteca.app.repositorio.RoleRepositorio;
import com.biblioteca.app.repositorio.UsuarioRepositorio;

@SpringBootTest
@ActiveProfiles("test")
class PrestamoServicioTest {

    @Autowired PrestamoServicio prestamoServicio;
    @Autowired PrestamoRepositorio prestamoRepo;
    @Autowired LibroRepositorio libroRepo;
    @Autowired UsuarioRepositorio usuarioRepo;
    @Autowired AutorRepositorio autorRepo;
    @Autowired CategoriaRepositorio categoriaRepo;
    @Autowired RoleRepositorio roleRepo;
    @Autowired PasswordEncoder passwordEncoder;

    Long libroId;
    String username;

    @BeforeEach
    void setup() {
        // Ensure roles
        roleRepo.findByNombre("ROLE_USUARIO").orElseGet(() -> roleRepo.save(new Role("ROLE_USUARIO")));

        // Autor y categoria
        Autor autor = autorRepo.save(new Autor("Autor Test"));
        Categoria categoria = categoriaRepo.save(new Categoria("Categoria Test"));

        Libro libro = new Libro();
        libro.setTitulo("Libro Test");
        libro.setAutor(autor);
        libro.setCategoria(categoria);
        libro.setCopias(2);
        libro.setDisponibles(2);
        libro = libroRepo.save(libro);
        libroId = libro.getId();

        Usuario u = new Usuario();
        u.setUsername("user-prestamo");
        u.setEmail("user-prestamo@local");
        u.setPassword(passwordEncoder.encode("x"));
        u.setRoles(java.util.Set.of(roleRepo.findByNombre("ROLE_USUARIO").get()));
        usuarioRepo.save(u);
        username = u.getUsername();
    }

    @Test
    void prestar_y_devolver_flujo_basico() {
        prestamoServicio.registrarPrestamo(libroId, username);

        Libro libro = libroRepo.findById(libroId).orElseThrow();
        assertEquals(1, libro.getDisponibles());

        List<Prestamo> prestamos = prestamoRepo.findAll();
        assertFalse(prestamos.isEmpty());
        Prestamo p = prestamos.get(0);
        assertEquals("ACTIVO", p.getEstado());

        prestamoServicio.registrarDevolucion(p.getId());

        Prestamo p2 = prestamoRepo.findById(p.getId()).orElseThrow();
        assertEquals("DEVUELTO", p2.getEstado());
        Libro libro2 = libroRepo.findById(libroId).orElseThrow();
        assertEquals(2, libro2.getDisponibles());
    }
}
