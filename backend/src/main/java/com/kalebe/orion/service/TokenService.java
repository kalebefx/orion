package com.kalebe.orion.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.kalebe.orion.domain.Usuario;

/**
 * Gera o token JWT do login (RN06: vale 24 horas).
 *
 * O token tem três partes separadas por ponto: cabeçalho.dados.assinatura.
 * Os "dados" (claims) dizem quem é o usuário e até quando o token vale.
 * A assinatura garante que ninguém alterou os dados sem a chave secreta.
 */
@Service
public class TokenService {

    /** Quem emitiu o token. Aparece na claim "iss". */
    static final String EMISSOR = "orion";

    private final JwtEncoder jwtEncoder;
    private final Duration validade;
    private final Clock relogio;

    /** @Autowired: com dois construtores, diz ao Spring qual usar. */
    @Autowired
    public TokenService(JwtEncoder jwtEncoder, @Value("${orion.jwt.validade:24h}") Duration validade) {
        this(jwtEncoder, validade, Clock.systemUTC());
    }

    /** Construtor dos testes, que controlam o relógio. */
    TokenService(JwtEncoder jwtEncoder, Duration validade, Clock relogio) {
        this.jwtEncoder = jwtEncoder;
        this.validade = validade;
        this.relogio = relogio;
    }

    public TokenGerado gerar(Usuario usuario) {
        Instant agora = relogio.instant();
        Instant expiraEm = agora.plus(validade);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(EMISSOR)
                .subject(usuario.getId().toString()) // "sub": o id do usuário, usado para saber de quem são os dados
                .issuedAt(agora)
                .expiresAt(expiraEm)
                .claim("email", usuario.getEmail())
                .build();

        JwsHeader cabecalho = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(cabecalho, claims)).getTokenValue();
        return new TokenGerado(token, expiraEm);
    }

    public record TokenGerado(String token, Instant expiraEm) {
    }
}
