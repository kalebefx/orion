package com.kalebe.orion.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Corpo do POST /auth/cadastro (RF01). Só a validação de formato (400).
 * O e-mail repetido consulta o banco, então fica no service (409).
 */
public record CadastroRequest(

        /** RN04: obrigatório, de 2 a 80 caracteres. */
        @NotBlank(message = "O nome é obrigatório.")
        @Size(min = 2, max = 80, message = "O nome deve ter de 2 a 80 caracteres.")
        String nome,

        /** RN04: e-mail válido. */
        @NotBlank(message = "O e-mail é obrigatório.")
        @Email(message = "O e-mail é inválido.")
        @Size(max = 255, message = "O e-mail deve ter no máximo 255 caracteres.")
        String email,

        /**
         * RN05: no mínimo 8 caracteres, com pelo menos uma letra e um número.
         * Máximo de 72 porque o BCrypt só considera os primeiros 72 bytes.
         */
        @NotBlank(message = "A senha é obrigatória.")
        @Size(min = 8, max = 72, message = "A senha deve ter de 8 a 72 caracteres.")
        @Pattern(regexp = "^(?=.*\\p{L})(?=.*\\d).+$",
                message = "A senha deve ter pelo menos uma letra e um número.")
        String senha) {
}
