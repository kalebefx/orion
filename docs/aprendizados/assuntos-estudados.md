# Assuntos estudados

Linha do tempo do que já foi estudado. Cada assunto aponta para o arquivo onde está a explicação.

## Antes da S05 — console de estudo

- Strings, listas, lambda e laços → [java-basico.md](java-basico.md)

## S05 · 29/11/2026 — Swagger, tratamento global de erros e `/health`

| Assunto | Em uma linha | Onde |
|---|---|---|
| Swagger (springdoc-openapi) | Ferramenta que gera a documentação das rotas a partir do código, usada pelo front e pelo Postman | [spring-boot.md](spring-boot.md#openapi-e-swagger) |
| Arquitetura em camadas | Controller → Service → Repository, cada um com uma responsabilidade | [spring-boot.md](spring-boot.md#arquitetura-em-camadas) |
| Exceções | Como o Java avisa que algo deu errado, e como criar as nossas | [java-excecoes.md](java-excecoes.md) |
| Tratamento global de erros 🔁 | Uma classe que intercepta as exceções e devolve o erro em JSON | [spring-boot.md](spring-boot.md#tratamento-global-de-erros) |
| Problem Details e status HTTP | O formato padrão do JSON de erro e o que cada número significa | [spring-boot.md](spring-boot.md#problem-details-rfc-9457) |
| Log (SLF4J) | Onde o erro real aparece para o dev | [spring-boot.md](spring-boot.md#log-slf4j) |
| `/health` com Actuator | A "porta" que diz se a API está viva | [spring-boot.md](spring-boot.md#health-check-health-e-actuator) |

## S05 · 29/11/2026 — API de Atributos (em andamento)

| Assunto | Em uma linha | Onde |
|---|---|---|
| Migration (Flyway) | Arquivo SQL versionado que cria as tabelas | [banco-de-dados.md](banco-de-dados.md#migration-flyway) |
| Entidade JPA | Classe Java que espelha uma tabela | [spring-boot.md](spring-boot.md#entidade-jpa) |
| Modificadores de acesso (`protected`) | Quem pode usar cada construtor ou método | [java-basico.md](java-basico.md#modificadores-de-acesso-public-protected-private) |
| `Long` × `long`, `String` × `char`, `BigDecimal` | Escolher o tipo certo para cada campo | [java-basico.md](java-basico.md#tipos-primitivos-e-classes) |

## S05 · 01–03/12/2026 — API de Atributos (continuação)

| Assunto | Em uma linha | Onde |
|---|---|---|
| O caminho de uma requisição | Controller → Service → Repository, e a volta em JSON | [spring-boot.md](spring-boot.md#o-caminho-de-uma-requisição) |
| Repository e consulta pelo nome do método | O Spring monta o SQL a partir de `findByIdAndUsuario` | [spring-boot.md](spring-boot.md#repository-spring-data-jpa) |
| Service e injeção de dependência | Regras no service. As dependências chegam pelo construtor | [spring-boot.md](spring-boot.md#service-e-injeção-de-dependência) |
| Usuário de desenvolvimento | `CommandLineRunner` + `@Profile("dev")` até o JWT | [spring-boot.md](spring-boot.md#usuário-de-desenvolvimento-temporário-até-a-s06) |
| DTO 🔁 | Formato do JSON de entrada (Request) e de saída (Response), separado da entidade | [spring-boot.md](spring-boot.md#dto-data-transfer-object) |
| `record` | Classe imutável de uma linha, usada nos DTOs | [java-basico.md](java-basico.md#record) |
| Bean Validation | Anotações que validam o DTO antes do controller e respondem 400 | [anotacoes.md](anotacoes.md#validação-bean-validation) |
| Controller e `ResponseEntity` | Rotas, 201 com `Location`, 204 sem corpo | [spring-boot.md](spring-boot.md#controller) |
| `@Transactional` e dirty checking | Tudo ou nada no banco. Alterou o objeto, o Hibernate grava | [spring-boot.md](spring-boot.md#transactional) |
| Testes com Mockito e `@WebMvcTest` 🔁 | Testar regra e HTTP sem banco, usando objetos falsos | [spring-boot.md](spring-boot.md#testes-do-back-end) |

## S05 · 05/12/2026 — Teste da API de Atributos

| Assunto | Em uma linha | Onde |
|---|---|---|
| Postman | Testar as rotas com uma coleção de requisições prontas | [ferramentas.md](ferramentas.md#postman-testar-a-api-com-uma-coleção) |

## S06 · 05/12/2026 — Cadastro e login com Spring Security + JWT

| Assunto | Em uma linha | Onde |
|---|---|---|
| Autenticação × autorização, 401 × 403 | "Quem é você" × "você pode isso" | [seguranca-jwt.md](seguranca-jwt.md#autenticação--autorização) |
| Hash de senha com BCrypt | O banco guarda só um hash irreversível, com sal e lento de propósito | [seguranca-jwt.md](seguranca-jwt.md#senha-com-hash-bcrypt-rn05) |
| JWT | Token assinado com quem é o usuário (`sub`) e até quando vale (`exp`) | [seguranca-jwt.md](seguranca-jwt.md#jwt-json-web-token) |
| SecurityFilterChain | O "porteiro" que confere o token antes do controller | [seguranca-jwt.md](seguranca-jwt.md#o-caminho-de-uma-requisição-com-token) |
| CORS | O navegador só deixa o front chamar a API se ela permitir | [seguranca-jwt.md](seguranca-jwt.md#cors) |

## S06 · 06/12/2026 — Passeio pelo código do login

| Assunto | Em uma linha | Onde |
|---|---|---|
| O fluxo completo em 5 passos | Cadastro → login → crachá → porteiro → de quem é | [seguranca-jwt.md](seguranca-jwt.md#-o-fluxo-completo-em-5-passos-minha-autoexplicação) |
| Glossário de segurança | JWT, BCrypt, token, hash, claim, Bearer... em uma linha cada | [glossario.md](glossario.md) |
| CORS em entrevista | O que é, por que existe, "funciona no Postman e falha no navegador", como resolver | [seguranca-jwt.md](seguranca-jwt.md#cors) |

## S06 · 08/12/2026 — HabitoService

| Assunto | Em uma linha | Onde |
|---|---|---|
| 404 × 409 | 404: não existe ou é de outro usuário (RN01). 409: é seu, mas quebra uma regra | [spring-boot.md](spring-boot.md#códigos-de-status-http) |
| Receita do service | Buscar → validar → alterar → salvar/devolver | [spring-boot.md](spring-boot.md#service-e-injeção-de-dependência) |
| Converter ids em entidades | `Set` vazio → `for` que busca cada id do usuário (404 se faltar) → devolver | [erros-que-cometi.md](erros-que-cometi.md#s06--08122026--habitoservice) |
| Dois repositórios no construtor | O service pede o que precisa e o Spring entrega os dois | [spring-boot.md](spring-boot.md#service-e-injeção-de-dependência) |
| `save` só no novo | Objeto vindo do banco é salvo pelo dirty checking | [spring-boot.md](spring-boot.md#transactional) |
| `boolean` × `Boolean` | Primitivo: só true/false. Objeto: aceita `null` = "sem filtro" | [java-basico.md](java-basico.md#tipos-primitivos-e-classes) |
| Ler erro do compilador | `[linha,coluna]`, `symbol` e `location`. Use `clean compile` para ter certeza | [ferramentas.md](ferramentas.md) |

## S07 · 17/12/2026 — API de Perfil

| Assunto | Em uma linha | Onde |
|---|---|---|
| enum | Tipo com lista fechada de valores. No banco, `@Enumerated(EnumType.STRING)` | [java-basico.md](java-basico.md#enum) |
