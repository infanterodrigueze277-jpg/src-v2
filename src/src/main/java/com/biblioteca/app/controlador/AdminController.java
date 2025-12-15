package com.biblioteca.app.controlador;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.biblioteca.app.repositorio.LibroRepositorio;
import com.biblioteca.app.repositorio.UsuarioRepositorio;
import com.biblioteca.app.servicio.PrestamoServicio;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final LibroRepositorio libroRepo;
    private final UsuarioRepositorio usuarioRepo;
    private final PrestamoServicio prestamoServicio;

    public AdminController(LibroRepositorio l, UsuarioRepositorio u, PrestamoServicio p) {
        this.libroRepo = l; this.usuarioRepo = u; this.prestamoServicio = p;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model m) {
        m.addAttribute("totalLibros", libroRepo.count());
        m.addAttribute("totalUsuarios", usuarioRepo.count());
        m.addAttribute("librosDisponibles", libroRepo.countByDisponiblesGreaterThan(0));
        m.addAttribute("librosAgotados", libroRepo.countByDisponiblesEquals(0));
        m.addAttribute("prestamosActivos", prestamoServicio.contarActivos());
        m.addAttribute("prestamosVencidos", prestamoServicio.contarVencidos());
        m.addAttribute("prestamosHoy", prestamoServicio.contarNuevosHoy());
        m.addAttribute("ultimosPrestamos", prestamoServicio.ultimosPrestamos());
        return "admin/dashboard";
    }
}
