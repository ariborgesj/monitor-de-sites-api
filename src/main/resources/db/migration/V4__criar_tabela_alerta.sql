create table alerta(
    id bigserial primary key,
    monitor_id bigint,
    nome_monitor varchar(100) not null,
    url varchar(2048) not null,
    tipo varchar(30) not null,
    criado_em timestamptz not null,
    status_envio varchar(30) not null
);

create index idx_alerta_criado_em
    on alerta(criado_em desc);