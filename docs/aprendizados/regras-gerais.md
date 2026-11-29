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
