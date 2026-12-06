# Segurança: cadastro, login e JWT

*S06 · 05/12/2026*

## 🧭 O fluxo completo em 5 passos (minha autoexplicação)

*Revisado em 06/12/2026, no passeio pelo código. Tente dizer de cabeça antes de ler.*

```
1. CADASTRO    POST /auth/cadastro {nome, email, senha}
               SecurityConfig: rota livre, passa
               AuthController: o JSON vira CadastroRequest e o @Valid confere o formato (400)
               AuthService:   e-mail repetido? (409) → BATE a senha no liquidificador (BCrypt)
                              → salva só o SUCO (hash) + caderno + divisória "Geral"
               ← 201 {id, nome, email}         (não loga sozinho, não devolve token)

2. LOGIN       POST /auth/login {email, senha}
               SecurityConfig: rota livre, passa
               AuthService:   BATE DE NOVO a senha digitada e COMPARA com o suco guardado
                              errou e-mail ou senha → 401 "E-mail ou senha inválidos."
               TokenService:  escreve o CRACHÁ (sub = meu id, exp = +24h) e CARIMBA com JWT_SECRET
               ← 200 {token, expiraEm}

3. USO         eu mando o crachá em toda requisição:  Authorization: Bearer <token>

4. PORTEIRO    SecurityConfig + JwtDecoder (rodam ANTES do controller, em TODA requisição):
               sem crachá, carimbo falso ou vencido → 401, e o controller nem roda

5. DE QUEM É   carimbo ok → o crachá fica na "gaveta" (SecurityContext)
               UsuarioLogado lê o sub (meu id) → o service busca só os MEUS atributos
               ← 200 [meus atributos]
```

| Arquivo | Papel | Comparação |
|---|---|---|
| `AuthController` | Porta de entrada do cadastro e do login. Não tem regra: recebe, delega, responde | Recepção |
| `AuthService` | `encode` no cadastro, `matches` no login | Liquidificador |
| `TokenService` + `JwtConfig` | Escreve o token e assina com a chave | Crachá e carimbo |
| `SecurityConfig` | Rotas livres × protegidas, confere o token, 401 | Porteiro |
| `UsuarioLogado` | Lê o `sub` do token: de quem é a requisição | Ler o nome no crachá |

**Por que trocar o `sub` no token não funciona?** A API não lembra dos tokens que gerou. Ela refaz o carimbo
em cima do conteúdo alterado e vê que não bate com a assinatura que veio. Sem a chave, ninguém carimba de novo → 401.

## Autenticação × autorização
- **Autenticação:** "quem é você?" → o login confere e-mail e senha.
- **Autorização:** "você pode fazer isso?" → cada requisição mostra o token, e o Spring decide se ela entra.

| Status | Quer dizer |
|---|---|
| **401 Unauthorized** | Não sei quem você é: falta o token, ele é inválido ou venceu, ou o login errou |
| **403 Forbidden** | Sei quem você é, mas você não pode isso. No Orion, recurso de outro usuário responde **404**, nem 403 (RN01) |

## Senha com hash BCrypt (RN05)
A senha **nunca** é guardada. O banco guarda só o **hash**: um texto embaralhado que não dá para desfazer.

```
senha1234  →  $2a$10$N9qo8uLOickgx2ZMRZoMye... (60 caracteres)
```

- No login, o BCrypt **refaz** a conta com a senha digitada e compara: `passwordEncoder.matches(senhaDigitada, hashDoBanco)`.

> **Minha forma de lembrar (o liquidificador):** a senha é o morango, o hash é o suco.
> Do suco, o invasor não descobre que era morango. Mas, com o morango na mão, o sistema bate de novo e vê se dá o mesmo suco.
> `encode` = bater e guardar o suco (cadastro). `matches` = bater de novo e comparar (login).
- Cada hash tem um **sal** aleatório: duas pessoas com a mesma senha ficam com hashes diferentes.
- O BCrypt é **lento de propósito** (~100 ms). Para quem tenta adivinhar senhas, isso vira anos.
- Só considera os primeiros 72 bytes, por isso a senha do Orion tem no máximo 72 caracteres.

## JWT (JSON Web Token)
Um texto com **três partes separadas por ponto**: `cabeçalho.dados.assinatura`.

```
eyJhbGciOiJIUzI1NiJ9 . eyJzdWIiOiI3IiwiZXhwIjoxNzY1MDY... . 3yX8k2...
   cabeçalho (HS256)     dados (claims): quem é, até quando   assinatura
```

