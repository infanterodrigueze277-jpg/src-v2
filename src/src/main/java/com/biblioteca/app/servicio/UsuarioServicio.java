package com.biblioteca.app.servicio;

import java.util.Set;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.biblioteca.app.modelo.Role;
import com.biblioteca.app.modelo.Usuario;
import com.biblioteca.app.repositorio.RoleRepositorio;
import com.biblioteca.app.repositorio.UsuarioRepositorio;

@Service
public class UsuarioServicio {
    private final UsuarioRepositorio usuarioRepo;
    private final RoleRepositorio roleRepo;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServicio(UsuarioRepositorio urepo, RoleRepositorio rrepo, PasswordEncoder encoder) {
        this.usuarioRepo = urepo;
        this.roleRepo = rrepo;
        this.passwordEncoder = encoder;
    }

    @Transactional
    public Usuario registrarUsuario(Usuario u, String rolNombre) {
        if (usuarioRepo.existsByUsername(u.getUsername())) {
            throw new RuntimeException("Nombre de usuario ya existe");
        }
        if (usuarioRepo.existsByEmail(u.getEmail())) {
            throw new RuntimeException("Email ya registrado");
        }
        if (u.getPassword() == null || u.getPassword().isEmpty()) {
            throw new RuntimeException("La contraseña no puede estar vacía");
        }
        u.setPassword(passwordEncoder.encode(u.getPassword()));
        Role rol = roleRepo.findByNombre(rolNombre)
            .orElseThrow(() -> new RuntimeException("El rol " + rolNombre + " no existe en el sistema"));
        u.setRoles(Set.of(rol));
        return usuarioRepo.save(u);
    }

    // Crear admin inicial
    @Transactional
    public void crearUsuarioAdminSiNoExiste(String username, String email, String password) {
        if (usuarioRepo.existsByUsername(username)) return;
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(password));
        Role rol = roleRepo.findByNombre("ROLE_ADMIN")
            .orElseThrow(() -> new RuntimeException("El rol ROLE_ADMIN no existe"));
        u.setRoles(Set.of(rol));
        usuarioRepo.save(u);
    }

    @Transactional
    public void crearUsuarioBibliotecarioSiNoExiste(String username, String email, String password) {
        if (usuarioRepo.existsByUsername(username)) return;
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(password));
        Role rol = roleRepo.findByNombre("ROLE_BIBLIOTECARIO")
            .orElseThrow(() -> new RuntimeException("El rol ROLE_BIBLIOTECARIO no existe"));
        u.setRoles(Set.of(rol));
        usuarioRepo.save(u);
    }
}
