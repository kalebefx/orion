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

## Entidades: relação um para um

| Anotação | Onde vai | O que faz | Exemplo no Orion |
|---|---|---|---|
| `@OneToOne` + `@JoinColumn(unique = true)` | No campo do "dono" | "Um para um": um caderno para um usuário | `Caderno.usuario` |

## Segurança e injeção

| Anotação | Onde vai | O que faz | Exemplo no Orion |
|---|---|---|---|
| `@Autowired` | Num dos construtores | Com **dois** construtores, diz ao Spring qual usar. Com um só, não precisa | `TokenService` |
| `@Value("${orion.jwt.segredo}")` | No parâmetro do construtor | Lê um valor do `application.yml` (que pode vir do `.env`) | `JwtConfig` |
| `@ResponseStatus(HttpStatus.CREATED)` | No método do controller | Muda o status de sucesso (201 em vez de 200) sem precisar de `ResponseEntity` | `AuthController.cadastrar` |
| `@Email` | No campo do DTO | Recusa texto que não é e-mail | `CadastroRequest.email` |

## Tratamento de erros

| Anotação | Onde vai | O que faz | Exemplo no Orion |
|---|---|---|---|
| `@RestControllerAdvice` | Na classe | "Plantão de erros" de todos os controllers. A resposta vira JSON | `TratadorGlobalDeErros` |
| `@ExceptionHandler(X.class)` | No método | "Este método trata a exceção X". O Spring entrega a exceção no parâmetro | Os 4 métodos do tratador |

## Validação (Bean Validation)

| Anotação | Onde vai | O que faz | Exemplo no Orion |
|---|---|---|---|
| `@Valid` | No **parâmetro do controller** (nunca no tratador) | Dispara a validação do JSON recebido. Se falhar → `MethodArgumentNotValidException` → 400 | `AtributoController` (próximo passo) |
| `@NotBlank` | No campo do DTO | Recusa vazio e só espaços | `AtributoRequest.nome` |
| `@Size(max = 40)` | No campo do DTO | Limita o tamanho do texto | `AtributoRequest.nome` |
| `@Pattern(regexp = "^#[0-9A-Fa-f]{6}$")` | No campo do DTO | O texto precisa casar com a regex. **Aceita `null`**, então serve para campo opcional | `AtributoRequest.cor` |
| `@DecimalMin("0")` / `@DecimalMax("168")` | Em número (`BigDecimal`) do DTO | Valor mínimo e máximo. Também aceitam `null` | `AtributoRequest.metaHorasSemanais` |

Toda anotação de validação aceita `message = "..."`: escreva em português, porque a mensagem chega ao front.

## Camadas e Spring

| Anotação | Onde vai | O que faz | Exemplo no Orion |
|---|---|---|---|
| `@Service` | Na classe | "Esta classe tem regras de negócio". O Spring cria e injeta onde for pedido | `AtributoService` |
| `@Component` | Na classe | O mesmo, para classe que não é controller, service nem repository | `UsuarioDevSeed` |
| `@Profile("dev")` | Na classe | Só cria a classe quando o profile `dev` está ativo | `UsuarioDevSeed` |
| `@RequestBody` | No parâmetro do controller | Converte o JSON do corpo no DTO | `criar(@Valid @RequestBody AtributoRequest r)` |
| `@RequestMapping("/atributos")` | Na classe do controller | Prefixo de todas as rotas da classe | `AtributoController` |
| `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping` | No método | Liga o método a um verbo HTTP (e a um caminho, se tiver) | `@DeleteMapping("/{id}")` |
| `@PathVariable` | No parâmetro | Pega o pedaço `{id}` da URL | `excluir(@PathVariable Long id)` |
| `@Transactional` | Na classe ou no método do service | Uma operação só no banco: tudo ou nada | `AtributoService` |
| `@AssertTrue` | Num método `isAlgo()` do DTO | Valida uma regra que não tem anotação pronta: `false` → 400 | `AtributoRequest.isMetaEmPassosDeMeiaHora()` (RN11) |

## Testes

| Anotação | Onde vai | O que faz |
|---|---|---|
| `@Test` | No método | "Isto é um teste" (JUnit 5) |
| `@ExtendWith(MockitoExtension.class)` | Na classe | Liga o Mockito no teste de unidade |
| `@Mock` / `@InjectMocks` | Nos campos | Cria o falso / cria a classe real recebendo os falsos |
| `@WebMvcTest(X.class)` | Na classe | Sobe só a camada web do controller X, sem banco |
| `@MockitoBean` | No campo | Troca um bean do Spring por um mock no `@WebMvcTest` |
| `@SpringBootTest` + `@AutoConfigureMockMvc` | Na classe | Sobe a API **inteira** (com banco) e deixa chamar as rotas: teste de integração |
| `@ActiveProfiles("test")` | Na classe | Usa o `application-test.yml` (banco `orion_test`) |

## Configuração

| Anotação | Onde vai | O que faz | Exemplo no Orion |
|---|---|---|---|
| `@Configuration` | Na classe | "Esta classe tem configurações". O Spring lê quando a API sobe | `OpenApiConfig`, `SecurityConfig` |
| `@Bean` | No método | O objeto devolvido passa a ser gerenciado pelo Spring | `orionOpenApi()`, `passwordEncoder()` (BCrypt), `jwtEncoder()` e `jwtDecoder()` no `JwtConfig` |

## Swagger

| Anotação | O que faz |
|---|---|
| `@Tag(name = "Atributos")` | Agrupa as rotas na página do Swagger |
| `@Operation(summary = "...")` | Descreve uma rota no Swagger |

Só enfeitam a documentação. Não mudam o comportamento da API.
