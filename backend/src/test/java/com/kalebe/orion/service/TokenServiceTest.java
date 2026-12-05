package com.kalebe.orion.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.test.util.ReflectionTestUtils;

import com.kalebe.orion.config.JwtConfig;
import com.kalebe.orion.domain.Usuario;
import com.kalebe.orion.service.TokenService.TokenGerado;

/**
 * Gera um token de verdade e confere com o decoder de verdade (a mesma chave).
 */
class TokenServiceTest {

    private static final String SEGREDO = "chave-de-teste-do-orion-com-mais-de-32-caracteres";

    private final JwtConfig config = new JwtConfig(SEGREDO);
    private final JwtDecoder decoder = ReflectionTestUtils.invokeMethod(config, "jwtDecoder");

    private Usuario usuarioComId(long id) {
        Usuario usuario = new Usuario("Kalebe", "kalebe@orion.dev", "hash");
        ReflectionTestUtils.setField(usuario, "id", id);
        return usuario;
    }

    private TokenService serviceNoMomento(Instant agora) {
        return new TokenService(ReflectionTestUtils.invokeMethod(config, "jwtEncoder"),
                Duration.ofHours(24), Clock.fixed(agora, ZoneOffset.UTC));
    }

    @Test
    void deveGerarTokenComOIdDoUsuarioEValidadeDe24Horas_RN06() {
        Instant agora = Instant.now();
        TokenGerado gerado = serviceNoMomento(agora).gerar(usuarioComId(7));

        Jwt jwt = decoder.decode(gerado.token());

        assertThat(jwt.getSubject()).isEqualTo("7");
        assertThat(jwt.getClaimAsString("email")).isEqualTo("kalebe@orion.dev");
        assertThat(jwt.getClaimAsString("iss")).isEqualTo("orion");
        assertThat(gerado.expiraEm()).isEqualTo(agora.plus(Duration.ofHours(24)));
    }

    @Test
    void deveRecusarTokenVencido_RN07() {
        Instant ontem = Instant.now().minus(Duration.ofHours(25));
        String token = serviceNoMomento(ontem).gerar(usuarioComId(7)).token();

        assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void deveRecusarTokenAssinadoComOutraChave() {
        JwtConfig outraChave = new JwtConfig("outra-chave-qualquer-com-mais-de-32-caracteres!!");
        String token = new TokenService(ReflectionTestUtils.invokeMethod(outraChave, "jwtEncoder"),
                Duration.ofHours(24)).gerar(usuarioComId(7)).token();

        assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void deveRecusarChaveCurta() {
        assertThatThrownBy(() -> new JwtConfig("curta")).isInstanceOf(IllegalStateException.class);
    }
}
