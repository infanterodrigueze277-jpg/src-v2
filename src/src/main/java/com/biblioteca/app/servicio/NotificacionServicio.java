package com.biblioteca.app.servicio;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.biblioteca.app.modelo.Notificacion;
import com.biblioteca.app.modelo.Prestamo;
import com.biblioteca.app.repositorio.NotificacionRepositorio;

@Service
public class NotificacionServicio {

    private final NotificacionRepositorio repo;

    public NotificacionServicio(NotificacionRepositorio repo) {
        this.repo = repo;
    }

    @Transactional
    public Notificacion crear(String titulo, String mensaje, String tipo, String url) {
        Notificacion n = new Notificacion();
        n.setTitulo(titulo);
        n.setMensaje(mensaje);
        n.setTipo(tipo == null ? "INFO" : tipo);
        n.setUrl(url);
        return repo.save(n);
    }

    @Transactional
    public void crearPrestamoNuevo(Prestamo p) {
        String titulo = "Nuevo préstamo";
        String msg = "El usuario '" + p.getUsuario().getUsername() + "' solicitó '" + p.getLibro().getTitulo() + "'.";
        crear(titulo, msg, "INFO", "/admin/prestamos");
    }

    @Transactional
    public void crearPrestamoDevuelto(Prestamo p) {
        String titulo = "Devolución completada";
        String msg = "El libro '" + p.getLibro().getTitulo() + "' fue devuelto por '" + p.getUsuario().getUsername() + "'.";
        crear(titulo, msg, "SUCCESS", "/admin/prestamos");
    }

    @Transactional
    public void crearPrestamoVencido(Prestamo p) {
        String titulo = "Préstamo vencido";
        String msg = "El préstamo del libro '" + p.getLibro().getTitulo() + "' del usuario '" + p.getUsuario().getUsername() + "' está VENCIDO.";
        crear(titulo, msg, "WARNING", "/admin/prestamos");
    }

    public long contarNoLeidas() {
        return repo.countByLeidaFalse();
    }

    public List<Notificacion> top10() {
        return repo.findTop10ByOrderByCreadaEnDesc();
    }

    public List<Notificacion> noLeidas() {
        return repo.findByLeidaFalseOrderByCreadaEnDesc();
    }

    public List<Notificacion> todas() {
        return repo.findAll(Sort.by(Sort.Direction.DESC, "creadaEn"));
    }

    public List<Notificacion> listar(String estado, String tipo) {
        boolean hasEstado = estado != null && !estado.isBlank();
        boolean hasTipo = tipo != null && !tipo.isBlank() && !"ALL".equalsIgnoreCase(tipo);
        if (!hasEstado && !hasTipo) return todas();
        if (hasEstado && !hasTipo) {
            if ("leidas".equalsIgnoreCase(estado)) return repo.findByLeidaOrderByCreadaEnDesc(true);
            if ("noleidas".equalsIgnoreCase(estado)) return repo.findByLeidaOrderByCreadaEnDesc(false);
            return todas();
        }
        if (!hasEstado) {
            if (hasTipo) return repo.findByTipoOrderByCreadaEnDesc(tipo.toUpperCase());
            return todas();
        }
        boolean leida = "leidas".equalsIgnoreCase(estado);
        if (hasTipo) return repo.findByLeidaAndTipoOrderByCreadaEnDesc(leida, tipo.toUpperCase());
        return repo.findByLeidaOrderByCreadaEnDesc(leida);
    }

    @Transactional
    public void marcarLeida(Long id) {
        repo.findById(id).ifPresent(n -> { n.setLeida(true); repo.save(n); });
    }

    @Transactional
    public void marcarTodasLeidas() {
        List<Notificacion> pendientes = noLeidas();
        if (!pendientes.isEmpty()) {
            for (Notificacion n : pendientes) n.setLeida(true);
            repo.saveAll(pendientes);
        }
    }

    @Transactional
    public void eliminar(Long id) {
        repo.deleteById(id);
    }

    @Transactional
    public void eliminarLeidas() {
        List<Notificacion> leidas = repo.findByLeidaOrderByCreadaEnDesc(true);
        if (!leidas.isEmpty()) repo.deleteAll(leidas);
    }

    @Transactional
    public void eliminarTodas() {
        repo.deleteAll();
    }
}
