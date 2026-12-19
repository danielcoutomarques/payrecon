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

## Próximo


**Importação de extrato.** Leitura de CSV ou OFX para alimentar a fonte interna. Precisa de decisão sobre formato de arquivo e sobre o que fazer com linha inválida no meio do lote.

**Motor de matching.** Comparação entre a transação do provedor e a da fonte interna usando `(provedor, id_externo)`, registrando o que foi conciliado e o que divergiu em `execucao_conciliacao`.

**Relatório de divergências.** Endpoint que devolve, por execução, o que ficou sem par de cada lado.

## Fora de escopo

Autenticação, multiusuário, interface web. O projeto é um serviço de ingestão e conciliação, e adicionar camadas só para parecer maior reduziria a clareza do que ele faz.
