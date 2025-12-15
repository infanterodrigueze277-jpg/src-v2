package com.biblioteca.app.repositorio;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.biblioteca.app.modelo.Autor;

public interface AutorRepositorio extends JpaRepository<Autor, Long> {
    List<Autor> findByActivoTrue();
}
