package com.kalebe.orion.config;

import org.springframework.stereotype.Component;

import com.kalebe.orion.domain.Usuario;
import com.kalebe.orion.repository.UsuarioRepository;

/**
 * TEMPORÁRIO (S05): diz aos controllers quem é o usuário da requisição.
 * Enquanto não existe login, é sempre o usuário de desenvolvimento (UsuarioDevSeed).
 *
 * Na S06 o método atual() passa a ler o usuário do token JWT, e os controllers
 * não precisam mudar: é por isso que esta decisão fica isolada numa classe só.
 */
@Component
public class UsuarioLogado {

    private final UsuarioRepository usuarioRepository;

    public UsuarioLogado(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Usuario atual() {
        return usuarioRepository.findByEmailIgnoreCase(UsuarioDevSeed.EMAIL_DEV)
                .orElseThrow(() -> new IllegalStateException(
                        "Usuário de desenvolvimento não encontrado. Suba a API com o profile dev."));
    }
}
