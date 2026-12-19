# Visão geral

## Para que serve

O PayRecon guarda transações reportadas por provedores de pagamento de forma que o mesmo evento nunca vire duas linhas, e serve de base para comparar o que o provedor informa com o que o sistema interno registra.

O problema que originou o projeto é operacional: provedores reenviam webhook, filas entregam mensagem repetida e retry de rede chega duas vezes no mesmo endpoint. Sem tratamento, o extrato interno acumula duplicata, e conciliar extrato contaminado é pior do que não conciliar.

## Fluxo atual

1. O provedor envia a transação para `POST /api/v1/transacoes`.
2. A requisição é validada: campos obrigatórios, moeda em ISO de três letras, valor com duas casas.
3. O serviço monta o insert com o par `(provedor, id_externo)` e executa `on conflict do nothing`.
4. Se o banco gravou, a resposta é `201` com cabeçalho `Location`. Se já existia, é `200` com a transação que estava lá.
5. A transação fica disponível em `GET /api/v1/transacoes/{id}` e na listagem paginada.

O passo 3 é o ponto crítico. A decisão sobre duplicidade acontece no banco, em uma instrução única, e não no código da aplicação.
