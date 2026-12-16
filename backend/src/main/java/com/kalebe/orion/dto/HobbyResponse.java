package com.kalebe.orion.dto;

import java.util.Comparator;
import java.util.List;

import com.kalebe.orion.domain.Hobby;

/**
 * O que a API devolve de um hobby (docs/api.md). Mesmo formato do hábito, sem
 * hobbyOrigem. Não expõe o usuário dono (RN01).
 */
public record HobbyResponse(
        Long id,
        String nome,
        boolean ativo,

        /** RN13: zero ou vários atributos. Sem atributos, vem [] e nunca null. */
        List<AtributoResponse> atributos) {

    /**
     * Converte a entidade no formato da API.
     * Precisa rodar dentro de uma transação: os atributos são carregados sob demanda (LAZY)
     * e o open-in-view está desligado.
     */
    public static HobbyResponse de(Hobby hobby) {
        List<AtributoResponse> atributos = hobby.getAtributos().stream()
                .map(AtributoResponse::de)
                .sorted(Comparator.comparing(AtributoResponse::id))
                .toList();

        return new HobbyResponse(
                hobby.getId(),
                hobby.getNome(),
                hobby.isAtivo(),
                atributos);
    }
}
