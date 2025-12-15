package com.biblioteca.app.controlador;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.biblioteca.app.repositorio.LibroRepositorio;
import com.biblioteca.app.servicio.PrestamoServicio;

@Controller
@RequestMapping("/prestamos")
public class PrestamoController {

    private final PrestamoServicio prestamoServicio;
    private final LibroRepositorio libroRepo;

    public PrestamoController(PrestamoServicio prestamoServicio, LibroRepositorio libroRepo) {
        this.prestamoServicio = prestamoServicio;
        this.libroRepo = libroRepo;
    }

    @PostMapping("/prestar/{libroId}")
    public String prestar(@PathVariable Long libroId,
            @AuthenticationPrincipal User user,
            RedirectAttributes redirectAttributes) {
        try {
            prestamoServicio.registrarPrestamo(libroId, user.getUsername());
            redirectAttributes.addFlashAttribute("mensaje", "Préstamo realizado con éxito");
            redirectAttributes.addFlashAttribute("tipo", "success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipo", "danger");
        }
        return "redirect:/";
    }

    @PostMapping("/devolver/{prestamoId}")
    public String devolver(@PathVariable Long prestamoId,
            RedirectAttributes redirectAttributes) {
        try {
            prestamoServicio.registrarDevolucion(prestamoId);
            redirectAttributes.addFlashAttribute("mensaje", "Libro devuelto con éxito");
            redirectAttributes.addFlashAttribute("tipo", "success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipo", "danger");
        }
        return "redirect:/prestamos/mis-prestamos";
    }

    @GetMapping("/mis-prestamos")
    public String misPrestamos(Model model, Authentication auth) {
        model.addAttribute("prestamos", prestamoServicio.listarPorUsuario(auth.getName()));
        return "usuario/mis-prestamos";
    }

    // --- Flujo de confirmación (mini-compromiso) ---
    @GetMapping("/confirmar/{libroId}")
    public String confirmarForm(@PathVariable Long libroId,
            @AuthenticationPrincipal User user,
            Model model) {
        var libro = libroRepo.findById(libroId).orElseThrow(() -> new IllegalArgumentException("Libro no encontrado"));
        model.addAttribute("libro", libro);
        model.addAttribute("hoy", LocalDate.now());
        model.addAttribute("fechaDev", LocalDate.now().plusDays(15));
        model.addAttribute("usuarioActual", user.getUsername());
        return "prestamo-confirmar";
    }

    @PostMapping("/confirmar/{libroId}")
    public String confirmar(@PathVariable Long libroId,
            @AuthenticationPrincipal User user,
            @RequestParam String solicitanteNombre,
            @RequestParam String solicitanteDocumento,
            @RequestParam String solicitanteTelefono,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaPedido,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDevolucionEsperada,
            RedirectAttributes redirectAttributes) {
        try {
            if (fechaDevolucionEsperada == null || fechaPedido == null
                    || fechaDevolucionEsperada.isBefore(fechaPedido)) {
                throw new IllegalArgumentException(
                        "La fecha de devolución debe ser posterior o igual a la fecha del pedido");
            }
            prestamoServicio.registrarPrestamo(libroId, user.getUsername(),
                    solicitanteNombre, solicitanteDocumento, solicitanteTelefono,
                    fechaPedido, fechaDevolucionEsperada);
            redirectAttributes.addFlashAttribute("mensaje", "Préstamo confirmado con éxito");
            redirectAttributes.addFlashAttribute("tipo", "success");
            return "redirect:/prestamos/mis-prestamos";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipo", "danger");
            return "redirect:/prestamos/confirmar/" + libroId;
        }
    }

}
