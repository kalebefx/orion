package com.kalebe.orion.dto;

import com.kalebe.orion.domain.Aparencia;
import com.kalebe.orion.domain.DiaSemana;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Corpo do PUT /perfil (RF42, RF45–RF49). O PUT é completo: todos os campos são obrigatórios
 * (decisão de 17/12, docs/api.md). Aqui fica só o formato (400). O e-mail repetido (RN34, 409)
 * e o fuso inexistente (400) dependem de consulta e ficam no service.
 */
public record PerfilRequest(

        /** RN04: a mesma regra do cadastro, de 2 a 80 caracteres. */
        @NotBlank(message = "O nome é obrigatório.")
        @Size(min = 2, max = 80, message = "O nome deve ter de 2 a 80 caracteres.")
        String nome,

        /** RN04 e RN34: e-mail válido. A unicidade é conferida no service. */
        @NotBlank(message = "O e-mail é obrigatório.")
        @Email(message = "O e-mail é inválido.")
        @Size(max = 255, message = "O e-mail deve ter no máximo 255 caracteres.")
        String email,

        /** RF45: SEGUNDA a DOMINGO. Valor fora do enum já vira 400 na leitura do JSON. */
        @NotNull(message = "O início da semana é obrigatório.")
        DiaSemana inicioSemana,

        /** RF46: CLARO ou ESCURO. */
        @NotNull(message = "A aparência é obrigatória.")
        Aparencia aparencia,

        /** RF47: fuso IANA, como America/Sao_Paulo. Se o fuso existe é conferido no service. */
        @NotBlank(message = "O fuso horário é obrigatório.")
        @Size(max = 50, message = "O fuso horário deve ter no máximo 50 caracteres.")
        String fusoHorario,

        /**
         * RF48 (só a preferência). Boolean (objeto) e não boolean: se o campo não vier, fica null
         * e o @NotNull responde 400. Com o primitivo, a ausência viraria false sem avisar.
         */
        @NotNull(message = "O campo lembretesAtivos é obrigatório.")
        Boolean lembretesAtivos) {
}
