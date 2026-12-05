# Mercado × aula

O que se usa em projetos de empresa, comparado ao jeito que costuma aparecer em cursos e tutoriais.

| Assunto | Em cursos e tutoriais | No mercado (e no Orion) | Por quê |
|---|---|---|---|
| Pacote das entidades | `model/` | `domain/` | Vem do DDD. "Model" pode confundir com DTO. Os dois funcionam |
| Criar as tabelas | `ddl-auto: update` (o Hibernate cria sozinho) | Migrations do **Flyway** + `ddl-auto: validate` | Toda mudança do banco fica versionada e revisável. O `update` é arriscado em produção |
| Tratar erros | `try/catch` em cada controller | Um **tratador global** (`@RestControllerAdvice`) | O código de erro fica num lugar só, e todas as respostas saem no mesmo formato |
| Formato do erro | JSON inventado (`{"erro": "..."}`) | **Problem Details (RFC 9457)** | Padrão oficial; o front e outras ferramentas já sabem ler |
| Exceções próprias | Estendem `Exception` (checked) | Estendem `RuntimeException` (unchecked) | Não espalham `throws` pelo código. É o padrão do Spring |
| Ver erros | `System.out.println` / `e.printStackTrace()` | **Log** (SLF4J: `log.error(...)`) | Tem nível, data e classe, e aparece no painel do servidor em produção |
| Saúde da API | Controller próprio que responde "OK" | **Spring Boot Actuator** | É o padrão, e confere se o banco está no ar |
| Números com casas decimais | `double` | `BigDecimal` | `double` arredonda; dinheiro, horas e metas precisam ser exatos |
| Entidade | Todos os getters e setters, construtor público vazio | Construtor vazio `protected`, sem `setId` | Protege a entidade de ser criada ou alterada de forma errada |
| Documentação da API | Um documento escrito à mão | **Swagger** gerado do código | Não fica desatualizada |
| Login com JWT | Filtro escrito à mão com a biblioteca jjwt | **Resource server** do próprio Spring Security | Menos código próprio: o Spring já confere assinatura e validade, e é mantido pelo time do Spring |
| Senha no banco | MD5, SHA-1 ou até texto puro | **BCrypt** (ou Argon2) | MD5/SHA são rápidos demais: quem rouba o banco testa bilhões de senhas por segundo |
| Erro de login | "Usuário não encontrado" / "Senha errada" | Uma mensagem só: "E-mail ou senha inválidos." | Mensagens diferentes revelam quais e-mails têm conta |
| Chave do token | Escrita no código ou no `application.yml` | Variável de ambiente (`JWT_SECRET`) | Quem tem a chave fabrica tokens de qualquer usuário |
