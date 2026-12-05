package com.kalebe.orion.exception;

/**
 * A requisição chegou sem um usuário válido (ex.: o token é de uma conta que não existe mais).
 * Responde 401, como quando falta o token.
 */
public class NaoAutenticadoException extends RuntimeException {

    public NaoAutenticadoException() {
        super("Faça login para continuar.");
    }
}
