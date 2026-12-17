package com.kalebe.orion.exception;

import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;

/**
 * Converte as exceções lançadas pelos controllers e services em respostas
 * no formato Problem Details (RFC 9457), como define o docs/api.md.
 */
@RestControllerAdvice
public class TratadorGlobalDeErros {

	private static final Logger log = LoggerFactory.getLogger(TratadorGlobalDeErros.class);

	/**
	 * Recurso inexistente ou de outro usuário (RN01): responde 404.
	 */
	@ExceptionHandler(RecursoNaoEncontradoException.class)
	ProblemDetail tratarRecursoNaoEncontrado(RecursoNaoEncontradoException e) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
		problema.setTitle("Recurso não encontrado");
		return problema;
	}

	/**
	 * Login errado: responde 401 com mensagem genérica (RN06).
	 */
	@ExceptionHandler(CredenciaisInvalidasException.class)
	ProblemDetail tratarCredenciaisInvalidas(CredenciaisInvalidasException e) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, e.getMessage());
		problema.setTitle("Não autorizado");
		return problema;
	}

	/**
	 * Token de uma conta que não existe mais: responde 401.
	 */
	@ExceptionHandler(NaoAutenticadoException.class)
	ProblemDetail tratarNaoAutenticado(NaoAutenticadoException e) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, e.getMessage());
		problema.setTitle("Não autorizado");
		return problema;
	}

	@ExceptionHandler(RegraNegocioException.class)
	ProblemDetail tratarRegraNegocio(RegraNegocioException e) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
		problema.setTitle("Regra de negócio violada");
		problema.setProperty("regra", e.getRegra());
		return problema;
	}

	/**
	 * Campos inválidos no corpo da requisição (Bean Validation): responde 400.
	 */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	ProblemDetail tratarDadosInvalidos(MethodArgumentNotValidException e) {
		String detalhe = e.getBindingResult().getAllErrors().stream()
				.map(erro -> erro.getDefaultMessage())
				.sorted()
				.collect(Collectors.joining(" "));
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detalhe);
		problema.setTitle("Dados inválidos");
		return problema;
	}

	/**
	 * Corpo que nem chega a virar o DTO: JSON mal formado ou valor fora do enum
	 * (ex.: "aparencia": "AZUL"). É erro de quem chamou, então responde 400, e não
	 * 500.
	 */
	@ExceptionHandler(HttpMessageNotReadableException.class)
	ProblemDetail tratarCorpoIlegivel(HttpMessageNotReadableException e) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
				"O corpo da requisição é inválido. Confira o formato e os valores dos campos.");
		problema.setTitle("Dados inválidos");
		return problema;
	}

	/**
	 * Dado inválido que só o service consegue conferir (ex.: fuso inexistente):
	 * responde 400.
	 */
	@ExceptionHandler(DadosInvalidosException.class)
	ProblemDetail tratarDadoInvalidoNoService(DadosInvalidosException e) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
		problema.setTitle("Dados inválidos");
		return problema;
	}

	/**
	 * Qualquer erro não previsto: responde 500 sem expor detalhes e registra no
	 * log.
	 * Fica por último: os handlers específicos acima têm prioridade.
	 */
	@ExceptionHandler(Exception.class)
	ProblemDetail tratarErroInesperado(Exception e) {
		log.error("Erro inesperado", e);
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
				"Ocorreu um erro inesperado. Tente novamente mais tarde.");
		problema.setTitle("Erro interno");
		return problema;
	}
}
