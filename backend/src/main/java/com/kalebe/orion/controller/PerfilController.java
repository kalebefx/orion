package com.kalebe.orion.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kalebe.orion.config.UsuarioLogado;
import com.kalebe.orion.domain.Usuario;
import com.kalebe.orion.dto.PerfilRequest;
import com.kalebe.orion.dto.PerfilResponse;
import com.kalebe.orion.service.PerfilService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Perfil do usuário logado (docs/api.md, S07). Sem {id} na rota: o perfil é sempre
 * o de quem mandou o token, então não há como pedir o de outra pessoa (RN01).
 */
@RestController
@RequestMapping("/perfil")
@Tag(name = "Perfil")
public class PerfilController {

    private final PerfilService perfilService;
    private final UsuarioLogado usuarioLogado;

    public PerfilController(PerfilService perfilService, UsuarioLogado usuarioLogado) {
        this.perfilService = perfilService;
        this.usuarioLogado = usuarioLogado;
    }

    @GetMapping
    @Operation(summary = "Dados e preferências do usuário logado (RF41)")
    public PerfilResponse buscar() {
        Usuario usuario = perfilService.buscar(usuarioLogado.atual());
        return PerfilResponse.de(usuario);
    }

    @PutMapping
    @Operation(summary = "Atualiza nome, e-mail e preferências; todos os campos são obrigatórios (RF42, RF45–RF49)")
    public PerfilResponse atualizar(@Valid @RequestBody PerfilRequest request) {
        Usuario usuario = perfilService.atualizar(usuarioLogado.atual(),
                request.nome(), request.email(), request.inicioSemana(), request.aparencia(),
                request.fusoHorario(), request.lembretesAtivos());
        return PerfilResponse.de(usuario);
    }
}
