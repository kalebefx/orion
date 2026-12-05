package com.kalebe.orion.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

/**
 * Validações de formato do cadastro (as que respondem 400): RN04 e RN05.
 */
class CadastroRequestTest {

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

    private boolean valido(String nome, String email, String senha) {
        return validador.validate(new CadastroRequest(nome, email, senha)).isEmpty();
    }

    @Test
    void deveAceitarCadastroValido() {
        assertThat(valido("Kalebe", "kalebe@orion.dev", "senha1234")).isTrue();
    }

    @Test
    void deveRecusarNomeForaDe2a80Caracteres_RN04() {
        assertThat(valido("K", "kalebe@orion.dev", "senha1234")).isFalse();
        assertThat(valido("a".repeat(81), "kalebe@orion.dev", "senha1234")).isFalse();
        assertThat(valido("   ", "kalebe@orion.dev", "senha1234")).isFalse();
    }

    @Test
    void deveRecusarEmailInvalido_RN04() {
        assertThat(valido("Kalebe", "kalebe", "senha1234")).isFalse();
        assertThat(valido("Kalebe", "", "senha1234")).isFalse();
    }

    @Test
    void deveRecusarSenhaCurta_RN05() {
        assertThat(valido("Kalebe", "kalebe@orion.dev", "abc123")).isFalse();
    }

    @Test
    void deveRecusarSenhaSemLetraOuSemNumero_RN05() {
        assertThat(valido("Kalebe", "kalebe@orion.dev", "somenteletras")).isFalse();
        assertThat(valido("Kalebe", "kalebe@orion.dev", "12345678")).isFalse();
    }
}
