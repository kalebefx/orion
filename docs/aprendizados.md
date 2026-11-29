# Diário de Aprendizados — Projeto Orion

## String.isBlank()
Retorna `true` se a String for vazia ou só tiver espaços em branco.
Diferente de `.isEmpty()`, que não considera espaços.

```java
if (nome.isBlank()) // "   " → true
```

---

## throw new IllegalArgumentException
Lança uma exceção quando um argumento passado é inválido.
Usado para validar entradas de métodos.

```java
throw new IllegalArgumentException("Nome não pode ser vazio.");
```

---

## .equalsIgnoreCase()
Compara duas Strings ignorando diferença entre maiúsculas e minúsculas.

```java
"Java".equalsIgnoreCase("java") // → true
```

---

## .size()
Retorna o número de elementos de uma `List`.
Equivalente ao `.length` de arrays.

```java
lista.size() // → int com total de elementos
```

---

## removeIf() com lambda
Remove da lista todos os elementos que atendam a uma condição.

```java
this.habitos.removeIf(h -> h.getNome().equalsIgnoreCase(nome));
```

---

## .add()
Adiciona um elemento ao final de uma `List`.

```java
this.habitos.add(novoHabito);
```

---

## for-each com objeto próprio
Itera sobre uma lista de objetos de uma classe que você criou.

```java
for (Bloco bloco : semana.getListaBlocos()) {
    // bloco = cada elemento da lista
}
```

---

## StringBuilder + sb.append()
Monta Strings de forma eficiente, especialmente dentro de loops.
Mais performático do que concatenar com `+` repetidamente.
Sempre finalizar com `.toString()` para converter de volta para String.

```java
StringBuilder sb = new StringBuilder();
sb.append("Dia: " + bloco.getDiaDaSemana() + "\n");
sb.append("Ação: " + bloco.getAcao() + "\n");
return sb.toString();
```

---

## Expressão Lambda ( e -> )
O nome antes do `->` representa cada elemento da coleção sendo processada.
É um atalho para escrever lógica inline sem criar um método separado.
O nome pode ser qualquer coisa: `e`, `h`, `item`, `bloco` — só representa o elemento atual.

```java
lista.removeIf(item -> item.getNome().equals("x"));
//             ^^^^    ^^^^^^^^^^^^^^^^^^^^^^^^^^^
//          parâmetro         condição (corpo)
```

---

# S05 — Swagger, tratamento global de erros e /health

## OpenAPI e Swagger
**OpenAPI** é um padrão (um JSON) que descreve uma API: quais rotas existem, o que cada uma recebe e o que devolve.
**Swagger UI** é a página web que lê esse JSON e mostra a API de forma visual, com botão "Try it out" para testar.
No Spring, quem gera o JSON sozinho, lendo os controllers, é a biblioteca **springdoc-openapi**.

```
/api/v1/v3/api-docs      → o JSON (OpenAPI)
/api/v1/swagger-ui.html  → a página visual (Swagger UI)
```

Por que usar: a documentação nasce do código, então nunca fica desatualizada. O front e o Postman se guiam por ela.

---

## Anotações do Swagger (@Tag, @Operation)
Enfeitam a documentação gerada. Não mudam o comportamento da API.

```java
@Tag(name = "Atributos")
@Operation(summary = "Lista os atributos do usuário")
```

---

## Exceção (Exception)
Um objeto que "interrompe" o fluxo normal quando algo dá errado. Ela sobe pela pilha de chamadas
(service → controller → Spring) até alguém tratá-la com `catch`. Se ninguém tratar, o Spring devolve um erro 500 genérico.

```java
throw new RecursoNaoEncontradoException("Atributo não encontrado");
```

---

## Exceção personalizada
Uma classe própria que estende `RuntimeException`. Dá nome ao problema de negócio e pode carregar dados extras (como o ID da regra).

```java
public class RegraNegocioException extends RuntimeException {
    private final String regra; // ex.: "RN21"
    public RegraNegocioException(String regra, String mensagem) {
        super(mensagem);
        this.regra = regra;
    }
}
```

---

## Tratamento global de erros (@RestControllerAdvice + @ExceptionHandler)
Em vez de colocar `try/catch` em cada controller, uma única classe "escuta" as exceções de todos os controllers
e transforma cada tipo numa resposta HTTP padronizada.

```java
@RestControllerAdvice
public class TratadorGlobalDeErros {
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    ProblemDetail tratar(RecursoNaoEncontradoException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }
}
```

`@RestControllerAdvice` = "esta classe aconselha todos os controllers".
`@ExceptionHandler(X.class)` = "este método trata a exceção X".

---

## Problem Details (RFC 9457)
Formato padrão de mercado para respostas de erro em JSON. O Spring já tem a classe `ProblemDetail`.
O Orion acrescenta o campo `regra` (ver `api.md`).

```json
{ "type": "about:blank", "title": "Conflito de horário", "status": 409,
  "detail": "O bloco se sobrepõe a 'Estudar Java'.", "regra": "RN21" }
```

```java
problema.setProperty("regra", "RN21"); // campo extra
```

---

## Códigos de status HTTP
O número que diz ao cliente o que aconteceu, antes mesmo de ler o corpo.

| Faixa | Significado | Exemplos no Orion |
|---|---|---|
| 2xx | Sucesso | 200 OK, 201 Created, 204 No Content |
| 4xx | Erro de quem chamou | 400 dados inválidos, 401 sem token, 404 não existe, 409 viola regra |
| 5xx | Erro do servidor | 500 bug não tratado |

---

## Health check (/health) e Spring Boot Actuator
Health check é uma rota que responde "estou vivo" (`{"status":"UP"}`). O Railway e o monitor de uptime
chamam ela de tempos em tempos para saber se a API caiu (RNF05).
O **Spring Boot Actuator** é uma dependência que já entrega o `/health` pronto, inclusive testando se o banco responde.
Ela não precisa de login (rota pública).

Swagger e um framework ferramenta cria doc para ass o uso de uma api, aceita o formato json e yamel, é um conjunto de ferramentas para projetar, construir, documentar e testar APIs RESTful baseado na especificação OpenAPI.
