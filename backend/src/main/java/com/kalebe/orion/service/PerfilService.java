package com.kalebe.orion.service;

import java.time.ZoneId;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kalebe.orion.domain.Aparencia;
import com.kalebe.orion.domain.DiaSemana;
import com.kalebe.orion.domain.Usuario;
import com.kalebe.orion.exception.DadosInvalidosException;
import com.kalebe.orion.exception.RegraNegocioException;
import com.kalebe.orion.repository.UsuarioRepository;

/**
 * Perfil e preferências do usuário logado (RF41, RF42, RF45–RF49; RN33, RN34).
 * As preferências ficam na própria tabela usuario (relação 1 para 1). O back só as guarda:
 * quem aplica o início da semana, a aparência e o fuso é o front (RN35, RN36).
 */
@Service
public class PerfilService {
    private final UsuarioRepository usuarioRepository;

    public PerfilService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    /** RF41: o perfil é o próprio usuário do token, que o UsuarioLogado já buscou no banco. */
    public Usuario buscar(Usuario usuario) {
        return usuario;
    }

    @Transactional
    public Usuario atualizar(Usuario usuario, String nome, String email, DiaSemana inicioSemana, Aparencia aparencia,
            String fusoHorario, boolean lembretesAtivos) {
        String nomeLimpo = nome.strip();
        String emailLimpo = AuthService.normalizarEmail(email);

        // RN34: o e-mail pode ser trocado, desde que continue único. Manter o próprio pode.
        Optional<Usuario> dono = usuarioRepository.findByEmailIgnoreCase(emailLimpo);
        if (dono.isPresent() && !dono.get().getId().equals(usuario.getId())) {
            throw new RegraNegocioException("RN34", "Já existe uma conta com este e-mail.");
        }

        // Fuso IANA válido (docs/api.md, decidido em 17/12).
        if (!ZoneId.getAvailableZoneIds().contains(fusoHorario)) {
            throw new DadosInvalidosException("Fuso horário inválido: " + fusoHorario + ".");
        }

        usuario.atualizarPerfil(nomeLimpo, emailLimpo, inicioSemana, aparencia, fusoHorario, lembretesAtivos);
        // save(): o usuário veio do UsuarioLogado, fora desta transação, então o Hibernate
        // não o acompanha (dirty checking). O save() junta as mudanças de volta (merge).
        return usuarioRepository.save(usuario);
    }
}
