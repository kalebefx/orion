package com.kalebe.orion.dto;

import java.math.BigDecimal;

import com.kalebe.orion.domain.Atributo;

/**
 * GET /atributos/{id}: o atributo e quantos hábitos, hobbies e blocos estão ligados a ele.
 * O front usa as contagens na confirmação antes de excluir (RN12).
 *
 * Até as tabelas de ligação existirem (hábitos na S06, hobbies na S07, blocos na S08),
 * as contagens são 0.
 */
public record AtributoDetalheResponse(
        Long id,
        String nome,
        String cor,
        BigDecimal metaHorasSemanais,
        long habitosVinculados,
        long hobbiesVinculados,
        long blocosVinculados) {

    public static AtributoDetalheResponse de(Atributo atributo) {
        return new AtributoDetalheResponse(
                atributo.getId(),
                atributo.getNome(),
                atributo.getCor(),
                atributo.getMetaHorasSemanais(),
                0, 0, 0);
    }
}
