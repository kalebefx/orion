package com.kalebe.orion.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.kalebe.orion.config.UsuarioLogado;
import com.kalebe.orion.domain.Atributo;
import com.kalebe.orion.dto.AtributoDetalheResponse;
import com.kalebe.orion.dto.AtributoRequest;
import com.kalebe.orion.dto.AtributoResponse;
import com.kalebe.orion.service.AtributoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Rotas de /atributos (docs/api.md, RF17–RF20).
 * Só cuida de HTTP: recebe o DTO validado, chama o service e devolve o DTO de saída.
 */
@RestController
@RequestMapping("/atributos")
@Tag(name = "Atributos")
public class AtributoController {

    private final AtributoService atributoService;
    private final UsuarioLogado usuarioLogado;

    public AtributoController(AtributoService atributoService, UsuarioLogado usuarioLogado) {
        this.atributoService = atributoService;
        this.usuarioLogado = usuarioLogado;
    }

    @GetMapping
    @Operation(summary = "Lista os atributos do usuário (RF17)")
    public List<AtributoResponse> listar() {
        return atributoService.listarAtributos(usuarioLogado.atual()).stream()
                .map(AtributoResponse::de)
                .toList();
    }

    @PostMapping
    @Operation(summary = "Cria um atributo (RF18)")
    public ResponseEntity<AtributoResponse> criar(@Valid @RequestBody AtributoRequest request) {
        Atributo atributo = atributoService.adicionarAtributo(
                usuarioLogado.atual(), request.nome(), request.cor(), request.metaHorasSemanais());

        // 201 Created + header Location com o endereço do recurso novo (/atributos/{id}).
        URI local = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(atributo.getId())
                .toUri();
        return ResponseEntity.created(local).body(AtributoResponse.de(atributo));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalhe do atributo, com a contagem de vínculos (RF17, RN12)")
    public AtributoDetalheResponse buscar(@PathVariable Long id) {
        Atributo atributo = atributoService.buscarAtributoPorId(id, usuarioLogado.atual());
        return AtributoDetalheResponse.de(atributo,
                atributoService.contarHabitosVinculados(atributo),
                atributoService.contarHobbiesVinculados(atributo));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Edita o atributo, inclusive a meta (RF19, RF44)")
    public AtributoResponse editar(@PathVariable Long id, @Valid @RequestBody AtributoRequest request) {
        Atributo atributo = atributoService.editarAtributo(
                id, usuarioLogado.atual(), request.nome(), request.cor(), request.metaHorasSemanais());
        return AtributoResponse.de(atributo);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui o atributo e remove os vínculos (RF20, RN12)")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        atributoService.excluirAtributo(id, usuarioLogado.atual());
        return ResponseEntity.noContent().build();
    }
}
