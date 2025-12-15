package com.biblioteca.app.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.biblioteca.app.modelo.Notificacion;

public interface NotificacionRepositorio extends JpaRepository<Notificacion, Long> {
    long countByLeidaFalse();
    List<Notificacion> findTop10ByOrderByCreadaEnDesc();
    List<Notificacion> findByLeidaFalseOrderByCreadaEnDesc();
    List<Notificacion> findByLeidaOrderByCreadaEnDesc(boolean leida);
    List<Notificacion> findByTipoOrderByCreadaEnDesc(String tipo);
    List<Notificacion> findByLeidaAndTipoOrderByCreadaEnDesc(boolean leida, String tipo);
}
