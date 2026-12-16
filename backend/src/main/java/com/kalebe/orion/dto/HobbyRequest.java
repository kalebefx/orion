package com.kalebe.orion.dto;

import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record HobbyRequest(

        /** RN13: obrigatório, sem ser só espaços, até 60 caracteres. */
        @NotBlank(message = "O nome é obrigatório.")
        @Size(max = 60, message = "O nome deve ter no máximo 60 caracteres.")
        String nome,

        /**
         * RN13: zero ou vários atributos. O campo é obrigatório, mas pode vir vazio ([]).
         * Set porque o mesmo atributo repetido não faz sentido.
         */
        @NotNull(message = "A lista de atributos é obrigatória (pode ser vazia).")
        Set<Long> atributoIds) {
}
