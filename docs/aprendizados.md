# Diário de Aprendizados — Projeto Orion

Anotações de estudo para reler no dia a dia. Cada conceito tem uma explicação curta e um exemplo.

## 🔁 Estudar mais

- Tratamento de erros e exceções personalizadas

## Índice

1. [Java básico](#1-java-básico) — Strings, listas, lambda e laços
2. [Java: classes, exceções e anotações](#2-java-classes-exceções-e-anotações)
3. [Spring Boot e API REST](#3-spring-boot-e-api-rest) — camadas, Swagger, erros e `/health`
4. [Ferramentas e hábitos](#4-ferramentas-e-hábitos) — ler erros do Maven e ler o `api.md`

---

## 1. Java básico

*Aprendido no console de estudo (antes da S05).*

### String.isBlank()
Retorna `true` se a String for vazia ou só tiver espaços em branco.
Diferente de `.isEmpty()`, que não considera espaços.

```java
if (nome.isBlank()) // "   " → true
```

### .equalsIgnoreCase()
Compara duas Strings ignorando a diferença entre maiúsculas e minúsculas.

```java
"Java".equalsIgnoreCase("java") // → true
```

### StringBuilder + sb.append()
Monta Strings de forma eficiente, especialmente dentro de laços.
É mais rápido do que concatenar com `+` repetidas vezes.
Sempre termine com `.toString()` para voltar a ser String.

```java
StringBuilder sb = new StringBuilder();
sb.append("Dia: " + bloco.getDiaDaSemana() + "\n");
sb.append("Ação: " + bloco.getAcao() + "\n");
return sb.toString();
```

### .add() e .size()
`.add()` coloca um elemento no fim de uma `List`. `.size()` devolve quantos elementos ela tem
(equivale ao `.length` dos arrays).

```java
this.habitos.add(novoHabito);
lista.size(); // → int com o total de elementos
```

### for-each com objeto próprio
Percorre uma lista de objetos de uma classe que você criou.

```java
for (Bloco bloco : semana.getListaBlocos()) {
    // bloco = cada elemento da lista
}
```

### Expressão lambda ( e -> )
O nome antes do `->` representa cada elemento da coleção sendo processado.
É um atalho para escrever uma lógica curta sem criar um método separado.
O nome pode ser qualquer um (`e`, `h`, `item`, `bloco`): ele só representa o elemento atual.

```java
lista.removeIf(item -> item.getNome().equals("x"));
//             ^^^^    ^^^^^^^^^^^^^^^^^^^^^^^^^^^
//          parâmetro         condição (corpo)
```

### removeIf() com lambda
Remove da lista todos os elementos que atendem a uma condição.

```java
this.habitos.removeIf(h -> h.getNome().equalsIgnoreCase(nome));
```

---

## 2. Java: classes, exceções e anotações

*S05 · 29/11/2026*

### Método × construtor
- **Construtor:** tem o **mesmo nome da classe** e **não tem tipo de retorno**. Roda no `new`.
- **Método:** tem um **tipo de retorno** antes do nome (ou `void`).

```java
public RegraNegocioException(String regra, String mensagem) { ... } // construtor
ProblemDetail tratarRegraNegocio(RegraNegocioException e) { ... }   // método (retorna ProblemDetail)
```

### Herança com extends e super(...)
`extends` faz a classe ser filha de outra e herdar os campos e métodos dela.
`super(...)` chama o construtor da classe mãe, passando o que ela precisa guardar.

```java
public class RecursoNaoEncontradoException extends RuntimeException {
    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem); // a mãe guarda a mensagem
    }
}

e.getMessage(); // método herdado da mãe
```

Sem o `super(mensagem)`, o `getMessage()` devolveria `null`.

### Declarar uma variável com o resultado de um método (método fábrica)
Leia **da direita para a esquerda**: o lado direito cria o objeto, e o `=` guarda na variável.

```java
ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
└── tipo ──┘ └ nome ┘   └─ classe ─┘ └──── método ───┘ └─ 1º argumento ─┘ └ 2º argumento ┘
```

- `forStatusAndDetail` é um **método estático** (chamado pela classe, sem `new`) que funciona como
  uma "fábrica": recebe os dados e devolve o objeto pronto. É um nome só, sem ponto no meio.
- Os **argumentos** vão entre parênteses, separados por vírgula, **na ordem** que o método espera.

**Ponto × espaço:** o ponto acessa algo **dentro** de uma classe ou objeto (`ProblemDetail.forStatusAndDetail`).
O espaço separa **tipo e nome** (`RegraNegocioException e`).

### Exceção (Exception)
Um objeto que interrompe o fluxo normal quando algo dá errado. Ela sobe pela pilha de chamadas
(service → controller → Spring) até alguém tratá-la. Se ninguém tratar, o Spring devolve um erro 500 genérico.

```java
throw new RecursoNaoEncontradoException("Atributo não encontrado");
throw new IllegalArgumentException("Nome não pode ser vazio."); // exceção do próprio Java
```

### Exceções checked × unchecked (Exception × RuntimeException)
As exceções do Java formam uma árvore de herança. Essas classes vêm do próprio Java (`java.lang`, sem import).
Ninguém decora a biblioteca padrão: aprende-se usando e consultando o Javadoc.

```
Throwable
├── Error                  ← problema da JVM (falta de memória). Não se trata.
└── Exception              ← checked: o compilador obriga a declarar "throws"
    └── RuntimeException   ← unchecked: sobe livre, sem "throws"
        ├── IllegalArgumentException
        └── RegraNegocioException (nossa)
```

- **Checked:** todo método por onde ela passa precisa declarar `throws`.
- **Unchecked:** não precisa. É o padrão do Spring.

No Orion as exceções são unchecked porque quem trata é um lugar só, o tratador global.
Os métodos do meio (service, controller) não precisam saber delas.

### Exceção personalizada
Uma classe própria que estende `RuntimeException`. Dá nome ao problema de negócio
e pode carregar dados extras, como o ID da regra.

```java
public class RegraNegocioException extends RuntimeException {
    private final String regra; // ex.: "RN09"
    public RegraNegocioException(String regra, String mensagem) {
        super(mensagem);
        this.regra = regra;
    }
    public String getRegra() { return regra; }
}
```

### De onde vêm as anotações (@Bean, @Configuration...)
Anotações como `@Configuration` não são do Java: vêm de bibliotecas, que entram pelo `pom.xml`.
Se aparecer `cannot find symbol` numa anotação:

1. Confira o `import` (na maioria das vezes é isso).
2. Se a biblioteca não estiver no projeto, adicione o `<dependency>` no `pom.xml`.

Dá para criar uma anotação própria com `@interface`, mas é raro.

### Anotação não abre chave
A anotação é uma etiqueta colada em cima do método. Quem abre `{ }` é o método.

```java
@ExceptionHandler(Exception.class)                  // sem chave aqui
ProblemDetail tratarErroInesperado(Exception e) {   // a chave abre aqui
    ...
}
```

### Import errado: classes com o mesmo nome
Várias bibliotecas têm classes com o **mesmo nome** (ex.: `Logger` existe no SLF4J, no Logback e no Hibernate).
Quem define qual classe é usada é o **pacote**, o caminho antes do nome.

```java
import org.slf4j.Logger;                                             // ✅ o que queremos
import ch.qos.logback.classic.Logger;                                // ❌ outra biblioteca
import org.hibernate.validator.internal.util.logging.LoggerFactory;  // ❌ interno do Hibernate
```

Quando o editor completar o import sozinho, confira o começo do caminho.
Se tiver `internal`, desconfie: é código interno de outra biblioteca.

---

## 3. Spring Boot e API REST

*S05 · 29/11/2026*

### Arquitetura em camadas (Controller → Service → Repository)
Cada camada tem uma responsabilidade e só conversa com a de baixo.
Mapa completo em [`diagramas/arquitetura-em-camadas.md`](diagramas/arquitetura-em-camadas.md).

| Camada | Cuida de | Não faz |
|---|---|---|
| Controller | HTTP: rota, status, validar o DTO (`@Valid`) | Regra de negócio |
| Service | Regras (RN) e exceções | Nada de HTTP |
| Repository | Falar com o banco | Regra de negócio |

Os erros não seguem o caminho normal: a exceção "pula" direto para o tratador global,
que devolve o JSON de erro ao cliente. O `@Valid` vai no **parâmetro do controller**, não no tratador.

### Migration (Flyway)
Arquivo `.sql` **versionado** que cria ou altera tabelas. Fica em `src/main/resources/db/migration`.
Quando a API sobe, o Flyway roda as migrations que ainda não rodaram e anota cada uma na tabela `flyway_schema_history`.

- Nome: `V1__cria_usuario_e_atributo.sql` → `V` + número + **dois** `_` + descrição.
- **Nunca editar** uma migration que já rodou. Mudou o banco? Cria a próxima (`V2__...`).
- O Hibernate não cria tabelas no Orion (`ddl-auto: validate`): ele só confere se a entidade bate com a tabela.

| SQL | Significa |
|---|---|
| `BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY` | id numérico que o banco gera sozinho (1, 2, 3...) |
| `NOT NULL` | campo obrigatório |
| `DEFAULT 'x'` | valor usado quando ninguém informa |
| `REFERENCES usuario (id) ON DELETE CASCADE` | chave estrangeira: apagou o usuário, apaga os atributos dele |
| `CHECK (...)` | o banco recusa valores fora da regra |
| `CREATE UNIQUE INDEX ... (usuario_id, lower(nome))` | não deixa repetir o nome para o mesmo usuário, ignorando maiúsculas |

### OpenAPI e Swagger
- **OpenAPI** é um padrão (um JSON) que descreve uma API: quais rotas existem, o que cada uma recebe e o que devolve.
- **Swagger UI** é a página web que lê esse JSON e mostra a API de forma visual, com o botão "Try it out" para testar.
- No Spring, quem gera o JSON sozinho, lendo os controllers, é a biblioteca **springdoc-openapi**.

```
/api/v1/v3/api-docs      → o JSON (OpenAPI)
/api/v1/swagger-ui.html  → a página visual (Swagger UI)
```

> **Minha anotação:** o Swagger é um conjunto de ferramentas para projetar, construir, documentar e testar
> APIs REST, baseado na especificação OpenAPI. Cria a documentação para o uso de uma API e aceita os formatos JSON e YAML.

Por que usar: a documentação nasce do código, então nunca fica desatualizada. O front e o Postman se guiam por ela.
O Swagger lista só **rotas** (métodos dos controllers). O tratador de erros não é rota, por isso não aparece lá sozinho.

### Anotações do Swagger (@Tag, @Operation)
Enfeitam a documentação gerada. Não mudam o comportamento da API.

```java
@Tag(name = "Atributos")
@Operation(summary = "Lista os atributos do usuário")
```

### Códigos de status HTTP
O número que diz ao cliente o que aconteceu, antes mesmo de ele ler o corpo.

| Faixa | Significado | Exemplos no Orion | No código |
|---|---|---|---|
| 2xx | Sucesso | 200, 201, 204 | `OK`, `CREATED`, `NO_CONTENT` |
| 4xx | Erro de quem chamou | 400 dados inválidos · 401 sem token · 404 não existe · 409 viola regra | `BAD_REQUEST`, `UNAUTHORIZED`, `NOT_FOUND`, `CONFLICT` |
| 5xx | Erro do servidor | 500 bug não tratado | `INTERNAL_SERVER_ERROR` |

### Problem Details (RFC 9457)
Formato padrão de mercado para respostas de erro em JSON. O Spring já tem a classe `ProblemDetail`.
O Orion acrescenta o campo `regra` (ver `api.md`).

```json
{ "type": "about:blank", "title": "Regra de negócio violada", "status": 409,
  "detail": "Já existe um atributo chamado 'Saúde'.", "regra": "RN09" }
```

```java
problema.setTitle("Regra de negócio violada"); // título curto, sem ponto final
problema.setProperty("regra", e.getRegra());   // campo extra
```

### Tratamento global de erros (@RestControllerAdvice + @ExceptionHandler)
Em vez de colocar `try/catch` em cada controller, uma única classe **intercepta** as exceções
de todos os controllers e **traduz** cada tipo numa resposta HTTP padronizada.

- `@RestControllerAdvice` = "esta classe é o plantão de erros de todos os controllers" (a resposta vira JSON).
- `@ExceptionHandler(X.class)` = "este método trata a exceção X". O Spring entrega a exceção no parâmetro `e`.

No Orion (`exception/TratadorGlobalDeErros.java`):

| Método | Exceção | Status |
|---|---|---|
| `tratarRecursoNaoEncontrado` | `RecursoNaoEncontradoException` (nossa) | 404 |
| `tratarRegraNegocio` | `RegraNegocioException` (nossa) | 409 + `regra` |
| `tratarDadosInvalidos` | `MethodArgumentNotValidException` (do Spring, quando o `@Valid` falha) | 400 |
| `tratarErroInesperado` | `Exception` (todo o resto) | 500 |

O 401 não passa por aqui: quem barra é o filtro de segurança (S06).

```java
@ExceptionHandler(RecursoNaoEncontradoException.class)
ProblemDetail tratarRecursoNaoEncontrado(RecursoNaoEncontradoException e) {
    ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    problema.setTitle("Recurso não encontrado");
    return problema;
}
```

Recurso de **outro usuário** também responde 404, e não 403 (RN01): o 403 confirmaria que o recurso existe.

### Erro 500 "pega-tudo": o mais específico vence
`@ExceptionHandler(Exception.class)` pega qualquer exceção que não tenha um método próprio.
O Spring sempre escolhe o handler **mais específico**: uma `RegraNegocioException` continua indo
para o método dela (409), e só o que sobrar cai no `Exception` (500). Funciona como o `else` de um `if / else if`.

No 500, o `detail` é **genérico**: a mensagem de um bug pode expor detalhes internos (SQL, classes).
O erro de verdade vai para o **log**, que só o desenvolvedor vê.

### Log (SLF4J)
Registro do que acontece na aplicação, mostrado no terminal (e no painel do Railway em produção).
O Spring já traz o SLF4J.

```java
private static final Logger log = LoggerFactory.getLogger(TratadorGlobalDeErros.class);

log.error("Erro inesperado", e); // mensagem + a exceção completa, com arquivo e linha do erro
```

### Health check (/health) e Spring Boot Actuator
Pense na API como uma **loja**. O Railway e o "vigia" (monitor de uptime) batem na porta de tempos em tempos
e perguntam **"tá vivo aí?"**, sem comprar nada. O `/health` é essa porta: uma rota que responde só
"estou vivo" (`{"status":"UP"}`). Se não responder, ou responder `DOWN`, o vigia avisa que a API caiu (RNF05).
É uma rota pública, sem login, feita para máquinas e não para o front, por isso não aparece no Swagger.

Duas formas de fazer:

| Forma | Como | Avisa se o banco cair? |
|---|---|---|
| **Spring Boot Actuator** ✅ (escolhida) | Kit oficial do Spring: só ligar no `pom.xml` e configurar no `application.yml` | Sim: responde `DOWN` |
| Controller próprio | Escrever uma classe com `@GetMapping("/health")` | Não: responde `UP` mesmo com o banco fora |

No Orion: 1 `<dependency>` no `pom.xml` (sem `<version>`, quem define é o `spring-boot-starter-parent`)
e o prefixo `/actuator` removido no `application.yml`. Resposta:

```json
{"groups":["liveness","readiness"],"status":"UP"}
```

`liveness` ("o processo está vivo?") e `readiness` ("está pronto para receber requisições?") são verificações
que plataformas de deploy usam. O que importa para o monitor é o `status`.

### YAML: a indentação manda
No `application.yml`, **a quantidade de espaços diz quem é filho de quem**. Sempre 2 espaços por nível, nunca Tab.
Os blocos principais (`spring`, `server`, `springdoc`, `management`) começam na coluna 1.

```yaml
management:          # coluna 1: bloco principal
  endpoints:         # 2 espaços: filho de management
    web:
      base-path: /
```

Um espaço a mais e a configuração vira filha de outro bloco, e o Spring a ignora sem avisar.

### Testar o tratador de erros com um controller temporário
O tratador não é rota, então não dá para chamá-lo direto. Para vê-lo funcionando, cria-se um controller
**temporário** com uma rota que lança cada exceção (`GET /teste-erros/404` → `throw new RecursoNaoEncontradoException(...)`).
As rotas aparecem no Swagger: **Try it out → Execute** e o JSON de erro aparece no *Response body*.
No 500, a mensagem do bug **não** aparece para o cliente, só no log do terminal.
Depois do teste, o controller é **apagado** e nunca entra num commit.

---

## 4. Ferramentas e hábitos

*S05 · 29/11/2026*

### Como ler um erro de compilação do Maven
Procure as linhas `[ERROR]` que têm o caminho de um arquivo `.java`. O resto (Help, `-e`, `-X`) é rodapé e pode ser ignorado.

```
[ERROR] /C:/.../TratadorGlobalDeErros.java:[28,56] <identifier> expected
        └──────── arquivo ────────────────┘ └linha,coluna┘ └─ o que o Java esperava ─┘
```

- `[28,56]` = linha 28, coluna 56 (no VS Code: `Ctrl+G` vai para a linha, e a barra de baixo mostra `Ln, Col`).
- `<identifier> expected` = "esperava um nome aqui" (de variável, método ou classe).
- `'(' expected` / `';' expected` = "esperava um parêntese / um ponto e vírgula aqui".

**Um erro de digitação pode gerar vários erros em cascata.** Corrija sempre o **primeiro** e compile de novo:
muitas vezes os outros somem junto.

**Compilar não é o mesmo que estar certo:** trocar `NOT_FOUND` por `CONFLICT` compila, mas responde o status errado.
Quem pega esse tipo de erro são os testes.

**Compilar não reinicia a API:** para ver uma mudança no navegador, pare o `spring-boot:run` (Ctrl+C) e suba de novo.

### Como ler o api.md e codar junto
O `api.md` é o pedido do cliente, e o código é o prato. Antes de escrever uma classe,
ache a linha do documento que ela atende e transforme cada linha numa decisão de código.

| No api.md | No código |
|---|---|
| Campo `regra` no JSON de erro | Campo `regra` na `RegraNegocioException` |
| 404: não existe ou é de outro usuário | `RecursoNaoEncontradoException` → 404 |
| 409: viola regra de negócio | `RegraNegocioException` → 409 |

Dica: abra o `api.md` lado a lado com o código (botão direito na aba → Split Right).
As regras de negócio não precisam ser decoradas: procure pelo ID (`RN09`) em `regras-de-negocio.md`.
