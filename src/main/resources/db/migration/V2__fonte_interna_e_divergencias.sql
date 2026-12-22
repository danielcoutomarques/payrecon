-- Fonte interna: o que o sistema interno registra.
-- Tabela separada da transacao_pagamento para que o matching compare duas
-- fontes de verdade. A constraint unica em (provedor, id_externo) garante
-- que reimportar o mesmo extrato nao duplica.

create table transacao_interna (
    id              uuid primary key,
    provedor        varchar(40)  not null,
    id_externo      varchar(120) not null,
    valor           numeric(18, 2) not null,
    moeda           varchar(3)   not null default 'BRL',
    situacao        varchar(30)  not null,
    ocorrida_em     timestamptz  not null,
    criada_em       timestamptz  not null default now(),
    constraint uk_transacao_interna_provedor_id_externo
        unique (provedor, id_externo)
);

create index ix_transacao_interna_ocorrida_em
    on transacao_interna (ocorrida_em);

-- Uma linha por divergencia encontrada numa execucao.
create table divergencia_conciliacao (
    id                  uuid primary key,
    execucao_id         uuid not null
                        references execucao_conciliacao (id) on delete cascade,
    tipo                varchar(30)  not null,
    provedor            varchar(40)  not null,
    id_externo          varchar(120) not null,
    valor_provedor      numeric(18, 2),
    valor_interno       numeric(18, 2),
    situacao_provedor   varchar(30),
    situacao_interno    varchar(30),
    criada_em           timestamptz  not null default now()
);

create index ix_divergencia_conciliacao_execucao
    on divergencia_conciliacao (execucao_id);
