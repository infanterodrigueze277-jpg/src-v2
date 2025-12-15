package com.biblioteca.app.controlador;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.biblioteca.app.servicio.NotificacionServicio;

@Controller
@RequestMapping("/admin/notificaciones")
public class AdminNotificacionController {

    private final NotificacionServicio notificacionServicio;

    public AdminNotificacionController(NotificacionServicio notificacionServicio) {
        this.notificacionServicio = notificacionServicio;
    }

    @GetMapping
    public String lista(@RequestParam(required=false) String estado,
                        @RequestParam(required=false) String tipo,
                        Model model) {
        model.addAttribute("notificaciones", notificacionServicio.listar(estado, tipo));
        model.addAttribute("noLeidas", notificacionServicio.noLeidas());
        model.addAttribute("totalNoLeidas", notificacionServicio.contarNoLeidas());
        model.addAttribute("estado", estado == null ? "" : estado);
        model.addAttribute("tipo", tipo == null ? "ALL" : tipo);
        return "admin/notificaciones";
    }

    @PostMapping("/marcar-todas")
    public String marcarTodas(RedirectAttributes flash) {
        notificacionServicio.marcarTodasLeidas();
        flash.addFlashAttribute("mensaje", "Todas las notificaciones fueron marcadas como leídas.");
        flash.addFlashAttribute("tipo", "success");
        return "redirect:/admin/notificaciones";
    }

    @PostMapping("/marcar/{id}")
    public String marcar(@PathVariable Long id, RedirectAttributes flash) {
        notificacionServicio.marcarLeida(id);
        flash.addFlashAttribute("mensaje", "Notificación marcada como leída.");
        flash.addFlashAttribute("tipo", "success");
        return "redirect:/admin/notificaciones";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        notificacionServicio.eliminar(id);
        flash.addFlashAttribute("mensaje", "Notificación eliminada.");
        flash.addFlashAttribute("tipo", "warning");
        return "redirect:/admin/notificaciones";
    }

    @PostMapping("/eliminar-leidas")
    public String eliminarLeidas(RedirectAttributes flash) {
        notificacionServicio.eliminarLeidas();
        flash.addFlashAttribute("mensaje", "Notificaciones leídas eliminadas.");
        flash.addFlashAttribute("tipo", "warning");
        return "redirect:/admin/notificaciones";
    }

    @PostMapping("/eliminar-todas")
    public String eliminarTodas(RedirectAttributes flash) {
        notificacionServicio.eliminarTodas();
        flash.addFlashAttribute("mensaje", "Todas las notificaciones fueron eliminadas.");
        flash.addFlashAttribute("tipo", "danger");
        return "redirect:/admin/notificaciones";
    }
}
