package com.biblioteca.app.controlador;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.biblioteca.app.modelo.Libro;
import com.biblioteca.app.repositorio.AutorRepositorio;
import com.biblioteca.app.repositorio.CategoriaRepositorio;
import com.biblioteca.app.repositorio.EditorialRepositorio;
import com.biblioteca.app.repositorio.LibroRepositorio;

@Controller
public class LibroController {

    private final LibroRepositorio libroRepo;
    private final AutorRepositorio autorRepo;
    private final CategoriaRepositorio categoriaRepo;
    private final EditorialRepositorio editorialRepo;

    public LibroController(LibroRepositorio libroRepo, AutorRepositorio autorRepo,
            CategoriaRepositorio categoriaRepo, EditorialRepositorio editorialRepo) {
        this.libroRepo = libroRepo;
        this.autorRepo = autorRepo;
        this.categoriaRepo = categoriaRepo;
        this.editorialRepo = editorialRepo;
    }

    @GetMapping("/libro/{id}")
    public String detalle(@PathVariable Long id, Model m,
            @org.springframework.security.core.annotation.AuthenticationPrincipal org.springframework.security.core.userdetails.User user) {
        Libro libro = libroRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("ID inválido: " + id));
        m.addAttribute("libro", libro);
        m.addAttribute("user", user);
        return "libro-detalle";
    }

    @GetMapping("/buscar")
    public String buscar(
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) String autor,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String editorial,
            Model model) {

        List<Libro> resultados = libroRepo.buscarMulticriterio(titulo, autor, categoria, editorial);

        // Cargar listas para los dropdowns (solo activos)
        model.addAttribute("autores", autorRepo.findByActivoTrue());
        model.addAttribute("categorias", categoriaRepo.findByActivoTrue());
        model.addAttribute("editoriales", editorialRepo.findByActivoTrue());

        model.addAttribute("libros", resultados);
        model.addAttribute("titulo", titulo != null ? titulo : "");
        model.addAttribute("autor", autor != null ? autor : "");
        model.addAttribute("categoria", categoria != null ? categoria : "");
        model.addAttribute("editorial", editorial != null ? editorial : "");

        return "libro-buscar";
    }
}
