# Regras gerais (checklists)

O que cada tipo de arquivo **sempre** precisa ter. Releia antes de começar um arquivo novo.

## Entidade
- [ ] Fica em `domain/` e começa com `package com.kalebe.orion.domain;`
- [ ] `@Entity` e `@Table(name = "nome_da_tabela")` (minúsculo, igual à migration) em cima da classe
- [ ] `id` do tipo **`Long`** (maiúsculo), com `@Id` e `@GeneratedValue(strategy = GenerationType.IDENTITY)`
- [ ] Campos `private`, em camelCase, cada um com seu `@Column` (`nullable` e `length` iguais à migration)
- [ ] Coluna opcional no banco (pode ser nula) → **sem** `nullable = false`
- [ ] Chave estrangeira → objeto com `@ManyToOne` + `@JoinColumn(name = "..._id")`, e não um `Long ..._id`
- [ ] Construtor **vazio `protected`** (para o JPA)
- [ ] Construtor **com parâmetros `public`**, **sem o `id`** (quem gera o id é o banco)
- [ ] Getters dos campos. **Sem `setId`**
- [ ] Imports de `jakarta.persistence`
- [ ] Conferir com `.\mvnw.cmd test`: se a entidade não bater com a tabela, o teste falha

## Migration
- [ ] Em `backend/src/main/resources/db/migration`
- [ ] Nome `V<número>__<descricao>.sql`, com **dois** sublinhados
- [ ] Copiar colunas, tamanhos e restrições do `docs/diagramas/modelo-de-dados.md`
- [ ] Depois que rodou: **nunca editar nem renomear**. Mudança = migration nova

## DTO
- [ ] Fica em `dto/`, é um `record`
- [ ] **Request:** sem `id`, com as anotações de validação de cada RN de formato, `message` em português
- [ ] Campo opcional → **sem** `@NotBlank`/`@NotNull` (o `@Pattern`, o `@Size` e o `@DecimalMin` aceitam `null`)
- [ ] **Response:** com `id`, sem dado sensível (nada de usuário ou senha), com `static ... de(Entidade e)`
- [ ] Nomes dos campos iguais ao JSON do `api.md` (camelCase)

## Repository
- [ ] Interface em `repository/`, `extends JpaRepository<Entidade, Long>`
- [ ] Toda busca de dado do usuário recebe o `Usuario` (RN01): `findByIdAndUsuario`, nunca só `findById`

## Service
- [ ] `@Service`, dependências `private final`, recebidas no construtor
- [ ] Busca de um item pelo id → `orElseThrow(() -> new RecursoNaoEncontradoException(...))` → 404
- [ ] Regra violada → `RegraNegocioException` com o RN → 409

## Método do tratador de erros
- [ ] `@ExceptionHandler(AExcecao.class)` em cima
- [ ] Parâmetro com o **mesmo tipo** da anotação: `(AExcecao e)` — tipo, espaço, nome
- [ ] `ProblemDetail.forStatusAndDetail(HttpStatus.STATUS_CERTO, detail)` — conferir o status no `api.md`
- [ ] `setTitle("Título curto")`, sem ponto final
- [ ] 409 → `setProperty("regra", e.getRegra())`
- [ ] 500 → `log.error(...)` e `detail` genérico, nunca `e.getMessage()`

## application.yml
- [ ] Blocos principais na coluna 1
- [ ] 2 espaços por nível, nunca Tab

## Código de regra de negócio
- [ ] Cita o ID da regra (`RN09`) no comentário ou na exceção
- [ ] Toda RN tem um teste com o ID no nome: `deveRecusarNomeDuplicado_RN09`

## Commit
- [ ] Uma branch por card (`feat/s05-api-atributos`)
- [ ] Conventional Commits em português: `feat(atributo): cria entidade Atributo`
- [ ] Compilar (`.\mvnw.cmd compile`) ou testar (`.\mvnw.cmd test`) antes de commitar
