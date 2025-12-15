package com.biblioteca.app.controlador;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import com.biblioteca.app.modelo.Editorial;
import com.biblioteca.app.repositorio.EditorialRepositorio;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/editoriales")
public class EditorialController {

    private final EditorialRepositorio editorialRepo;

    public EditorialController(EditorialRepositorio editorialRepo) {
        this.editorialRepo = editorialRepo;
    }

    @GetMapping("/lista")
    public String lista(Model model) {
        model.addAttribute("editoriales", editorialRepo.findAll());
        return "admin/editorial-lista";
    }

    @GetMapping("/nuevo")
    public String nuevoForm(Model model) {
        model.addAttribute("editorial", new Editorial());
        return "admin/editorial-form";
    }

    @GetMapping("/editar/{id}")
    public String editarForm(@PathVariable Long id, Model model) {
        Editorial editorial = editorialRepo.findById(id).orElseThrow();
        model.addAttribute("editorial", editorial);
        return "admin/editorial-form";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute Editorial editorial, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "admin/editorial-form";
        }
        editorialRepo.save(editorial);
        return "redirect:/admin/editoriales/lista";
    }

    @GetMapping("/desactivar/{id}")
    public String desactivar(@PathVariable Long id) {
        Editorial editorial = editorialRepo.findById(id).orElseThrow();
        editorial.setActivo(false);
        editorialRepo.save(editorial);
        return "redirect:/admin/editoriales/lista";
    }

    @GetMapping("/activar/{id}")
    public String activar(@PathVariable Long id) {
        Editorial editorial = editorialRepo.findById(id).orElseThrow();
        editorial.setActivo(true);
        editorialRepo.save(editorial);
        return "redirect:/admin/editoriales/lista";
    }
}
