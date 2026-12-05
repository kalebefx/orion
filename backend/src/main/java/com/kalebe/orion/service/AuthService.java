package com.kalebe.orion.service;

import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kalebe.orion.domain.Caderno;
import com.kalebe.orion.domain.Divisoria;
import com.kalebe.orion.domain.Usuario;
import com.kalebe.orion.exception.RegraNegocioException;
import com.kalebe.orion.repository.CadernoRepository;
import com.kalebe.orion.repository.DivisoriaRepository;
import com.kalebe.orion.repository.UsuarioRepository;

/**
 * Cadastro e login (RF01, RF02, RF05; RN04–RN08).
 */
@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final CadernoRepository cadernoRepository;
    private final DivisoriaRepository divisoriaRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UsuarioRepository usuarioRepository, CadernoRepository cadernoRepository,
            DivisoriaRepository divisoriaRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.cadernoRepository = cadernoRepository;
        this.divisoriaRepository = divisoriaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * RN08: cria o usuário, o perfil padrão (os valores padrão da tabela, RN33)
     * e o caderno com a divisória "Geral" (RN29). Tudo numa transação só:
     * se uma parte falhar, nada é salvo.
     */
    @Transactional
    public Usuario cadastrar(String nome, String email, String senha) {
        String emailLimpo = normalizarEmail(email);

        // RN04: o e-mail é único no sistema.
        if (usuarioRepository.findByEmailIgnoreCase(emailLimpo).isPresent()) {
            throw new RegraNegocioException("RN04", "Já existe uma conta com este e-mail.");
        }

        // RN05: guarda só o hash BCrypt, nunca a senha em texto.
        String senhaHash = passwordEncoder.encode(senha);
        // RN02: espaços no começo e no fim do nome são removidos.
        Usuario usuario = usuarioRepository.save(new Usuario(nome.strip(), emailLimpo, senhaHash));

        Caderno caderno = cadernoRepository.save(new Caderno(usuario));
        divisoriaRepository.save(new Divisoria(caderno, Divisoria.NOME_PADRAO, 0));

        return usuario;
    }

    /** O e-mail é guardado sem espaços e em minúsculas, para "Ana@x.com" e "ana@x.com" serem o mesmo. */
    static String normalizarEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
