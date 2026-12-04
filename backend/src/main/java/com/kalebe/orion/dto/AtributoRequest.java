package com.kalebe.orion.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Corpo do POST e do PUT de /atributos (docs/api.md).
 * Aqui fica só a validação de formato (responde 400). Regras que consultam
 * o banco, como nome duplicado (RN03), ficam no service (respondem 409).
 */
public record AtributoRequest(

        /** RN02 e RN09: obrigatório, sem ser só espaços, até 40 caracteres. */
        @NotBlank(message = "O nome é obrigatório.")
        @Size(max = 40, message = "O nome deve ter no máximo 40 caracteres.")
        String nome,

        /** RN10: opcional. Se vier, precisa estar no formato #RRGGBB. */
        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "A cor deve estar no formato #RRGGBB.")
        String cor,

        /** RN11: opcional, de 0 a 168 horas, em passos de 30 minutos (ver o método abaixo). */
        @DecimalMin(value = "0", message = "A meta deve ser de no mínimo 0 horas.")
        @DecimalMax(value = "168", message = "A meta deve ser de no máximo 168 horas.")
        BigDecimal metaHorasSemanais) {

    private static final BigDecimal MEIA_HORA = new BigDecimal("0.5");

    /**
     * RN11: a meta anda de 30 em 30 minutos (7, 7.5, 8...). Não existe anotação pronta
     * para isso, então o @AssertTrue valida este método como se fosse um campo:
     * se devolver false, a requisição responde 400.
     */
    @AssertTrue(message = "A meta deve ser em passos de 30 minutos (ex.: 7 ou 7.5).")
    public boolean isMetaEmPassosDeMeiaHora() {
        return metaHorasSemanais == null
                || metaHorasSemanais.remainder(MEIA_HORA).signum() == 0;
    }
}
