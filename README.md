# Orion

O Orion organiza a semana pelos atributos que você quer evoluir, como Saúde, Inteligência e Social. Você liga hábitos e hobbies a cada atributo, planeja a semana em blocos de tempo e vê quanto tempo dedicou a cada um.

![Tela Minha Semana: grade de segunda a domingo com blocos de tempo coloridos por atributo](docs/imagens/minha-semana.png)

*Protótipo da tela Minha Semana. O front-end em React começa depois que a API estiver no ar.*

## Situação

**Back-end em andamento.** 7 de 17 sprints concluídas, com a versão 1.0.0 prevista para 08/03/2027.

| Parte | Situação |
| --- | --- |
| Cadastro e login com JWT | Pronto |
| Atributos, hábitos e hobbies | Pronto |
| Perfil e preferências | Pronto |
| Blocos de tempo da semana | Próxima sprint |
| Estatísticas, caderno de notas e deploy da API | Sprint 9 |
| Front-end em React | Sprints 10 a 14 |

## O que vale olhar no código

- **Cada regra de negócio tem um número.** São 37 ([RN01 a RN37](docs/regras-de-negocio.md)), escritas antes do código. O número aparece no nome do teste, como `deveRecusarTokenVencido_RN07`, e na resposta da API quando a regra é violada:

  ```json
  {
    "title": "Regra de negócio violada",
    "status": 409,
    "detail": "Hobby desativado não pode originar hábitos.",
    "regra": "RN15"
  }
  ```

- **Cada pessoa só vê os próprios dados.** Pedir algo de outro usuário responde 404, como se não existisse. O [`IsolamentoIntegracaoTest`](backend/src/test/java/com/kalebe/orion/IsolamentoIntegracaoTest.java) prova isso no banco.
- **O banco só muda por migration.** O Flyway cria as tabelas, e o Hibernate apenas confere.
- **114 testes**, de unidade e de integração, com PostgreSQL de verdade.

## Stack

- **Em uso:** Java 21, Spring Boot 4.2, Spring Security com JWT, JPA, PostgreSQL 17, Flyway, JUnit 5, Mockito e Swagger
- **Planejado:** React, Vite e TypeScript no front-end, GitHub Actions, Railway e Cloudflare Pages

## Como rodar

Você precisa do JDK 21 e do PostgreSQL 17.

1. Crie os dois bancos:

   ```sql
   CREATE DATABASE orion;
   CREATE DATABASE orion_test;
   ```

2. Copie `backend/.env.example` para `backend/.env` e preencha `DB_PASSWORD` e `JWT_SECRET` (pelo menos 32 caracteres).

3. Rode os testes e suba a API. No Windows, troque `./mvnw` por `.\mvnw.cmd`.

   ```bash
   cd backend
   ./mvnw verify
   ./mvnw spring-boot:run
   ```

4. Abra o Swagger em `http://localhost:8080/api/v1/swagger-ui.html`. Faça o cadastro e o login, e cole o token no botão **Authorize**.

Quem prefere o Postman encontra a coleção em [`docs/postman/`](docs/postman/). Os protótipos das telas ficam em [`prototipos/`](prototipos/) e abrem direto no navegador.

## Documentação

| Documento | Conteúdo |
| --- | --- |
| [Documentação inicial](docs/documentacao-inicial.md) | Visão geral e escopo |
| [Requisitos](docs/requisitos.md) | O que o sistema faz, com prioridade e sprint |
| [Regras de negócio](docs/regras-de-negocio.md) | Comportamento detalhado |
| [Contrato da API](docs/api.md) | Endpoints REST |
| [Diagramas](docs/diagramas/) | Fluxo, classes, camadas e modelo de dados |
| [Cronograma](docs/cronograma.md) | Sprints até a versão 1.0.0 |
| [Processo](docs/processo.md) | Scrum, Git e testes |
| [Tech stack](docs/tech-stack.md) | Ferramentas e o motivo de cada uma |
| [Aprendizados](docs/aprendizados/) | Meu caderno de estudo do projeto |

---

Projeto de portfólio do Acelera Hub. Começou como um console em Java, guardado na tag [`console-estudo`](https://github.com/kalebefx/orion/tree/console-estudo).
