package com.kalebe.orion.dto;

import com.kalebe.orion.domain.Usuario;

/**
 * O que a API devolve de um usuário. Nunca inclui a senha nem o hash (RN05).
 */
public record UsuarioResponse(Long id, String nome, String email) {

    public static UsuarioResponse de(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getNome(), usuario.getEmail());
    }
}
