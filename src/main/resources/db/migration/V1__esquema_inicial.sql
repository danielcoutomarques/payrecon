-- Schema inicial da conciliacao.
-- A constraint unica em (provedor, id_externo) e o que garante idempotencia:
-- o mesmo evento de um provedor nao pode virar duas linhas, mesmo que o
-- webhook seja reenviado ou chegue em paralelo.

create table transacao_pagamento (
    id              uuid primary key,
    provedor        varchar(40)  not null,
    id_externo      varchar(120) not null,
    valor           numeric(18, 2) not null,
    moeda           varchar(3)   not null default 'BRL',
    situacao        varchar(30)  not null,
    ocorrida_em     timestamptz  not null,
    criada_em       timestamptz  not null default now(),
    constraint uk_transacao_pagamento_provedor_id_externo
        unique (provedor, id_externo)
);

create index ix_transacao_pagamento_ocorrida_em
    on transacao_pagamento (ocorrida_em);

create table execucao_conciliacao (
    id                  uuid primary key,
    inicio_periodo      timestamptz not null,
    fim_periodo         timestamptz not null,
    situacao            varchar(30) not null,
    total_conciliadas   int not null default 0,
    total_divergentes   int not null default 0,
    criada_em           timestamptz not null default now()
);
