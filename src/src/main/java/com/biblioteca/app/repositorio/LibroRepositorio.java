package com.biblioteca.app.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.biblioteca.app.modelo.Libro;

public interface LibroRepositorio extends JpaRepository<Libro, Long> {
    List<Libro> findByTituloContainingIgnoreCase(String titulo);

    List<Libro> findByAutor_NombreContainingIgnoreCase(String autorNombre);

    List<Libro> findByCategoria_NombreContainingIgnoreCase(String categoriaNombre);

    long countByDisponiblesGreaterThan(int disponibles);

    long countByDisponiblesEquals(int disponibles);

    Optional<Libro> findByIsbn(String isbn);

    @Query("SELECT DISTINCT l FROM Libro l " +
            "LEFT JOIN l.autor a " +
            "LEFT JOIN l.categoria c " +
            "LEFT JOIN l.editorial e " +
            "WHERE l.activo = true " +
            "AND (:titulo IS NULL OR :titulo = '' OR LOWER(l.titulo) LIKE LOWER(CONCAT('%', :titulo, '%'))) " +
            "AND (:autor IS NULL OR :autor = '' OR LOWER(a.nombre) LIKE LOWER(CONCAT('%', :autor, '%'))) " +
            "AND (:categoria IS NULL OR :categoria = '' OR LOWER(c.nombre) LIKE LOWER(CONCAT('%', :categoria, '%'))) " +
            "AND (:editorial IS NULL OR :editorial = '' OR LOWER(e.nombre) LIKE LOWER(CONCAT('%', :editorial, '%')))")
    List<Libro> buscarMulticriterio(
            @Param("titulo") String titulo,
            @Param("autor") String autor,
            @Param("categoria") String categoria,
            @Param("editorial") String editorial);

    // Métodos para soft delete
    List<Libro> findByActivoTrue();

    List<Libro> findByActivoTrueOrderByTituloAsc();
}
