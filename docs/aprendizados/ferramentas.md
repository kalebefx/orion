# Ferramentas e hábitos

*S05 · 29/11/2026*

## Maven: comandos (rodar dentro de `backend/`)

| Comando | Faz |
|---|---|
| `.\mvnw.cmd compile` | Compila. Mostra erros de digitação e de tipo |
| `.\mvnw.cmd clean compile` | Apaga a `target/` e compila **tudo** do zero. Use quando quiser ter certeza: o `compile` sozinho às vezes acha que nada mudou e diz OK com erro no código (aconteceu em 08/12) |
| `.\mvnw.cmd test` | Compila e roda os testes. Também confere se as entidades batem com o banco |
| `.\mvnw.cmd spring-boot:run` | Sobe a API em `http://localhost:8080/api/v1` |

- **Compilar não reinicia a API.** Para ver uma mudança no navegador: Ctrl+C e `spring-boot:run` de novo.
- **Compilar não é o mesmo que estar certo.** Trocar `NOT_FOUND` por `CONFLICT` compila, mas responde o status errado. Quem pega são os testes.
- **Dependências:** no Maven não existe "comando de instalar". Declara-se o `<dependency>` no `pom.xml`, e ele baixa na próxima build (o equivalente ao `npm install` do Node).

## Como ler um erro de compilação do Maven
Procure as linhas `[ERROR]` com o caminho de um arquivo `.java`. O resto (Help, `-e`, `-X`) é rodapé.

```
[ERROR] /C:/.../TratadorGlobalDeErros.java:[28,56] <identifier> expected
        └──────── arquivo ────────────────┘ └linha,coluna┘ └─ o que o Java esperava ─┘
```

| Mensagem | Quer dizer |
|---|---|
| `<identifier> expected` | Esperava um nome (de variável, método ou classe) |
| `';' expected` / `'(' expected` | Esperava um ponto e vírgula / um parêntese |
| `annotation interface not applicable to this kind of declaration` | A anotação está num lugar onde não pode ficar |
| `annotation values must be of the form 'name=value'` | Faltou o nome de um valor da anotação |
| `cannot find symbol` + `symbol: method x(...)` | Não achou esse nome. Quase sempre é nome digitado errado ou método chamado no objeto errado |
| `location: variable habitoRepository` | **Onde** ele procurou. Se o método é do objeto (`habito.setAtivo`) e ele procurou no repositório, a chamada está no lugar errado |
| `Schema validation: wrong column type ... in column [x]` | A entidade não bate com a tabela (aparece no `test` ou ao subir a API) |

**Um erro de digitação pode gerar vários em cascata.** Corrija sempre o **primeiro** e compile de novo.

## Git: o fluxo de um card

```powershell
git checkout -b feat/s05-api-atributos      # 1. branch do card
git add <arquivos>                          # 2. escolher o que vai no commit
git commit -m "feat(atributo): ..."         # 3. commit (Conventional Commits)
git push -u origin feat/s05-api-atributos   # 4. primeiro push da branch (depois: só git push)
```

5. No GitHub: **Pull Request** para a `main` → **Squash and merge** → apagar a branch.
6. No PC: `git checkout main` e `git pull`.

O código mora na **pasta** do projeto, não no editor. Claude Code, VS Code e Explorador abrem os mesmos arquivos.

## Postman: testar a API com uma coleção
*S05 · 05/12/2026*

O Postman manda requisições para a API e mostra a resposta. Uma **coleção** é uma pasta de requisições prontas,
salva no repositório (`docs/postman/orion.postman_collection.json`), para qualquer pessoa testar do mesmo jeito.

1. Subir a API (`.\mvnw.cmd spring-boot:run`).
2. Postman → **Import** → escolher o arquivo da coleção.
3. Clicar na requisição → **Send** → conferir o **status** (ex.: `201 Created`, `409 Conflict`) e o **Body**.

- `{{baseUrl}}` é uma **variável** da coleção (`http://localhost:8080/api/v1`): troca o endereço num lugar só.
- Um **script** na requisição pode guardar um valor da resposta para as próximas (o `id` do atributo criado vai para `{{atributoId}}`).
- Testar também os **erros** (400, 404, 409), não só o caminho feliz.

| Postman | Swagger |
|---|---|
| Programa à parte; coleção salva e versionada no Git | Página dentro da própria API |
| Bom para repetir uma sequência de testes | Bom para explorar e conhecer as rotas |

## Testar o tratador de erros no Swagger
O tratador não é rota, então não aparece no Swagger. Para testar, cria-se um **controller temporário** com uma rota
que lança cada exceção. No Swagger: clicar na rota → **Try it out** → **Execute** → ver o *Response body*.
Depois do teste, o controller é **apagado** e nunca entra num commit.

## Como ler o api.md e codar junto
O `api.md` é o pedido do cliente, e o código é o prato. Antes de escrever uma classe, ache a linha do documento que ela atende.
Abra os dois lado a lado (botão direito na aba → Split Right).

| Para saber... | Abra |
|---|---|
| As rotas e os erros | `docs/api.md` |
| Os campos de cada classe | `docs/diagramas/diagrama-de-classes.md` |
| As colunas e restrições do banco | `docs/diagramas/modelo-de-dados.md` |
| Uma regra pelo ID (`RN09`) | `docs/regras-de-negocio.md` |

As regras de negócio não precisam ser decoradas: os testes são a memória do sistema.
