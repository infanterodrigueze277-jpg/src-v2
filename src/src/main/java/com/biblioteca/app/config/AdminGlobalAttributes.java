package com.biblioteca.app.config;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.biblioteca.app.servicio.NotificacionServicio;
import com.biblioteca.app.servicio.PrestamoServicio;

@ControllerAdvice
public class AdminGlobalAttributes {

    private final NotificacionServicio notificacionServicio;
    private final PrestamoServicio prestamoServicio;

    public AdminGlobalAttributes(NotificacionServicio n, PrestamoServicio p) {
        this.notificacionServicio = n;
        this.prestamoServicio = p;
    }

    @ModelAttribute("notifNoLeidas")
    public Long notifNoLeidas() {
        try { return notificacionServicio.contarNoLeidas(); } catch (Exception e) { return 0L; }
    }

    @ModelAttribute("prestamosHoy")
    public Long prestamosHoy() {
        try { return prestamoServicio.contarNuevosHoy(); } catch (Exception e) { return 0L; }
    }

    @ModelAttribute("notifTop10")
    public java.util.List<com.biblioteca.app.modelo.Notificacion> notifTop10() {
        try { return notificacionServicio.top10(); } catch (Exception e) { return java.util.Collections.emptyList(); }
    }
}
