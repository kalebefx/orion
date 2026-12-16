package com.kalebe.orion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Corpo do POST /hobbies/{id}/habitos (docs/api.md, RF51, RN17).
 * Só o nome: os atributos vêm copiados do hobby, e o hábito pode ser editado depois.
 */
public record HabitoDoHobbyRequest(

        /** RN13: obrigatório, sem ser só espaços, até 60 caracteres. */
        @NotBlank(message = "O nome é obrigatório.")
        @Size(max = 60, message = "O nome deve ter no máximo 60 caracteres.")
        String nome) {
}
