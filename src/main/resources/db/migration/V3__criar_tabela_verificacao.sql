create table verificacao(
    id bigserial primary key,
    monitor_id bigint not null,
    resultado varchar(30) not null,
    status_http int,
    latencia_ms bigint not null,
    erro text,
    verificado_em timestamptz not null,

    constraint fk_verificacao_monitor
        foreign key(monitor_id)
        references monitor(id)
        on delete cascade
);

create index idx_verificacao_monitor_verificado_em
    on verificacao(monitor_id, verificado_em desc);