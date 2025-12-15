package com.biblioteca.app.repositorio;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.biblioteca.app.modelo.Libro;
import com.biblioteca.app.modelo.Prestamo;
import com.biblioteca.app.modelo.Usuario;

public interface PrestamoRepositorio extends JpaRepository<Prestamo, Long> {
    Optional<Prestamo> findByUsuarioAndLibroAndEstado(Usuario usuario, Libro libro, String estado);
    List<Prestamo> findByUsuarioOrderByFechaPrestamoDesc(Usuario usuario);
    long countByEstado(String estado);
    long countByEstadoAndFechaPrestamoGreaterThanEqual(String estado, LocalDate fecha);
    long countByFechaPrestamoGreaterThanEqual(LocalDate fecha);
    long countByEstadoAndFechaDevolucionEsperadaBefore(String estado, LocalDate fecha);
    java.util.List<Prestamo> findByEstadoAndFechaDevolucionEsperadaBefore(String estado, LocalDate fecha);
    List<Prestamo> findTop8ByOrderByFechaPrestamoDesc();
    long countByLibro(Libro libro);
}
