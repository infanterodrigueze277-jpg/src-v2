package com.biblioteca.app.servicio;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.biblioteca.app.modelo.PasswordResetToken;
import com.biblioteca.app.modelo.Usuario;
import com.biblioteca.app.repositorio.PasswordResetTokenRepositorio;
import com.biblioteca.app.repositorio.UsuarioRepositorio;

@Service
public class PasswordResetService {

    private final PasswordResetTokenRepositorio tokenRepo;
    private final UsuarioRepositorio usuarioRepo;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    // Tiempo de expiración: 15 minutos (más corto para códigos)
    private static final int EXPIRATION_MINUTES = 15;

    public PasswordResetService(PasswordResetTokenRepositorio tokenRepo,
            UsuarioRepositorio usuarioRepo,
            PasswordEncoder passwordEncoder,
            EmailService emailService) {
        this.tokenRepo = tokenRepo;
        this.usuarioRepo = usuarioRepo;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    /**
     * Crea un token de recuperación con código de 6 dígitos para el usuario
     */
    @Transactional
    public String crearTokenRecuperacion(String email) {
        // Buscar usuario por email
        Usuario usuario = usuarioRepo.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Email no encontrado"));

        // Eliminar tokens anteriores del usuario
        tokenRepo.deleteByUsuario(usuario);

        // Generar nuevo token y código de 6 dígitos
        String token = UUID.randomUUID().toString();
        String codigo = generarCodigoAleatorio();
        LocalDateTime expiracion = LocalDateTime.now().plusMinutes(EXPIRATION_MINUTES);

        PasswordResetToken resetToken = new PasswordResetToken(token, codigo, usuario, expiracion);
        tokenRepo.save(resetToken);

        // Enviar código por email
        emailService.enviarCodigoRecuperacion(email, codigo, usuario.getUsername());

        return codigo;
    }

    /**
     * Genera un código aleatorio de 6 dígitos
     */
    private String generarCodigoAleatorio() {
        int codigo = 100000 + (int) (Math.random() * 900000);
        return String.valueOf(codigo);
    }

    /**
     * Valida un código de recuperación por email y código
     */
    public PasswordResetToken validarCodigo(String email, String codigo) {
        Usuario usuario = usuarioRepo.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Email no encontrado"));

        // Buscar token activo para este usuario
        PasswordResetToken resetToken = tokenRepo.findByToken(usuario.getUsername())
                .orElse(null);

        // Buscar por usuario (necesitamos agregar este método al repositorio)
        if (resetToken == null) {
            throw new IllegalArgumentException("No hay solicitud de recuperación activa");
        }

        if (resetToken.isUsado()) {
            throw new IllegalArgumentException("Este código ya fue utilizado");
        }

        if (resetToken.isExpirado()) {
            throw new IllegalArgumentException("Este código ha expirado");
        }

        if (!resetToken.getCodigo().equals(codigo)) {
            throw new IllegalArgumentException("Código incorrecto");
        }

        return resetToken;
    }

    /**
     * Resetea la contraseña del usuario usando email y código
     */
    @Transactional
    public void resetearContrasena(String email, String codigo, String nuevaContrasena) {
        PasswordResetToken resetToken = validarCodigo(email, codigo);

        Usuario usuario = resetToken.getUsuario();
        usuario.setPassword(passwordEncoder.encode(nuevaContrasena));
        usuarioRepo.save(usuario);

        // Marcar token como usado
        resetToken.setUsado(true);
        tokenRepo.save(resetToken);

        System.out.println("Contraseña reseteada exitosamente para: " + usuario.getUsername());
    }
}
