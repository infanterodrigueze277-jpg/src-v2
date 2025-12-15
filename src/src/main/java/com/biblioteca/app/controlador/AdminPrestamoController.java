package com.biblioteca.app.controlador;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.biblioteca.app.servicio.PrestamoServicio;

@Controller
@RequestMapping("/admin/prestamos")
public class AdminPrestamoController {

    private final PrestamoServicio prestamoServicio;

    public AdminPrestamoController(PrestamoServicio prestamoServicio) {
        this.prestamoServicio = prestamoServicio;
    }

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("prestamos", prestamoServicio.listarTodos());
        return "admin/prestamo-lista";
    }

    @PostMapping("/devolver/{id}")
    public String devolver(@PathVariable Long id, RedirectAttributes flash) {
        prestamoServicio.registrarDevolucion(id);
        flash.addFlashAttribute("mensaje", "Libro devuelto exitosamente.");
        flash.addFlashAttribute("tipo", "success");
        return "redirect:/admin/prestamos";
    }
}
