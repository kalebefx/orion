package com.kalebe.orion.config;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import com.kalebe.orion.domain.Usuario;
import com.kalebe.orion.exception.NaoAutenticadoException;
import com.kalebe.orion.repository.UsuarioRepository;

/**
 * Diz aos controllers quem é o usuário da requisição (RN01, RNF03).
 *
 * Quando o token passa pelo SecurityConfig, o Spring guarda os dados dele no
 * SecurityContext. Aqui lemos o "sub" do token (o id do usuário, gravado no login)
 * e buscamos o usuário no banco. Os controllers não mudaram: só esta classe sabe de onde vem o usuário.
 */
@Component
public class UsuarioLogado {

    private final UsuarioRepository usuarioRepository;

    public UsuarioLogado(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Usuario atual() {
        Authentication autenticacao = SecurityContextHolder.getContext().getAuthentication();
        if (!(autenticacao instanceof JwtAuthenticationToken token)) {
            throw new NaoAutenticadoException();
        }
        Long id = Long.valueOf(token.getToken().getSubject());
        // Token válido de uma conta que não existe mais: trata como não logado.
        return usuarioRepository.findById(id).orElseThrow(NaoAutenticadoException::new);
    }
}
