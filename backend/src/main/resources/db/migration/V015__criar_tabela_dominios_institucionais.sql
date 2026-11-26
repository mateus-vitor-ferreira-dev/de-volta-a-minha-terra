-- Domínios autorizados para verificação universitária (RF09).
-- Reversão: drop table dominios_institucionais;
create table dominios_institucionais (
    dominio       varchar(253) primary key,
    faculdade_id  bigint       not null references faculdades(id),
    criado_em     timestamptz  not null default now(),
    constraint ck_dominios_institucionais_minusculo check (dominio = lower(dominio)),
    constraint ck_dominios_institucionais_sem_arroba check (position('@' in dominio) = 0)
);

insert into dominios_institucionais (dominio, faculdade_id) values
    ('ufla.br', 592),
    ('usp.br', 55);