| Claim | No Orion |
|---|---|
| `sub` (subject) | O **id** do usuário. É por ele que o `UsuarioLogado` sabe de quem são os dados |
| `exp` (expiration) | Quando vence: 24 horas depois do login (RN06) |
| `iat` (issued at) | Quando foi criado |
| `iss` (issuer) | Quem criou: `orion` |
| `email` | Claim própria do Orion |

- Os dados **não são secretos**: qualquer um decodifica (é só Base64). Nunca coloque senha no token.
- O que protege é a **assinatura**: feita com a chave secreta (`JWT_SECRET`). Se alguém mudar o `sub` para virar outro usuário, a assinatura não bate e o Spring recusa (401).
- Quem tem a chave consegue fabricar tokens, por isso ela fica só em variável de ambiente.

## JwtEncoder × JwtDecoder (o carimbo e o conferidor)

Os dois são criados no `JwtConfig` com **a mesma chave** (`JWT_SECRET`), por isso a assinatura se chama HS256.

| | JwtEncoder | JwtDecoder |
|---|---|---|
| Faz o quê | **Fabrica e carimba** o token (escreve as claims e assina) | **Confere o carimbo** e a validade (`exp`) |
| Quando roda | Uma vez, no **login** | Em **toda** requisição protegida |
| Quem usa | `TokenService.gerar(...)` | O porteiro (`SecurityConfig`, no `.oauth2ResourceServer(...jwt...)`) |
| Comparação | Fazer o crachá e carimbar | O porteiro olhando se o carimbo é verdadeiro e se o crachá não venceu |
| Se der errado | — | Assinatura não bate ou venceu → 401 |

```java
// JwtConfig: os dois com a mesma chave
@Bean JwtEncoder jwtEncoder() { return new NimbusJwtEncoder(new ImmutableSecret<>(chave)); }
@Bean JwtDecoder jwtDecoder() { return NimbusJwtDecoder.withSecretKey(chave).macAlgorithm(MacAlgorithm.HS256).build(); }
```

"Encode" = codificar (montar o token). "Decode" = decodificar (abrir e conferir o token).

## Sem sessão (stateless)
O servidor **não guarda** quem está logado. Cada requisição traz o próprio token no header:

```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

Vantagem: qualquer cópia da API consegue conferir o token sozinha (escala fácil, RNF06), e o front (React) e um app futuro usam o mesmo login.
Logout (RN07): o front só apaga o token. Ele continua válido até vencer, por isso a validade é curta (24h).

## O caminho de uma requisição com token
O **SecurityFilterChain** roda **antes** do controller, como um porteiro:

1. Rota pública (`/auth/login`, `/auth/cadastro`, `/health`, Swagger)? Passa direto.
2. Senão, procura o header `Authorization: Bearer ...`. Não tem → **401**.
3. O **JwtDecoder** confere a assinatura e o `exp`. Inválido ou vencido → **401**.
4. Válido: o Spring guarda o token no **SecurityContext** e chama o controller.
5. O controller pede `usuarioLogado.atual()`, que lê o `sub` do token e busca o usuário no banco.

O 401 desse porteiro não passa pelo `TratadorGlobalDeErros` (ele só vê erros dos controllers),
por isso o `SecurityConfig` monta o próprio JSON de erro (`responder401`).

## Mensagem de erro genérica (RN06)
Senha errada e e-mail sem conta respondem **a mesma coisa**: "E-mail ou senha inválidos."
Se a mensagem fosse diferente, qualquer um descobriria quais e-mails têm conta (enumeração de usuários).
O `AuthService` vai além: roda o BCrypt mesmo quando o e-mail não existe, para o **tempo** de resposta também ser igual.

## CORS
O navegador bloqueia um site de chamar uma API de **outro endereço**, a não ser que a API permita.
O front (`localhost:5173`, depois o domínio do Cloudflare) é outro endereço, então a API libera só esses (`orion.cors.origens`).
CORS é regra do **navegador**: Postman e Swagger não são afetados.

**Em entrevista, saiba os 4 pontos:** (1) é regra do navegador, que só deixa um site chamar API de outro endereço se ela autorizar;
(2) existe para um site malicioso não usar o seu navegador logado para chamar APIs no seu nome;
(3) sintoma clássico: funciona no Postman e dá erro de CORS no console do navegador;
(4) resolve no back-end liberando só os endereços do front, nunca `*` em produção.

## CSRF desligado
O CSRF é um ataque que usa o **cookie** de sessão do navegador. A API não usa cookie (usa o token no header), então a proteção é desligada.

## Segredos em variável de ambiente
A chave do JWT (`JWT_SECRET`) fica no `backend/.env` (fora do Git) e, em produção, no painel do Railway.
O `.env.example` só mostra o nome da variável, sem o valor.
