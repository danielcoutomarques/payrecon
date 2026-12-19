# PayRecon

Serviço de conciliação de pagamentos: ingere transações de múltiplos provedores de forma idempotente e serve de base para comparar fontes e expor divergências.

## O problema

Provedores de pagamento reenviam webhook. Filas entregam a mesma mensagem mais de uma vez. Um retry de rede chega duas vezes ao mesmo endpoint. Se a ingestão não for idempotente, o extrato interno passa a ter transações duplicadas, e conciliar um extrato contaminado é pior do que não conciliar.

A garantia aqui não está no código: está na constraint `unique (provedor, id_externo)` da tabela, com `on conflict do nothing` no insert. Duas requisições simultâneas com o mesmo `id_externo` não conseguem criar duas linhas.

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/api/v1/transacoes` | Ingere transação. `201` com `Location` na primeira vez, `200` quando já existe. |
| `GET` | `/api/v1/transacoes/{id}` | Busca por id. |
| `GET` | `/api/v1/transacoes?pagina=0&tamanho=20` | Listagem paginada, tamanho máximo de 100. |
| `GET` | `/actuator/health` | Estado da aplicação. |
