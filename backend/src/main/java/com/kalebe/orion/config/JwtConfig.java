package com.kalebe.orion.config;

import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

/**
 * Chave e ferramentas do JWT.
 * - JwtEncoder: monta e assina o token no login.
 * - JwtDecoder: confere a assinatura e a validade do token em toda requisição.
 *
 * Os dois usam a MESMA chave secreta (HS256), que vem só da variável de ambiente JWT_SECRET.
 * Quem tem a chave consegue fabricar tokens: ela nunca vai para o Git.
 */
@Configuration
public class JwtConfig {

    /** HS256 exige uma chave de pelo menos 256 bits (32 bytes). */
    private static final int TAMANHO_MINIMO_DA_CHAVE = 32;

    private final SecretKey chave;

    public JwtConfig(@Value("${orion.jwt.segredo}") String segredo) {
        byte[] bytes = segredo.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < TAMANHO_MINIMO_DA_CHAVE) {
            throw new IllegalStateException(
                    "JWT_SECRET precisa ter pelo menos 32 caracteres. Defina no backend/.env.");
        }
        this.chave = new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder() {
        return new NimbusJwtEncoder(new ImmutableSecret<>(chave));
    }

    @Bean
    JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withSecretKey(chave).macAlgorithm(MacAlgorithm.HS256).build();
    }
}
