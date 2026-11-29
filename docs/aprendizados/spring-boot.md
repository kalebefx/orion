# Spring Boot e API REST

*S05 · 29/11/2026*

## Arquitetura em camadas
Cada camada tem uma responsabilidade e só conversa com a de baixo.
Mapa completo em [`../diagramas/arquitetura-em-camadas.md`](../diagramas/arquitetura-em-camadas.md).

| Camada | Pacote | Cuida de | Não faz |
|---|---|---|---|
| Controller | `controller/` | HTTP: rota, status, validar o DTO (`@Valid`) | Regra de negócio |
| Service | `service/` | Regras (RN) e exceções | Nada de HTTP |
| Repository | `repository/` | Falar com o banco | Regra de negócio |
| Entidade | `domain/` | Espelhar a tabela | Regra de HTTP |
| DTO | `dto/` | O formato do JSON de entrada e saída | — |

Os erros não seguem o caminho normal: a exceção "pula" direto para o tratador global.

## OpenAPI e Swagger
- **OpenAPI** é um padrão (um JSON) que descreve uma API: quais rotas existem, o que recebem e o que devolvem.
- **Swagger UI** é a página que mostra esse JSON de forma visual, com o botão "Try it out" para testar.
- No Spring, quem gera o JSON sozinho, lendo os controllers, é a biblioteca **springdoc-openapi**.

```
/api/v1/v3/api-docs      → o JSON (OpenAPI)
/api/v1/swagger-ui.html  → a página visual (Swagger UI)
```

> **Minha anotação:** o Swagger é um conjunto de ferramentas para projetar, construir, documentar e testar
> APIs REST, baseado na especificação OpenAPI. Cria a documentação para o uso de uma API e aceita os formatos JSON e YAML.

A documentação nasce do código, então nunca fica desatualizada. O front e o Postman se guiam por ela.
O Swagger lista só **rotas**. O tratador de erros e o `/health` não aparecem lá.

## Códigos de status HTTP

| Faixa | Significado | Exemplos no Orion | No código |
|---|---|---|---|
| 2xx | Sucesso | 200, 201, 204 | `OK`, `CREATED`, `NO_CONTENT` |
| 4xx | Erro de quem chamou | 400 dados inválidos · 401 sem token · 404 não existe · 409 viola regra | `BAD_REQUEST`, `UNAUTHORIZED`, `NOT_FOUND`, `CONFLICT` |
| 5xx | Erro do servidor | 500 bug não tratado | `INTERNAL_SERVER_ERROR` |

## Problem Details (RFC 9457)
Formato padrão de mercado para respostas de erro em JSON. O Spring já tem a classe `ProblemDetail`.
O Orion acrescenta o campo `regra` (ver `api.md`).

```json
{ "title": "Regra de negócio violada", "status": 409,
  "detail": "Já existe um atributo chamado 'Saúde'.", "regra": "RN09" }
```

```java
problema.setTitle("Regra de negócio violada"); // título curto, sem ponto final
problema.setProperty("regra", e.getRegra());   // campo extra
```

Quando o `type` não aparece no JSON, ele vale `about:blank` (o Spring omite o padrão).

## Tratamento global de erros
Em vez de `try/catch` em cada controller, uma única classe **intercepta** as exceções
de todos os controllers e **traduz** cada tipo numa resposta HTTP.

No Orion (`exception/TratadorGlobalDeErros.java`):

| Método | Exceção | Status |
|---|---|---|
| `tratarRecursoNaoEncontrado` | `RecursoNaoEncontradoException` (nossa) | 404 |
| `tratarRegraNegocio` | `RegraNegocioException` (nossa) | 409 + `regra` |
| `tratarDadosInvalidos` | `MethodArgumentNotValidException` (do Spring, quando o `@Valid` falha) | 400 |
| `tratarErroInesperado` | `Exception` (todo o resto) | 500 |

```java
@ExceptionHandler(RecursoNaoEncontradoException.class)
ProblemDetail tratarRecursoNaoEncontrado(RecursoNaoEncontradoException e) {
    ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    problema.setTitle("Recurso não encontrado");
    return problema;
}
```

- **O mais específico vence:** uma `RegraNegocioException` vai para o método dela (409). Só o que sobrar cai no `Exception` (500). Funciona como o `else` de um `if / else if`.
- **No 500, o `detail` é genérico:** a mensagem de um bug pode expor SQL ou classes. O erro real vai para o log.
- **Recurso de outro usuário responde 404**, e não 403 (RN01): o 403 confirmaria que o recurso existe.
- **O 401 não passa por aqui:** quem barra é o filtro de segurança (S06).

## Log (SLF4J)
Registro do que acontece na aplicação, mostrado no terminal (e no painel do Railway em produção). O Spring já traz o SLF4J.

```java
private static final Logger log = LoggerFactory.getLogger(TratadorGlobalDeErros.class);

log.error("Erro inesperado", e); // mensagem + a exceção completa, com arquivo e linha do erro
```

## Health check (/health) e Actuator
Pense na API como uma **loja**. O Railway e o "vigia" (monitor de uptime) batem na porta de tempos em tempos
perguntando **"tá vivo aí?"**. O `/health` é essa porta: responde `{"status":"UP"}`, ou `DOWN` se algo caiu (RNF05).

O **Spring Boot Actuator** é o kit oficial que cria essa porta, e ele confere se o **banco** responde antes de dizer `UP`.
No Orion: uma `<dependency>` no `pom.xml` e o prefixo `/actuator` removido no `application.yml`.

```json
{"groups":["liveness","readiness"],"status":"UP"}
```

`liveness` = "o processo está vivo?". `readiness` = "está pronto para receber requisições?".

## Entidade JPA
Classe Java que **espelha uma tabela**: cada objeto é uma linha, cada campo é uma coluna.
O Hibernate (JPA) traduz entre os dois, e é por isso que o repository salva e busca sem SQL.

```java
@Entity
@Table(name = "atributo")
public class Atributo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;          // a chave estrangeira vira um objeto

    @Column(nullable = false, length = 40)
    private String nome;

    protected Atributo() { }          // só para o JPA

    public Atributo(Usuario usuario, String nome, ...) { ... } // para o service
}
```

- Com `ddl-auto: validate`, se a entidade não bater com a tabela, **a API não sobe** e diz a coluna errada
  (ex.: `wrong column type encountered in column [cor]`).
- O Spring converte camelCase em snake_case sozinho (`senhaHash` → `senha_hash`).
  O `name` do `@Column` só é necessário quando os nomes são diferentes de verdade.

Anotações usadas: [anotacoes.md](anotacoes.md). Checklist: [regras-gerais.md](regras-gerais.md#entidade).

## application.yml: a indentação manda
No YAML, **a quantidade de espaços diz quem é filho de quem**. Sempre 2 espaços por nível, nunca Tab.
Os blocos principais (`spring`, `server`, `springdoc`, `management`) começam na coluna 1.

```yaml
management:          # coluna 1: bloco principal
  endpoints:         # 2 espaços: filho de management
    web:
      base-path: /
```

Um espaço a mais e a configuração vira filha de outro bloco, e o Spring a ignora sem avisar.

## De onde vêm as anotações
Anotações como `@Configuration` não são do Java: vêm de bibliotecas, que entram pelo `pom.xml`.
Se aparecer `cannot find symbol`: confira o `import`, e depois se a dependência está no `pom.xml`.
Dependências do Spring Boot não precisam de `<version>`: o `spring-boot-starter-parent` já define.
