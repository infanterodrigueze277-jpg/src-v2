package com.biblioteca.app.controlador;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.biblioteca.app.modelo.Categoria;
import com.biblioteca.app.repositorio.CategoriaRepositorio;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/categorias")
public class CategoriaController {

    private final CategoriaRepositorio categoriaRepo;

    public CategoriaController(CategoriaRepositorio categoriaRepo) {
        this.categoriaRepo = categoriaRepo;
    }

    @GetMapping("/lista")
    public String lista(Model model) {
        model.addAttribute("categorias", categoriaRepo.findAll());
        return "admin/categoria-lista";
    }

    @GetMapping("/nuevo")
    public String nuevoForm(Model model) {
        model.addAttribute("categoria", new Categoria());
        return "admin/categoria-form";
    }

    @GetMapping("/editar/{id}")
    public String editarForm(@PathVariable @NonNull Long id, Model model) {
        Categoria categoria = categoriaRepo.findById(id).orElseThrow();
        model.addAttribute("categoria", categoria);
        return "admin/categoria-form";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute Categoria categoria, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "admin/categoria-form";
        }
        categoriaRepo.save(categoria);
        return "redirect:/admin/categorias/lista";
    }

    @GetMapping("/desactivar/{id}")
    public String desactivar(@PathVariable @NonNull Long id) {
        Categoria categoria = categoriaRepo.findById(id).orElseThrow();
        categoria.setActivo(false);
        categoriaRepo.save(categoria);
        return "redirect:/admin/categorias/lista";
    }

    @GetMapping("/activar/{id}")
    public String activar(@PathVariable @NonNull Long id) {
        Categoria categoria = categoriaRepo.findById(id).orElseThrow();
        categoria.setActivo(true);
        categoriaRepo.save(categoria);
        return "redirect:/admin/categorias/lista";
    }
}
