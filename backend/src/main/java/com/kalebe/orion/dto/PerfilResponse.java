package com.kalebe.orion.dto;

import com.kalebe.orion.domain.Aparencia;
import com.kalebe.orion.domain.DiaSemana;
import com.kalebe.orion.domain.Usuario;

/**
 * Resposta do GET e do PUT /perfil (RF41, docs/api.md). Nunca expõe o hash da senha (RN05).
 */
public record PerfilResponse(
        Long id,
        String nome,
        String email,
        DiaSemana inicioSemana,
        Aparencia aparencia,
        String fusoHorario,
        boolean lembretesAtivos) {

    /** Converte a entidade no formato da API. */
    public static PerfilResponse de(Usuario usuario) {
        return new PerfilResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getInicioSemana(),
                usuario.getAparencia(),
                usuario.getFusoHorario(),
                usuario.isLembretesAtivos());
    }
}
