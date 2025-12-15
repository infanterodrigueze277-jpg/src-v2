package com.biblioteca.app.controlador;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final com.biblioteca.app.repositorio.LibroRepositorio libroRepositorio;

    public HomeController(com.biblioteca.app.repositorio.LibroRepositorio libroRepositorio) {
        this.libroRepositorio = libroRepositorio;
    }

    @GetMapping("/")
    public String inicio(org.springframework.ui.Model model,
            @AuthenticationPrincipal User user,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String search) {
        java.util.List<com.biblioteca.app.modelo.Libro> libros;

        if (search != null && !search.trim().isEmpty()) {
            String q = search.trim();
            java.util.LinkedHashMap<Long, com.biblioteca.app.modelo.Libro> map = new java.util.LinkedHashMap<>();
            // Buscar por título, autor y categoría
            for (var l : libroRepositorio.findByTituloContainingIgnoreCase(q)) map.put(l.getId(), l);
            for (var l : libroRepositorio.findByAutor_NombreContainingIgnoreCase(q)) map.put(l.getId(), l);
            for (var l : libroRepositorio.findByCategoria_NombreContainingIgnoreCase(q)) map.put(l.getId(), l);
            libros = new java.util.ArrayList<>(map.values());
        } else {
            libros = libroRepositorio.findAll();
        }

        model.addAttribute("libros", libros);
        model.addAttribute("user", user);
        model.addAttribute("search", search);
        return "home";
    }
}
