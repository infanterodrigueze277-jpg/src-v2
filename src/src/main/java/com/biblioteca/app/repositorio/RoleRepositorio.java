package com.biblioteca.app.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import com.biblioteca.app.modelo.Role;

public interface RoleRepositorio extends JpaRepository<Role, Long> {
    Optional<Role> findByNombre(String nombre);
}
