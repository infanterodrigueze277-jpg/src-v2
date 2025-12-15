package com.biblioteca.app.repositorio;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.biblioteca.app.modelo.Categoria;

public interface CategoriaRepositorio extends JpaRepository<Categoria, Long> {
    List<Categoria> findByActivoTrue();
}
