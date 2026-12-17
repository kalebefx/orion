package com.kalebe.orion.service;

import java.time.ZoneId;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.kalebe.orion.domain.Aparencia;
import com.kalebe.orion.domain.DiaSemana;
import com.kalebe.orion.domain.Usuario;
import com.kalebe.orion.exception.DadosInvalidosException;
import com.kalebe.orion.exception.RegraNegocioException;
import com.kalebe.orion.repository.UsuarioRepository;

import org.springframework.transaction.annotation.Transactional;
@Service
public class PerfilService {
    private final UsuarioRepository usuarioRepository;

    public PerfilService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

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
        return usuarioRepository.save(usuario);

    }

}
