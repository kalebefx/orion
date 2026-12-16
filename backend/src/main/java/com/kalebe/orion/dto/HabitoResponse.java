package com.kalebe.orion.dto;

import java.util.Comparator;
import java.util.List;

import com.kalebe.orion.domain.Habito;
import com.kalebe.orion.domain.Hobby;

/**
 * O que a API devolve de um hábito (docs/api.md). Não expõe o usuário dono (RN01).
 * Os atributos vêm completos, para o front mostrar nome e cor sem outra chamada.
 */
public record HabitoResponse(
        Long id,
        String nome,
        boolean ativo,

        /** RN13: zero ou vários atributos. Sem atributos, vem [] e nunca null. */
        List<AtributoResponse> atributos,

        /** RN17: hobby que originou o hábito, ou null. */
        HobbyOrigemResponse hobbyOrigem) {

    /**
     * Converte a entidade no formato da API.
     * Os atributos e o hobby de origem são LAZY e o open-in-view está desligado: o hábito
     * precisa vir do repository com o @EntityGraph, que já traz os dois.
     */
    public static HabitoResponse de(Habito habito) {
        List<AtributoResponse> atributos = habito.getAtributos().stream()
                .map(AtributoResponse::de)
                .sorted(Comparator.comparing(AtributoResponse::id))
                .toList();

        return new HabitoResponse(
                habito.getId(),
                habito.getNome(),
                habito.isAtivo(),
                atributos,
                hobbyOrigem(habito.getHobbyOrigem()));
    }

    /** RN17: { id, nome } do hobby de origem, ou null se o hábito não veio de um hobby. */
    private static HobbyOrigemResponse hobbyOrigem(Hobby hobby) {
        return hobby == null ? null : new HobbyOrigemResponse(hobby.getId(), hobby.getNome());
    }
}
