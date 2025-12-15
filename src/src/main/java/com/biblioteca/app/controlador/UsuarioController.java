package com.biblioteca.app.controlador;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.biblioteca.app.repositorio.LibroRepositorio;

@Controller
@RequestMapping("/usuario")
public class UsuarioController {
    private final LibroRepositorio libroRepo;

    public UsuarioController(LibroRepositorio libroRepo) {
        this.libroRepo = libroRepo;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("libros", libroRepo.findAll());
        return "usuario/dashboard";
    }
}
