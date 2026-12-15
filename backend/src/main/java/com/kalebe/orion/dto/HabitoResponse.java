package com.kalebe.orion.dto;

import java.util.Comparator;
import java.util.List;

import com.kalebe.orion.domain.Habito;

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
     * Precisa rodar dentro de uma transação: os atributos são carregados sob demanda (LAZY)
     * e o open-in-view está desligado.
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
                null); // TODO S07: preencher com o hobby de origem quando a entidade Hobby existir
    }
}
