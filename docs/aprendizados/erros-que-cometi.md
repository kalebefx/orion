# Erros que cometi

O que eu errei codando e a forma certa. Releia de vez em quando: os mesmos erros costumam voltar.

## S05 · 29/11/2026

| Erro | Errado | Certo | Por quê |
|---|---|---|---|
| Ponto no lugar errado | `ProblemDetail.for.StatusAndDetail(...)` | `ProblemDetail.forStatusAndDetail(...)` | O nome do método é uma palavra só. `for` é palavra reservada (o laço) |
| Ponto no lugar do espaço | `(MethodArgumentNotValidException.e)` | `(MethodArgumentNotValidException e)` | Parâmetro é **tipo + espaço + nome** |
| Status trocados | 404 com `CONFLICT` e 409 com `NOT_FOUND` | 404 → `NOT_FOUND`, 409 → `CONFLICT` | Compila, mas responde errado. Conferir no `api.md` |
| `regra` no lugar do `detail` | `forStatusAndDetail(..., e.getRegra())` | `detail` = `e.getMessage()` e `setProperty("regra", e.getRegra())` | São dois campos diferentes do JSON |
| `@Valid` no tratador | `@Valid` em cima do `@ExceptionHandler` | `@Valid` no parâmetro do **controller** | É ele que dispara a validação; o tratador só recebe o erro |
| Import de outra biblioteca | `ch.qos.logback.classic.Logger`, `org.hibernate...internal...LoggerFactory` | `org.slf4j.Logger`, `org.slf4j.LoggerFactory` | Classes com o mesmo nome em bibliotecas diferentes. Desconfiar de `internal` |
| Anotação abrindo chave | `@ExceptionHandler(Exception.class){` | `@ExceptionHandler(Exception.class)` (sem chave) | Quem abre `{ }` é o método |
| Chave sobrando | `}}` no fim do arquivo | `}` | Cada `{` tem exatamente um `}` |
| YAML indentado | `    management:` (4 espaços) | `management:` na coluna 1 | Com espaço, vira filho de outro bloco e é ignorado |
| Dependência no lugar errado | Actuator no meio das dependências de teste | Junto das outras dependências da aplicação | Organização: o bloco de baixo do `pom.xml` é só de teste |
| `@Column` na classe | `@Column` em cima de `public class` | `@Column` em cima de **cada campo** | Descreve uma coluna, não a tabela. Erro: `annotation interface not applicable` |
| Entidade sem `@Id` | `private Long id;` sozinho | `@Id` + `@GeneratedValue(...)` | Sem isso o Hibernate não sabe qual é a chave |
| `@ManyToOne` no `id` | `@ManyToOne` em cima do `id` | `@ManyToOne` no campo `Usuario usuario` | É a relação com o dono, não a chave |
| Tipo primitivo no id | `long id` | `Long id` | Precisa poder ser `null` até o banco gerar |
| `char` para texto | `char cor` | `String cor` | `char` guarda uma letra só |
| Anotação sem nome nos valores | `@Column(length = 4,1)` | `@Column(precision = 4, scale = 1)` | Cada valor precisa ser `nome = valor` |
| Faltou `@JdbcTypeCode` | `String cor` ligada a `CHAR(7)` sem a anotação | `@JdbcTypeCode(SqlTypes.CHAR)` | Hibernate esperava `VARCHAR`, e a API não subiu |
| Construtores invertidos | Com parâmetros `protected` e vazio `public` | Com parâmetros `public` e vazio `protected` | O service fica em outro pacote e precisa do construtor com parâmetros |
| Construtor recebendo `id` | `Usuario(Long id, String nome, ...)` | `Usuario(String nome, ...)` | Quem gera o id é o banco |
| `snake_case` no Java | `private String senha_hash;` | `private String senhaHash;` | Java usa camelCase; o Spring converte para o banco |

## S05 · 01/12/2026

| Erro | Errado | Certo | Por quê |
|---|---|---|---|
| Commit fora do padrão | `Finalizando feat atributo` | `feat(atributo): cria repository e service` | Conventional Commits (`processo.md`): o histórico vira changelog e mostra o que cada commit fez |
| Service sem as RN de formato e de duplicado | Só cria e salva | Remover os espaços (RN02), conferir o duplicado antes de salvar (RN03), cor padrão (RN10) | Sem conferir antes, o índice único do banco barra com erro genérico em vez de um 409 com a `regra` |

## S06 · 06/12/2026 — Conceitos que confundi no fluxo do login

| Confundi | O certo |
|---|---|
| "O controller envia para o `CadastroRequest`" | O `CadastroRequest` é o **formato** do JSON que chega (DTO). O controller envia para o **`AuthService`** |
| "O cadastro já loga" | São duas chamadas: o cadastro responde 201 **sem token**; o token só vem no **login** |
| "O porteiro só roda no login" | O `SecurityConfig` roda em **toda** requisição. Cadastro e login passam porque estão na lista de rotas livres |
| "A API sabe que o token era do usuário 2" | A API não guarda tokens. Ela percebe que a **assinatura não bate** com o conteúdo alterado |
| "Token do dia" | O token vale **24 horas a partir do login** (`exp`), não até o fim do dia |

## S06 · 08/12/2026 — HabitoService

| Erro | Errado | Certo | Por quê |
|---|---|---|---|
| Achar que recurso de outro usuário é 409 | "Atributo de outro usuário dá 409" | **404** (`RecursoNaoEncontradoException`) | RN01: o recurso de outro usuário "não existe" para você. Responder diferente deixaria descobrir quais ids existem. 409 é só para regra quebrada em recurso seu |
| `if` e `for` soltos na classe | `for (...) { ... }` direto no corpo da classe | Dentro de um método, com assinatura, `Set` vazio e `return` | Em Java, comando só existe dentro de método. Sem a assinatura, o `for` não sabe o que são `ids` e `usuario` |
| Ponto no lugar da vírgula | `...IdNot(usuario, nomeLimpo.id)` | `...IdNot(usuario, nomeLimpo, id)` | Ponto = "pegue algo de dentro de". Vírgula = separa argumentos |
| Nome de método diferente do chamado | `bucarDoUsuarios` / `limparNome` | `buscarDoUsuario` / `limparNomeHabito` | `cannot find symbol` quase sempre é nome digitado errado |
| Singular × plural | `atributo.add(atributo)` | `atributos.add(atributo)` | `atributos` é o `Set` (o saco). `atributo` é um item |
| Chamar método do objeto no repositório | `habitoRepository.setAtivo(ativo)` | `habito.setAtivo(ativo)` | O repositório só busca e grava. Quem tem os campos é o objeto. O erro avisa: `location: variable habitoRepository` |
| Passar ids onde se espera objetos | `habito.trocarAtributos(atributoIds)` | `trocarAtributos(buscarAtributosDoUsuario(atributoIds, usuario))` | `trocarAtributos` recebe `Set<Atributo>`. Ids são números e precisam ser convertidos (e filtrados pelo usuário) |
| `save()` desnecessário no editar | `return habitoRepository.save(habito);` | `return habito;` | Dirty checking: o objeto veio do banco dentro do `@Transactional`, e o Hibernate grava sozinho. `save` só para objeto novo (`new`) |
