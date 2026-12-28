# Roteiro

Estado do projeto e o que vem depois. O critério é registro honesto sobre o que falta, não lista de desejo.

## Concluído

- Ingestão idempotente, com a garantia na constraint única do banco
- Schema versionado com Flyway e `ddl-auto: validate`
- Endpoints de criação, busca por id e listagem paginada
- Validação de entrada com resposta em `ProblemDetail`
- Postgres local via Docker Compose na porta 5433
- Teste de concorrência com Testcontainers: 8 threads por evento, 20 rodadas, uma linha por evento
- Mensagens de validação traduzidas via `ValidationMessages.properties`
- Arquivos de teste do Initializr consolidados em um único teste
- Pipeline de CI no GitHub Actions rodando `./mvnw verify` com Testcontainers
- Importação de extrato CSV em `POST /api/v1/transacoes/importacao`, gravando na fonte interna
- Motor de matching em `POST /api/v1/conciliacoes`, com janela obrigatória e quatro tipos de divergência
- Leitura de execução de conciliação em `GET /api/v1/conciliacoes/{id}`
- Listagem paginada de execuções em `GET /api/v1/conciliacoes`
- Listagem da fonte interna em `GET /api/v1/transacoes-internas`, com tela própria no front
- Relatório agregado de divergências em `GET /api/v1/divergencias/resumo`, com tela própria no front
- Front Angular standalone em `web/`: conciliação, detalhe, transações e importação

## Fora de escopo

Autenticação, multiusuário, interface web. O projeto é um serviço de ingestão e conciliação, e adicionar camadas só para parecer maior reduziria a clareza do que ele faz.
