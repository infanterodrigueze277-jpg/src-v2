package com.biblioteca.app.repositorio;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.biblioteca.app.modelo.Editorial;

public interface EditorialRepositorio extends JpaRepository<Editorial, Long> {
    List<Editorial> findByActivoTrue();
}
