package com.kalebe.orion.dto;

import java.math.BigDecimal;

import com.kalebe.orion.domain.Atributo;

/**
 * O que a API devolve de um atributo. Não expõe o usuário dono (RN01).
 */
public record AtributoResponse(
        Long id,
        String nome,
        String cor,
        BigDecimal metaHorasSemanais) {

    /** Converte a entidade no formato da API. */
    public static AtributoResponse de(Atributo atributo) {
        return new AtributoResponse(
                atributo.getId(),
                atributo.getNome(),
                atributo.getCor(),
                atributo.getMetaHorasSemanais());
    }
}
