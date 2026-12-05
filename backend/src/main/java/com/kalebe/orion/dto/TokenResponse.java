package com.kalebe.orion.dto;

import java.time.Instant;

import com.kalebe.orion.service.TokenService.TokenGerado;

/**
 * Resposta do login (docs/api.md): o token e quando ele vence (RN06, 24 horas).
 * O front guarda o token e manda em toda requisição: "Authorization: Bearer <token>".
 */
public record TokenResponse(String token, Instant expiraEm) {

    public static TokenResponse de(TokenGerado gerado) {
        return new TokenResponse(gerado.token(), gerado.expiraEm());
    }
}
