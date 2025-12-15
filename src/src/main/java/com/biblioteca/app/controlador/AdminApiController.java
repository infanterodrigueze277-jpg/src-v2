package com.biblioteca.app.controlador;

import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.biblioteca.app.repositorio.LibroRepositorio;
import com.biblioteca.app.repositorio.UsuarioRepositorio;
import com.biblioteca.app.servicio.NotificacionServicio;
import com.biblioteca.app.servicio.PrestamoServicio;

@RestController
@RequestMapping("/admin/api")
public class AdminApiController {

    private final LibroRepositorio libroRepo;
    private final UsuarioRepositorio usuarioRepo;
    private final PrestamoServicio prestamoServicio;
    private final NotificacionServicio notificacionServicio;

    public AdminApiController(LibroRepositorio l, UsuarioRepositorio u, PrestamoServicio p, NotificacionServicio n) {
        this.libroRepo = l; this.usuarioRepo = u; this.prestamoServicio = p; this.notificacionServicio = n;
    }

    @GetMapping("/metrics")
    public Map<String,Object> metrics() {
        Map<String,Object> m = new HashMap<>();
        m.put("totalLibros", libroRepo.count());
        m.put("totalUsuarios", usuarioRepo.count());
        m.put("librosDisponibles", libroRepo.countByDisponiblesGreaterThan(0));
        m.put("librosAgotados", libroRepo.countByDisponiblesEquals(0));
        m.put("prestamosActivos", prestamoServicio.contarActivos());
        m.put("prestamosVencidos", prestamoServicio.contarVencidos());
        m.put("prestamosHoy", prestamoServicio.contarNuevosHoy());
        m.put("notifNoLeidas", notificacionServicio.contarNoLeidas());
        return m;
    }
}
