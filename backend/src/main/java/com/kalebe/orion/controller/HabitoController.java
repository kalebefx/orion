package com.kalebe.orion.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.kalebe.orion.config.UsuarioLogado;
import com.kalebe.orion.domain.Habito;
import com.kalebe.orion.dto.AtivoRequest;
import com.kalebe.orion.dto.HabitoRequest;
import com.kalebe.orion.dto.HabitoResponse;
import com.kalebe.orion.service.HabitoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Rotas de /habitos (docs/api.md, RF21–RF26).
 * Só cuida de HTTP: recebe o DTO validado, chama o service e devolve o DTO de saída.
 */
@RestController
@RequestMapping("/habitos")
@Tag(name = "Hábitos")
public class HabitoController {

    private final HabitoService habitoService;
    private final UsuarioLogado usuarioLogado;

    public HabitoController(HabitoService habitoService, UsuarioLogado usuarioLogado) {
        this.habitoService = habitoService;
        this.usuarioLogado = usuarioLogado;
    }

    @GetMapping
    @Operation(summary = "Lista os hábitos do usuário, com filtro opcional por ativo (RF21)")
    public List<HabitoResponse> listar(@RequestParam(required = false) Boolean ativo) {
        return habitoService.listarHabitos(usuarioLogado.atual(), ativo).stream()
                .map(HabitoResponse::de)
                .toList();
    }

    @PostMapping
    @Operation(summary = "Cria um hábito (RF22)")
    public ResponseEntity<HabitoResponse> criar(@Valid @RequestBody HabitoRequest request) {
        Habito habito = habitoService.adicionarHabito(
                usuarioLogado.atual(), request.nome(), request.atributoIds());

        // 201 Created + header Location com o endereço do recurso novo (/habitos/{id}).
        URI local = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(habito.getId())
                .toUri();
        return ResponseEntity.created(local).body(HabitoResponse.de(habito));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Edita o nome e os atributos do hábito (RF23)")
    public HabitoResponse editar(@PathVariable Long id, @Valid @RequestBody HabitoRequest request) {
        Habito habito = habitoService.editarHabito(
                id, usuarioLogado.atual(), request.nome(), request.atributoIds());
        return HabitoResponse.de(habito);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui o hábito (RF24)")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        habitoService.excluirHabito(id, usuarioLogado.atual());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/ativo")
    @Operation(summary = "Ativa ou desativa o hábito (RF25, RF26)")
    public HabitoResponse alterarAtivo(@PathVariable Long id, @Valid @RequestBody AtivoRequest request) {
        Habito habito = habitoService.alterarAtivo(id, usuarioLogado.atual(), request.ativo());
        return HabitoResponse.de(habito);
    }
}
