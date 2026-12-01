package com.kalebe.orion.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kalebe.orion.domain.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    /** E-mail é único ignorando maiúsculas e minúsculas (índice uk_usuario_email). */
    Optional<Usuario> findByEmailIgnoreCase(String email);
}
