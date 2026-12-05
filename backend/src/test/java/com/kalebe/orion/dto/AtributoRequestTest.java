package com.kalebe.orion.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

/**
 * Testes das validações de formato do AtributoRequest (as que respondem 400).
 * Usa o mesmo validador que o Spring roda quando o controller tem @Valid.
 */
class AtributoRequestTest {

    private static ValidatorFactory fabrica;
    private static Validator validador;

    @BeforeAll
    static void criarValidador() {
        fabrica = Validation.buildDefaultValidatorFactory();
        validador = fabrica.getValidator();
    }

    @AfterAll
    static void fecharValidador() {
        fabrica.close();
    }

    private boolean valido(AtributoRequest request) {
        return validador.validate(request).isEmpty();
    }

    @Test
    void deveAceitarAtributoComTodosOsCampos() {
        assertThat(valido(new AtributoRequest("Saúde", "#2A9468", new BigDecimal("7.5")))).isTrue();
    }

    // ---------- RN02 e RN09: nome ----------

    @Test
    void deveRecusarNomeVazioOuSoComEspacos_RN02() {
        assertThat(valido(new AtributoRequest(null, null, null))).isFalse();
        assertThat(valido(new AtributoRequest("", null, null))).isFalse();
        assertThat(valido(new AtributoRequest("   ", null, null))).isFalse();
    }

    @Test
    void deveRecusarNomeComMaisDe40Caracteres_RN09() {
        assertThat(valido(new AtributoRequest("a".repeat(40), null, null))).isTrue();
        assertThat(valido(new AtributoRequest("a".repeat(41), null, null))).isFalse();
    }

    // ---------- RN10: cor ----------

    @Test
    void deveAceitarCorAusente_RN10() {
        assertThat(valido(new AtributoRequest("Saúde", null, null))).isTrue();
    }

    @Test
    void deveRecusarCorForaDoFormatoRRGGBB_RN10() {
        assertThat(valido(new AtributoRequest("Saúde", "2A9468", null))).isFalse();
        assertThat(valido(new AtributoRequest("Saúde", "#2A94", null))).isFalse();
        assertThat(valido(new AtributoRequest("Saúde", "#GGGGGG", null))).isFalse();
        assertThat(valido(new AtributoRequest("Saúde", "verde", null))).isFalse();
    }

    // ---------- RN11: meta ----------

    @Test
    void deveAceitarMetaVaziaOuDe0a168_RN11() {
        assertThat(valido(new AtributoRequest("Saúde", null, null))).isTrue();
        assertThat(valido(new AtributoRequest("Saúde", null, new BigDecimal("0")))).isTrue();
        assertThat(valido(new AtributoRequest("Saúde", null, new BigDecimal("168")))).isTrue();
    }

    @Test
    void deveRecusarMetaForaDe0a168_RN11() {
        assertThat(valido(new AtributoRequest("Saúde", null, new BigDecimal("-0.5")))).isFalse();
        assertThat(valido(new AtributoRequest("Saúde", null, new BigDecimal("168.5")))).isFalse();
    }

    @Test
    void deveRecusarMetaForaDosPassosDe30Minutos_RN11() {
        assertThat(valido(new AtributoRequest("Saúde", null, new BigDecimal("7.5")))).isTrue();
        assertThat(valido(new AtributoRequest("Saúde", null, new BigDecimal("7.25")))).isFalse();
        assertThat(valido(new AtributoRequest("Saúde", null, new BigDecimal("7.1")))).isFalse();
    }
}
