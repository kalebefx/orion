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
import com.kalebe.orion.domain.Hobby;
import com.kalebe.orion.dto.AtivoRequest;
import com.kalebe.orion.dto.HabitoDoHobbyRequest;
import com.kalebe.orion.dto.HabitoResponse;
import com.kalebe.orion.dto.HobbyRequest;
import com.kalebe.orion.dto.HobbyResponse;
import com.kalebe.orion.service.HabitoService;
import com.kalebe.orion.service.HobbyService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Rotas de /hobbies (docs/api.md, RF27–RF32, RF51).
 * Mesmo contrato de /habitos, mais o POST /hobbies/{id}/habitos (RN17).
 */
@RestController
@RequestMapping("/hobbies")
@Tag(name = "Hobbies")
public class HobbyController {

    private final HobbyService hobbyService;
    private final HabitoService habitoService;
    private final UsuarioLogado usuarioLogado;

    public HobbyController(HobbyService hobbyService, HabitoService habitoService, UsuarioLogado usuarioLogado) {
        this.hobbyService = hobbyService;
        this.habitoService = habitoService;
        this.usuarioLogado = usuarioLogado;
    }

    @GetMapping
    @Operation(summary = "Lista os hobbies do usuário, com filtro opcional por ativo (RF27)")
    public List<HobbyResponse> listar(@RequestParam(required = false) Boolean ativo) {
        return hobbyService.listarHobbies(usuarioLogado.atual(), ativo).stream()
                .map(HobbyResponse::de)
                .toList();
    }

    @PostMapping
    @Operation(summary = "Cria um hobby (RF28)")
    public ResponseEntity<HobbyResponse> criar(@Valid @RequestBody HobbyRequest request) {
        Hobby hobby = hobbyService.adicionarHobby(
                usuarioLogado.atual(), request.nome(), request.atributoIds());

        // 201 Created + header Location com o endereço do recurso novo (/hobbies/{id}).
        URI local = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(hobby.getId())
                .toUri();
        return ResponseEntity.created(local).body(HobbyResponse.de(hobby));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Edita o nome e os atributos do hobby (RF29)")
    public HobbyResponse editar(@PathVariable Long id, @Valid @RequestBody HobbyRequest request) {
        Hobby hobby = hobbyService.editarHobby(
                id, usuarioLogado.atual(), request.nome(), request.atributoIds());
        return HobbyResponse.de(hobby);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui o hobby. Os hábitos criados a partir dele continuam (RF30, RN17)")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        hobbyService.excluirHobby(id, usuarioLogado.atual());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/ativo")
    @Operation(summary = "Ativa ou desativa o hobby (RF31, RF32)")
    public HobbyResponse alterarAtivo(@PathVariable Long id, @Valid @RequestBody AtivoRequest request) {
        Hobby hobby = hobbyService.alterarAtivo(id, usuarioLogado.atual(), request.ativo());
        return HobbyResponse.de(hobby);
    }

    @PostMapping("/{id}/habitos")
    @Operation(summary = "Cria um hábito a partir do hobby, copiando os atributos dele (RF51, RN17)")
    public ResponseEntity<HabitoResponse> criarHabito(@PathVariable Long id,
            @Valid @RequestBody HabitoDoHobbyRequest request) {
        Habito habito = habitoService.criarAPartirDoHobby(id, usuarioLogado.atual(), request.nome());

        // O recurso criado é um hábito: o Location aponta para /habitos/{id}, não para /hobbies.
        URI local = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/habitos/{id}")
                .buildAndExpand(habito.getId())
                .toUri();
        return ResponseEntity.created(local).body(HabitoResponse.de(habito));
    }
}
