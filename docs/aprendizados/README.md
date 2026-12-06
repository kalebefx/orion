# Aprendizados — Projeto Orion

Caderno de estudo para reler no dia a dia. Cada arquivo é uma categoria.
Conforme o projeto avança, entram arquivos novos (ex.: `seguranca-jwt.md` na S06, `react.md` na S10).

## 🔁 Estudar mais

- Tratamento de erros e exceções personalizadas
- DTO: Request × Response e onde fica cada validação
- Testes com Mockito (mock, `when`, `verify`) e `@WebMvcTest`

## Arquivos

| Arquivo | O que tem |
|---|---|
| [glossario.md](glossario.md) | Nomes importantes (JWT, BCrypt, token, hash, claim...) em uma linha cada |
| [assuntos-estudados.md](assuntos-estudados.md) | Linha do tempo: o que foi estudado em cada dia e sprint |
| [java-basico.md](java-basico.md) | A linguagem: Strings, listas, lambda, construtor, herança, `protected`, `Long` × `long`, `BigDecimal`, `record` |
| [seguranca-jwt.md](seguranca-jwt.md) | Cadastro, login, BCrypt, JWT, 401 × 403, CORS e o caminho de uma requisição com token |
| [java-excecoes.md](java-excecoes.md) | Exceções: o que são, checked × unchecked, exceção personalizada |
| [spring-boot.md](spring-boot.md) | Conceitos do Spring: camadas, caminho da requisição, Swagger, tratamento de erros, log, `/health`, entidade, repository, service, DTO, `application.yml` |
| [banco-de-dados.md](banco-de-dados.md) | PostgreSQL, SQL das tabelas e migrations do Flyway |
| [anotacoes.md](anotacoes.md) | Tabela das anotações menos óbvias que já usamos (`@ManyToOne`, `@JdbcTypeCode`...) |
| [regras-gerais.md](regras-gerais.md) | Checklists: o que toda entidade, migration e tratador precisam ter |
| [erros-que-cometi.md](erros-que-cometi.md) | Os erros que cometi codando e a forma certa |
| [mercado-x-aula.md](mercado-x-aula.md) | O que se usa em empresa × o que aparece em curso, e por quê |
| [ferramentas.md](ferramentas.md) | Maven, Git, Swagger, leitura de erros e do `api.md` |

## Como usar

- **Antes de codar:** releia `regras-gerais.md` do assunto (ex.: o checklist da entidade).
- **Depois de uma revisão:** confira se o erro entrou em `erros-que-cometi.md`, e releia esse arquivo de vez em quando.
- **Para revisar um 🔁:** leia as seções do assunto, feche o arquivo e tente explicar ou escrever de cabeça.
