drop index uk_monitor_nome_lower;

create unique index uk_monitor_nome_lower on monitor(lower(btrim(nome)));

alter table monitor add constraint chk_monitor_nome_sem_espacos check(nome = btrim(nome));