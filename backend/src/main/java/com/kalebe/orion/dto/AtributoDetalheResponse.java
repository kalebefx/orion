package com.kalebe.orion.dto;

import java.math.BigDecimal;

import com.kalebe.orion.domain.Atributo;

/**
 * GET /atributos/{id}: o atributo e quantos hábitos, hobbies e blocos estão ligados a ele.
 * O front usa as contagens na confirmação antes de excluir (RN12).
 *
 * Hábitos e hobbies já são contados. Os blocos ficam em 0 até a S08.
 */
public record AtributoDetalheResponse(
        Long id,
        String nome,
        String cor,
        BigDecimal metaHorasSemanais,
        long habitosVinculados,
        long hobbiesVinculados,
        long blocosVinculados) {

    public static AtributoDetalheResponse de(Atributo atributo, long habitosVinculados, long hobbiesVinculados) {
        return new AtributoDetalheResponse(
                atributo.getId(),
                atributo.getNome(),
                atributo.getCor(),
                atributo.getMetaHorasSemanais(),
                habitosVinculados,
                hobbiesVinculados,
                0); // TODO S08: contar os blocos
    }
}
