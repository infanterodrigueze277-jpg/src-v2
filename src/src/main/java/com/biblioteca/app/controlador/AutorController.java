package com.biblioteca.app.controlador;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import com.biblioteca.app.modelo.Autor;
import com.biblioteca.app.repositorio.AutorRepositorio;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/autores")
public class AutorController {

    private final AutorRepositorio autorRepo;

    public AutorController(AutorRepositorio autorRepo) {
        this.autorRepo = autorRepo;
    }

    @GetMapping("/lista")
    public String lista(Model model) {
        model.addAttribute("autores", autorRepo.findAll());
        return "admin/autor-lista";
    }

    @GetMapping("/nuevo")
    public String nuevoForm(Model model) {
        model.addAttribute("autor", new Autor());
        return "admin/autor-form";
    }

    @GetMapping("/editar/{id}")
    public String editarForm(@PathVariable Long id, Model model) {
        Autor autor = autorRepo.findById(id).orElseThrow();
        model.addAttribute("autor", autor);
        return "admin/autor-form";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute Autor autor, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "admin/autor-form";
        }
        autorRepo.save(autor);
        return "redirect:/admin/autores/lista";
    }

    @GetMapping("/desactivar/{id}")
    public String desactivar(@PathVariable Long id) {
        Autor autor = autorRepo.findById(id).orElseThrow();
        autor.setActivo(false);
        autorRepo.save(autor);
        return "redirect:/admin/autores/lista";
    }

    @GetMapping("/activar/{id}")
    public String activar(@PathVariable Long id) {
        Autor autor = autorRepo.findById(id).orElseThrow();
        autor.setActivo(true);
        autorRepo.save(autor);
        return "redirect:/admin/autores/lista";
    }
}
