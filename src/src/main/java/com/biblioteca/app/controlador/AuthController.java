package com.biblioteca.app.controlador;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.biblioteca.app.modelo.Usuario;
import com.biblioteca.app.servicio.UsuarioServicio;
import com.biblioteca.app.servicio.PasswordResetService;

@Controller
public class AuthController {

    private final UsuarioServicio usuarioServicio;
    private final PasswordResetService passwordResetService;

    public AuthController(UsuarioServicio usuarioServicio, PasswordResetService passwordResetService) {
        this.usuarioServicio = usuarioServicio;
        this.passwordResetService = passwordResetService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/registrar")
    public String registrarForm(Model m) {
        m.addAttribute("usuario", new Usuario());
        return "registrar";
    }

    @PostMapping("/registrar")
    public String registrar(@ModelAttribute Usuario usuario, Model model) {
        try {
            usuarioServicio.registrarUsuario(usuario, "ROLE_USUARIO");
            return "redirect:/login?registro=exito";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "registrar";
        }
    }

    // ========== Password Reset Endpoints ==========

    @GetMapping("/forgot-password")
    public String forgotPasswordForm() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam String email, Model model) {
        try {
            passwordResetService.crearTokenRecuperacion(email);
            model.addAttribute("email", email);
            model.addAttribute("mensaje", "Se ha enviado un código de 6 dígitos a tu correo electrónico");
            model.addAttribute("tipo", "success");
            model.addAttribute("mostrarFormularioCodigo", true);
        } catch (Exception e) {
            // Por seguridad, no revelar si el email existe o no
            model.addAttribute("email", email);
            model.addAttribute("mensaje", "Si el email existe, recibirás un código de recuperación");
            model.addAttribute("tipo", "info");
            model.addAttribute("mostrarFormularioCodigo", true);
        }
        return "forgot-password";
    }

    @GetMapping("/verify-code")
    public String verifyCodeForm(@RequestParam String email, Model model) {
        model.addAttribute("email", email);
        return "verify-code";
    }

    @PostMapping("/verify-code")
    public String processVerifyCode(@RequestParam String email,
            @RequestParam String codigo,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            Model model) {
        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "Las contraseñas no coinciden");
            model.addAttribute("email", email);
            return "verify-code";
        }

        if (password.length() < 6) {
            model.addAttribute("error", "La contraseña debe tener al menos 6 caracteres");
            model.addAttribute("email", email);
            return "verify-code";
        }

        try {
            passwordResetService.resetearContrasena(email, codigo, password);
            return "redirect:/login?reset=success";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("email", email);
            return "verify-code";
        }
    }
}
