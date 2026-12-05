package com.kalebe.orion.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.kalebe.orion.domain.Usuario;
import com.kalebe.orion.dto.CadastroRequest;
import com.kalebe.orion.dto.LoginRequest;
import com.kalebe.orion.dto.TokenResponse;
import com.kalebe.orion.dto.UsuarioResponse;
import com.kalebe.orion.service.AuthService;
import com.kalebe.orion.service.TokenService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Rotas públicas de /auth (docs/api.md): não exigem token.
 */
@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticação")
public class AuthController {

    private final AuthService authService;
    private final TokenService tokenService;

    public AuthController(AuthService authService, TokenService tokenService) {
        this.authService = authService;
        this.tokenService = tokenService;
    }

    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cria a conta, o perfil e o caderno (RF01)")
    public UsuarioResponse cadastrar(@Valid @RequestBody CadastroRequest request) {
        return UsuarioResponse.de(authService.cadastrar(request.nome(), request.email(), request.senha()));
    }

    @PostMapping("/login")
    @Operation(summary = "Confere e-mail e senha e devolve um token válido por 24 horas (RF02, RF05)")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        Usuario usuario = authService.autenticar(request.email(), request.senha());
        return TokenResponse.de(tokenService.gerar(usuario));
    }
}
