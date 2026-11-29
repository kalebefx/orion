# Anotações

As anotações **menos óbvias** que já usamos no Orion. As comuns (`@Entity`, `@Table`, `@Id`, `@Column`...)
ficam de fora, porque se decoram de tanto usar.

Lembrete: anotação é uma etiqueta colada **em cima** de uma classe, campo ou método. Ela **não abre chave**.

## Entidades (JPA / Hibernate)

| Anotação | Onde vai | O que faz | Exemplo no Orion |
|---|---|---|---|
| `@GeneratedValue(strategy = GenerationType.IDENTITY)` | No `id` | O banco gera o valor (1, 2, 3...) | `Usuario.id`, `Atributo.id` |
| `@ManyToOne(fetch = FetchType.LAZY, optional = false)` | No campo do "dono" | "Muitos para um": vários atributos para um usuário | `Atributo.usuario` |
| `@JoinColumn(name = "usuario_id", nullable = false)` | Junto do `@ManyToOne` | Diz qual coluna do banco guarda a chave estrangeira | `Atributo.usuario` |
| `@JdbcTypeCode(SqlTypes.CHAR)` | Em `String` ligada a `CHAR(n)` | Avisa o Hibernate que a coluna é `CHAR`, e não `VARCHAR`. Sem ela, a API não sobe | `Atributo.cor` |
| `@Column(precision = 4, scale = 1)` | Em `BigDecimal` | Dígitos no total (`precision`) e depois da vírgula (`scale`) | `Atributo.metaHorasSemanais` |

`fetch = FetchType.LAZY` → só busca o usuário no banco se alguém pedir.
`optional = false` → todo atributo tem que ter um usuário.

## Tratamento de erros

| Anotação | Onde vai | O que faz | Exemplo no Orion |
|---|---|---|---|
| `@RestControllerAdvice` | Na classe | "Plantão de erros" de todos os controllers. A resposta vira JSON | `TratadorGlobalDeErros` |
| `@ExceptionHandler(X.class)` | No método | "Este método trata a exceção X". O Spring entrega a exceção no parâmetro | Os 4 métodos do tratador |

## Validação (Bean Validation)

| Anotação | Onde vai | O que faz |
|---|---|---|
| `@Valid` | No **parâmetro do controller** (nunca no tratador) | Dispara a validação do JSON recebido. Se falhar → `MethodArgumentNotValidException` → 400 |
| `@NotBlank` | No campo do DTO | Recusa vazio e só espaços |
| `@Size(min = 1, max = 40)` | No campo do DTO | Limita o tamanho do texto (vem na API de Atributos) |

## Configuração

| Anotação | Onde vai | O que faz | Exemplo no Orion |
|---|---|---|---|
| `@Configuration` | Na classe | "Esta classe tem configurações". O Spring lê quando a API sobe | `OpenApiConfig`, `SecurityConfig` |
| `@Bean` | No método | O objeto devolvido passa a ser gerenciado pelo Spring | `orionOpenApi()` |

## Swagger

| Anotação | O que faz |
|---|---|
| `@Tag(name = "Atributos")` | Agrupa as rotas na página do Swagger |
| `@Operation(summary = "...")` | Descreve uma rota no Swagger |

Só enfeitam a documentação. Não mudam o comportamento da API.
