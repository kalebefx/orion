# Glossário

Nomes importantes que aparecem no projeto, em uma ou duas linhas. Para a explicação completa, siga o link.

## Segurança e login (S06)

| Nome | O que é | No Orion |
|---|---|---|
| **Autenticação** | Descobrir **quem** é a pessoa (login) | `POST /auth/login` |
| **Autorização** | Decidir se a pessoa **pode** fazer algo | `SecurityConfig` deixa ou não a requisição entrar |
| **Hash** | Texto embaralhado gerado a partir da senha. Não dá para desfazer | O banco guarda o hash, nunca a senha |
| **BCrypt** | O algoritmo de hash de senha. Lento de propósito e com sal | `SenhaConfig` cria o `PasswordEncoder` |
| **Sal (salt)** | Pedaço aleatório misturado à senha antes do hash. Senhas iguais viram hashes diferentes | Vem dentro do próprio hash do BCrypt (`$2a$10$...`) |
| **PasswordEncoder** | A peça do Spring que faz o hash (`encode`) e confere a senha (`matches`) | Usado no `AuthService` |
| **Token** | Um "crachá" que a API entrega no login e a pessoa mostra em cada requisição | O `token` da resposta do login |
| **JWT** (JSON Web Token) | O formato do token: `cabeçalho.dados.assinatura` | Gerado no `TokenService` |
| **Claim** | Cada informação dentro do JWT | `sub`, `exp`, `iat`, `iss`, `email` |
| **`sub`** (subject) | De **quem** é o token | O id do usuário |
| **`exp`** (expiration) | **Até quando** o token vale | 24 horas depois do login (RN06) |
| **Assinatura** | A 3ª parte do JWT. Prova que ninguém alterou os dados | Feita com a chave `JWT_SECRET` |
| **HS256** | O tipo de assinatura: a mesma chave secreta assina e confere | `JwtConfig` |
| **`JWT_SECRET`** | A chave secreta do token. Quem tem, fabrica tokens | Só no `.env` e no Railway, nunca no Git |
| **JwtEncoder** | Fabrica e assina o token | Usado no `TokenService` |
| **JwtDecoder** | Confere a assinatura e a validade do token | Usado pelo Spring a cada requisição |
| **Bearer** | A palavra que vem antes do token no header: "portador deste crachá" | `Authorization: Bearer eyJ...` |
| **Header `Authorization`** | O campo da requisição onde o token vai | O Swagger (Authorize) e o Postman mandam sozinhos |
| **Stateless** (sem estado) | O servidor não guarda quem está logado. Cada requisição traz o token | `SessionCreationPolicy.STATELESS` |
| **Spring Security** | A parte do Spring que cuida de login e de proteção das rotas | Dependência `spring-boot-starter-security` |
| **SecurityFilterChain** | O "porteiro": filtros que rodam **antes** do controller | Definido no `SecurityConfig` |
| **Resource server** | O modo do Spring Security que protege a API conferindo tokens | `.oauth2ResourceServer(...)` no `SecurityConfig` |
| **SecurityContext** | Onde o Spring guarda quem é o usuário da requisição atual | Lido pelo `UsuarioLogado` |
| **401 Unauthorized** | "Não sei quem você é" (sem token, token inválido, login errado) | Rotas protegidas sem token |
| **403 Forbidden** | "Sei quem você é, mas você não pode" | No Orion, recurso de outro usuário responde 404 (RN01) |
| **CORS** | Regra do navegador: um site só chama uma API de outro endereço se ela permitir | `corsConfigurationSource` no `SecurityConfig` |
| **CSRF** | Ataque que usa o cookie de sessão. Desligado porque a API não usa cookie | `.csrf(csrf -> csrf.disable())` |
| **Enumeração de usuários** | Descobrir quais e-mails têm conta pelas respostas diferentes do login | Evitada com a mensagem única "E-mail ou senha inválidos." |

Explicação completa: [seguranca-jwt.md](seguranca-jwt.md).
