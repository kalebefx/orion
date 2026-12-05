package com.kalebe.orion.service;

import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kalebe.orion.domain.Caderno;
import com.kalebe.orion.domain.Divisoria;
import com.kalebe.orion.domain.Usuario;
import com.kalebe.orion.exception.CredenciaisInvalidasException;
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

    /**
     * Hash de uma senha qualquer, usado quando o e-mail não existe (ver login()).
     * Assim o login demora o mesmo tempo com e-mail certo ou errado, e ninguém
     * descobre quais e-mails têm conta medindo o tempo da resposta.
     */
    private final String hashFicticio;

    public AuthService(UsuarioRepository usuarioRepository, CadernoRepository cadernoRepository,
            DivisoriaRepository divisoriaRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.cadernoRepository = cadernoRepository;
        this.divisoriaRepository = divisoriaRepository;
        this.passwordEncoder = passwordEncoder;
        this.hashFicticio = passwordEncoder.encode("senha-ficticia-1");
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

    /**
     * RF02, RN06: confere e-mail e senha. Se qualquer um estiver errado, a resposta é
     * a mesma ("E-mail ou senha inválidos."), para não revelar se o e-mail tem conta.
     */
    @Transactional(readOnly = true)
    public Usuario autenticar(String email, String senha) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(normalizarEmail(email)).orElse(null);

        // O BCrypt roda mesmo sem usuário (com o hash fictício), para o tempo de resposta ser igual.
        String hash = usuario != null ? usuario.getSenhaHash() : hashFicticio;
        boolean senhaConfere = passwordEncoder.matches(senha, hash);

        if (usuario == null || !senhaConfere) {
            throw new CredenciaisInvalidasException();
        }
        return usuario;
    }

    /** O e-mail é guardado sem espaços e em minúsculas, para "Ana@x.com" e "ana@x.com" serem o mesmo. */
    static String normalizarEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
