# PayRecon

![CI](https://github.com/danielcoutomarques/payrecon/actions/workflows/ci.yml/badge.svg)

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
| `GET` | `/api/v1/transacoes-internas?pagina=0&tamanho=20` | Listagem paginada da fonte interna, o que veio do extrato CSV. |
| `POST` | `/api/v1/transacoes/importacao` | Importa extrato CSV. Devolve o resumo: lidas, criadas, repetidas, inválidas e os erros por linha. |
| `POST` | `/api/v1/conciliacoes` | Compara provedor e fonte interna na janela informada e devolve o resumo com as divergências. |
| `GET` | `/api/v1/divergencias/resumo` | Agrega as divergências de todas as execuções: total, por tipo e as chaves mais frequentes. Aceita `inicioPeriodo` e `fimPeriodo` opcionais. |
| `GET` | `/api/v1/conciliacoes/{id}` | Relê uma execução já gravada com suas divergências. `404` quando não existe. |
| `GET` | `/api/v1/conciliacoes?pagina=0&tamanho=20` | Lista as execuções de conciliação, da mais recente para a mais antiga, sem as divergências. |
| `GET` | `/actuator/health` | Estado da aplicação. |

## Arquitetura

```mermaid
flowchart TB
    subgraph entrada["Quem chama"]
        provedor["Provedor de pagamento"]
        extrato["Extrato CSV do sistema interno"]
    end

    subgraph http["Camada HTTP"]
        ct["POST /api/v1/transacoes"]
        ci["POST /api/v1/transacoes/importacao"]
        cc["POST /api/v1/conciliacoes"]
        cl["GET /api/v1/conciliacoes/:id"]
        cll["GET /api/v1/conciliacoes"]
    end

    subgraph regras["Serviços"]
        si["ServicoIngestao"]
        ii["ServicoIngestaoInterna"]
        sc["ServicoConciliacao"]
    end

    subgraph banco["PostgreSQL"]
        tp[("transacao_pagamento")]
        ti[("transacao_interna")]
        ec[("execucao_conciliacao")]
        dc[("divergencia_conciliacao")]
    end

    provedor --> ct --> si -->|"insert on conflict do nothing"| tp
    extrato --> ci --> ii -->|"insert on conflict do nothing"| ti
    cc --> sc
    cl --> sc
    cll --> sc
    sc -->|"lê na janela por ocorrida_em"| tp
    sc -->|"lê na janela por ocorrida_em"| ti
    sc -->|"grava execução e divergências"| ec
    sc --> dc
```

As duas entradas não conversam entre si: webhook alimenta `transacao_pagamento`, importação alimenta `transacao_interna`. Cada uma garante a própria idempotência pela constraint única, com `on conflict do nothing`. A conciliação é a única peça que lê as duas tabelas, sempre com a janela obrigatória, e é a única que escreve em `execucao_conciliacao` e `divergencia_conciliacao`.

## Decisões de projeto

- **Idempotência no banco**, não no código. `find` seguido de `save` não sobrevive a concorrência: duas requisições passam pela consulta vazia ao mesmo tempo e a segunda falha com violação de constraint sob carga.
- **Flyway com `ddl-auto: validate`**. O schema é versionado em SQL e o Hibernate apenas confere se as entidades batem com ele.
- **`timestamptz` em vez de `timestamp`**. Conciliação compara janelas de tempo entre sistemas que operam em fusos diferentes.
- **Duas colunas de tempo**. `ocorrida_em` é o instante no provedor, `criada_em` é o nosso. A janela de conciliação usa sempre `ocorrida_em`, para que webhook atrasado não caia no período errado.
- **Postgres na porta 5433 no host**, para não conflitar com uma instalação local na 5432.
- **`ProblemDetail`** (RFC 9457) nos erros de validação.
- **Português no domínio, inglês na tecnologia.** Classes, tabelas, colunas, rotas e campos JSON em português; `JpaRepository`, anotações e verbos HTTP como são.

O detalhe de cada decisão, incluindo as alternativas descartadas, está em [docs/decisoes.md](docs/decisoes.md).

## Front-end

Angular 22 standalone em `web/`, consumindo a API pela mesma origem via proxy do `ng serve`.

```bash
cd web
npm ci
npm run start:api   # http://localhost:4200, com /api encaminhado para a 8080
```

Telas: historico e execucao de conciliacao, listagem e ingestao de transacoes, importacao de extrato CSV. O backend precisa estar rodando na 8080.

## Stack

Java 21, Spring Boot, Spring Data JPA, PostgreSQL 16, Flyway, Maven Wrapper, Docker Compose

## Como rodar

Pré-requisitos: Java 21 e Docker em execução.

    docker compose up -d
    ./mvnw spring-boot:run

A aplicação sobe em `http://localhost:8080` e aplica as migrations na inicialização.

## Exemplo

    curl -i -X POST http://localhost:8080/api/v1/transacoes \
      -H 'Content-Type: application/json' \
      -d '{"provedor":"stripe","idExterno":"ch_123","valor":199.90,"moeda":"BRL","situacao":"CAPTURADA","ocorridaEm":"2026-12-19T14:00:00-03:00"}'

Rodando duas vezes: `201 Created` na primeira, `200 OK` na segunda, mesmo `id` e uma única linha na tabela.


## Importação de extrato

    curl -s -X POST http://localhost:8080/api/v1/transacoes/importacao -F arquivo=@extrato.csv

O CSV precisa do cabeçalho `provedor,idExterno,valor,moeda,situacao,ocorridaEm` e não suporta campo entre aspas. Cada linha válida entra na fonte interna, tabela `transacao_interna`, com idempotência própria. Linha inválida volta na lista de erros com o número da linha, sem abortar o lote.

## Documentação

- [docs/visao-geral.md](docs/visao-geral.md): para que serve, fluxo e estrutura de pastas
- [docs/decisoes.md](docs/decisoes.md): por que o código está assim
- [docs/glossario.md](docs/glossario.md): termos do domínio
- [docs/roteiro.md](docs/roteiro.md): o que está pronto e o que falta

## Deploy

O sistema sobe inteiro com Docker: banco, API e front.

```bash
docker compose up --build   # http://localhost:4200
```

| Serviço | Porta no host | O que faz |
|---|---|---|
| `postgres` | 5433 | Postgres 16 em volume `payrecon-dados`. |
| `api` | 8080 | Jar Java 21; fala com `postgres:5432` pela rede do compose e aplica as migrations do Flyway ao subir. |
| `web` | 4200 | Angular compilado servido por nginx; repassa `/api` para `api:8080`, então o front não precisa de URL absoluta. |

Os três serviços têm `healthcheck` e `restart: unless-stopped`; a API só sobe depois do Postgres saudável, e o `web` só depois da API.

`docker stop` e `docker kill` são parada manual e não disparam o restart; para ver a política agir, mate o processo dentro do container: `docker exec payrecon-api-1 sh -c "kill -9 1"`.

Fora do Docker continua como antes: `docker compose up postgres`, `./mvnw spring-boot:run` e `npm run start:api` em `web/`.
