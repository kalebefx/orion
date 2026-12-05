package com.kalebe.orion.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Corpo do POST /auth/login (RF02).
 * Aqui não se valida o formato da senha: quem decide se ela está certa é o BCrypt.
 */
public record LoginRequest(

        @NotBlank(message = "O e-mail é obrigatório.")
        String email,

        @NotBlank(message = "A senha é obrigatória.")
        String senha) {
}
