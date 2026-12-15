package com.kalebe.orion.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Corpo do PATCH /habitos/{id}/ativo e, a partir da S07, do PATCH /hobbies/{id}/ativo
 * (docs/api.md, RF25, RF26, RF31, RF32).
 */
public record AtivoRequest(

        /**
         * Boolean (objeto) e não boolean: se o campo não vier, fica null e o @NotNull responde 400.
         * Com boolean primitivo, um corpo vazio viraria false e desativaria o hábito sem querer.
         */
        @NotNull(message = "O campo ativo é obrigatório.")
        Boolean ativo) {
}
