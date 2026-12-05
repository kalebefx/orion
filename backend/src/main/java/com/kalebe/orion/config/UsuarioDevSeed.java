package com.kalebe.orion.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.kalebe.orion.domain.Usuario;
import com.kalebe.orion.repository.UsuarioRepository;

/**
 * TEMPORÁRIO (S05): cria um usuário de desenvolvimento para ser o dono dos dados
 * enquanto não existe login. Sai na S06, quando o usuário passa a vir do token JWT.
 *
 * Só roda no profile "dev" (@Profile), então nunca cria nada em produção.
 */
@Component
@Profile("dev")
public class UsuarioDevSeed implements CommandLineRunner {

    public static final String EMAIL_DEV = "dev@orion.local";

    private static final Logger log = LoggerFactory.getLogger(UsuarioDevSeed.class);

    private final UsuarioRepository usuarioRepository;

    public UsuarioDevSeed(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public void run(String... args) {
        // A API sobe várias vezes: só cria se ainda não existir (o e-mail é único).
        if (usuarioRepository.findByEmailIgnoreCase(EMAIL_DEV).isPresent()) {
            return;
        }
        // Senha fictícia: ninguém faz login com este usuário.
        usuarioRepository.save(new Usuario("Dev", EMAIL_DEV, "sem-login"));
        log.info("Usuário de desenvolvimento criado: {}", EMAIL_DEV);
    }
}
