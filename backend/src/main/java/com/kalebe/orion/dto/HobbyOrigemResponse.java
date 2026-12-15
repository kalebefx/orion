package com.kalebe.orion.dto;

/**
 * Resumo do hobby que originou um hábito: { id, nome } (docs/api.md, RN17).
 * Só o necessário para o front mostrar "veio do hobby X", sem trazer o hobby inteiro.
 */
public record HobbyOrigemResponse(
        Long id,
        String nome) {
}
