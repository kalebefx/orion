package com.kalebe.orion.exception;

/**
 * Login com e-mail ou senha errados. Responde 401 com a mesma mensagem nos dois casos (RN06),
 * para não revelar se o e-mail existe.
 */
public class CredenciaisInvalidasException extends RuntimeException {

    public CredenciaisInvalidasException() {
        super("E-mail ou senha inválidos.");
    }
}
