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


## Importação e conciliação

O extrato entra por `POST /api/v1/transacoes/importacao`, em CSV, e grava em `transacao_interna`, tabela com idempotência própria. A conciliação roda em `POST /api/v1/conciliacoes` com janela obrigatória, compara as duas fontes por `(provedor, id_externo)` e grava a execução em `execucao_conciliacao` e as divergências em `divergencia_conciliacao`.

## O que ainda não existe

O relatório como consulta: a resposta do POST já traz as divergências, mas falta um `GET` que leia uma execução já gravada. Importação por OFX também não existe; só CSV.

## Estrutura de pastas

    dominio/       entidades e enums, sem dependência de HTTP
    repositorio/   acesso a dados, incluindo o insert idempotente
    servico/       regra de ingestão e consulta
    api/           controlador REST, DTOs e tratamento de erro

A separação existe para que a regra de negócio não dependa do transporte. Se amanhã entrar um consumidor de fila, ele chama o mesmo `ServicoIngestao`.
