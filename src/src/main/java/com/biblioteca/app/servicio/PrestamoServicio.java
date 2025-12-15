package com.biblioteca.app.servicio;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.biblioteca.app.modelo.Libro;
import com.biblioteca.app.modelo.Prestamo;
import com.biblioteca.app.modelo.Usuario;
import com.biblioteca.app.repositorio.LibroRepositorio;
import com.biblioteca.app.repositorio.PrestamoRepositorio;
import com.biblioteca.app.repositorio.UsuarioRepositorio;

@Service
public class PrestamoServicio {

    private final PrestamoRepositorio prestamoRepo;
    private final LibroRepositorio libroRepo;
    private final UsuarioRepositorio usuarioRepo;
    private final NotificacionServicio notificacionServicio;

    public PrestamoServicio(PrestamoRepositorio p, LibroRepositorio l, UsuarioRepositorio u, NotificacionServicio n) {
        this.prestamoRepo = p;
        this.libroRepo = l;
        this.usuarioRepo = u;
        this.notificacionServicio = n;
    }

    @Transactional
    public void registrarPrestamo(Long libroId, String username) {
        Libro libro = libroRepo.findById(libroId)
                .orElseThrow(() -> new IllegalArgumentException("Libro no encontrado"));

        Usuario usuario = usuarioRepo.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        if (libro.getDisponibles() <= 0) {
            throw new IllegalStateException("No hay copias disponibles de este libro");
        }

        // Verificar si el usuario ya tiene este libro prestado y no devuelto
        boolean yaPrestado = prestamoRepo.findByUsuarioAndLibroAndEstado(usuario, libro, "ACTIVO").isPresent();
        if (yaPrestado) {
            throw new IllegalStateException("Ya tienes este libro en préstamo");
        }

        libro.setDisponibles(libro.getDisponibles() - 1);
        libroRepo.save(libro);

        Prestamo prestamo = new Prestamo();
        prestamo.setLibro(libro);
        prestamo.setUsuario(usuario);
        prestamo.setFechaPrestamo(LocalDate.now());
        prestamo.setFechaDevolucionEsperada(LocalDate.now().plusDays(15)); // 15 días de préstamo
        prestamo.setEstado("ACTIVO");

        prestamoRepo.save(prestamo);
        // Notificar al admin
        notificacionServicio.crearPrestamoNuevo(prestamo);
    }

    @Transactional
    public void registrarPrestamo(Long libroId,
                                  String username,
                                  String solicitanteNombre,
                                  String solicitanteDocumento,
                                  String solicitanteTelefono,
                                  LocalDate fechaPedido,
                                  LocalDate fechaDevolucionEsperada) {
        Libro libro = libroRepo.findById(libroId)
                .orElseThrow(() -> new IllegalArgumentException("Libro no encontrado"));

        Usuario usuario = usuarioRepo.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        if (libro.getDisponibles() <= 0) {
            throw new IllegalStateException("No hay copias disponibles de este libro");
        }

        boolean yaPrestado = prestamoRepo.findByUsuarioAndLibroAndEstado(usuario, libro, "ACTIVO").isPresent();
        if (yaPrestado) {
            throw new IllegalStateException("Ya tienes este libro en préstamo");
        }

        libro.setDisponibles(libro.getDisponibles() - 1);
        libroRepo.save(libro);

        Prestamo prestamo = new Prestamo();
        prestamo.setLibro(libro);
        prestamo.setUsuario(usuario);
        prestamo.setFechaPrestamo(fechaPedido != null ? fechaPedido : LocalDate.now());
        prestamo.setFechaDevolucionEsperada(fechaDevolucionEsperada != null ? fechaDevolucionEsperada : LocalDate.now().plusDays(15));
        prestamo.setEstado("ACTIVO");
        prestamo.setSolicitanteNombre(solicitanteNombre);
        prestamo.setSolicitanteDocumento(solicitanteDocumento);
        prestamo.setSolicitanteTelefono(solicitanteTelefono);

        prestamoRepo.save(prestamo);
        notificacionServicio.crearPrestamoNuevo(prestamo);
    }

    @Transactional
    public void registrarDevolucion(Long prestamoId) {
        Prestamo prestamo = prestamoRepo.findById(prestamoId)
                .orElseThrow(() -> new IllegalArgumentException("Préstamo no encontrado"));

        if (!"ACTIVO".equals(prestamo.getEstado())) {
            throw new IllegalStateException("El préstamo no está activo");
        }

        Libro libro = prestamo.getLibro();
        libro.setDisponibles(libro.getDisponibles() + 1);
        libroRepo.save(libro);

        prestamo.setFechaDevolucionReal(LocalDate.now());
        prestamo.setEstado("DEVUELTO");
        prestamoRepo.save(prestamo);
        // Notificar al admin
        notificacionServicio.crearPrestamoDevuelto(prestamo);
    }

    public List<Prestamo> listarPorUsuario(String username) {
        Usuario usuario = usuarioRepo.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        return prestamoRepo.findByUsuarioOrderByFechaPrestamoDesc(usuario);
    }

    public List<Prestamo> listarTodos() {
        actualizarVencidosSiAplica();
        return prestamoRepo.findAll();
    }

    // --- Helpers para panel de administración ---
    @Transactional
    public void actualizarVencidosSiAplica() {
        java.util.List<Prestamo> vencidos = prestamoRepo
                .findByEstadoAndFechaDevolucionEsperadaBefore("ACTIVO", LocalDate.now());
        if (!vencidos.isEmpty()) {
            for (Prestamo p : vencidos) {
                p.setEstado("VENCIDO");
                // Notificar por cada préstamo vencido
                notificacionServicio.crearPrestamoVencido(p);
            }
            prestamoRepo.saveAll(vencidos);
        }
    }

    public long contarActivos() {
        actualizarVencidosSiAplica();
        return prestamoRepo.countByEstado("ACTIVO");
    }

    public long contarVencidos() {
        actualizarVencidosSiAplica();
        return prestamoRepo.countByEstado("VENCIDO");
    }

    public long contarNuevosHoy() {
        return prestamoRepo.countByFechaPrestamoGreaterThanEqual(LocalDate.now());
    }

    public java.util.List<Prestamo> ultimosPrestamos() {
        return prestamoRepo.findTop8ByOrderByFechaPrestamoDesc();
    }
}
