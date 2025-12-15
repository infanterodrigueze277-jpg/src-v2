package com.biblioteca.app.repositorio;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.biblioteca.app.modelo.PasswordResetToken;
import com.biblioteca.app.modelo.Usuario;

public interface PasswordResetTokenRepositorio extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByToken(String token);

    void deleteByUsuario(Usuario usuario);
}
