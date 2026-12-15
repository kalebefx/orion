package com.kalebe.orion.dto;

import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Corpo do POST e do PUT de /habitos (docs/api.md).
 * Aqui fica só a validação de formato (responde 400). Nome duplicado (RN13)
 * e atributo de outro usuário (RN01) consultam o banco e ficam no service.
 * Não tem o campo "ativo": todo hábito nasce ativo (RN14), e o estado
 * só muda pelo PATCH /habitos/{id}/ativo.
 */
public record HabitoRequest(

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
