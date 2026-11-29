# Arquitetura em camadas do back-end

Caminho de uma requisição pela API do Orion, da chegada até o banco e de volta. Serve de mapa de estudo e de guia para saber em qual pacote cada classe nova deve morar.

- **Fonte editável:** [arquitetura-em-camadas.drawio](arquitetura-em-camadas.drawio), no draw.io.
- **Imagem:** exportar do `.drawio` como `arquitetura-em-camadas.png` (Arquivo → Exportar como → PNG) e substituir quando o desenho mudar.

![Arquitetura em camadas do Orion](arquitetura-em-camadas.png)

## Exemplo: `GET /api/v1/atributos/5`

| Passo | Quem | O que acontece |
| --- | --- | --- |
| 1 | Cliente | O front (ou o Postman, ou o Swagger) envia a requisição |
| 2 | Tomcat + DispatcherServlet | Recebe em `/api/v1` e descobre qual controller atende `GET /atributos/{id}` |
| 3 | Filtro de segurança | Hoje libera tudo. Na S06, confere o JWT e descobre quem é o usuário |
| 4 | Controller | Lê o `id` da rota e chama `atributoService.buscar(5)` |
| 5 | Service | Pede o atributo ao repository e confere se ele é do usuário logado (RN01) |
| 6–7 | Repository + Hibernate | `findById(5)` vira um `SELECT` no PostgreSQL |
| 8 | Controller | Converte a entidade em DTO e devolve `200` com o JSON |
| 9 | Tratamento global de erros | Se o atributo não existir, o service lança `RecursoNaoEncontradoException` e o tratador responde `404` em Problem Details |

## Regra das camadas

Cada camada só conversa com a de baixo: controller → service → repository. O controller não acessa o repository direto, e o service não sabe nada de HTTP. Assim, uma regra de negócio fica num lugar só e pode ser testada sem subir a API (RNF09).

| Pacote | Responsabilidade |
| --- | --- |
| `controller/` | HTTP: rotas, status, validação do DTO |
| `service/` | Regras de negócio (RN) e exceções |
| `repository/` | Acesso ao banco |
| `domain/` | Entidades (`@Entity`) que espelham as tabelas |
| `dto/` | Formatos de entrada e saída da API |
| `exception/` | Exceções do Orion e o tratador global |
| `config/` | Configurações do framework (segurança, Swagger) |
