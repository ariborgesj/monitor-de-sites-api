create table monitor(
    id bigserial primary key,
    nome varchar(255) not null,
    url varchar(2048) not null,
    intervalo_segundos integer not null,
    timeout_segundos integer not null,
    limite_falhas integer not null,
    ativo boolean not null,
    estado varchar(30) not null,
    falhas_consecutivas integer not null,
    geracao bigint not null,
    criado_em timestamptz not null,
    ultima_verificacao_em timestamptz
);

create unique index uk_monitor_nome_lower on monitor (lower(nome));