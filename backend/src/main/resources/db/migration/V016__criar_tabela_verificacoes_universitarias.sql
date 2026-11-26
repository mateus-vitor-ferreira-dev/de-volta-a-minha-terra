-- Uma solicitação/verificação universitária ativa por usuário. O token nunca é armazenado em claro.
-- Reversão: drop table verificacoes_universitarias;
create table verificacoes_universitarias (
    id                       bigint generated always as identity primary key,
    usuario_id               bigint       not null unique references usuarios(id) on delete cascade,
    email_institucional      varchar(254) not null unique,
    dominio                  varchar(253) not null references dominios_institucionais(dominio),
    faculdade_id             bigint       not null references faculdades(id),
    curso                    varchar(120) not null,
    token_hash               char(64)     not null unique,
    status                   varchar(20)  not null default 'PENDENTE'
                             check (status in ('PENDENTE', 'VERIFICADO', 'EXPIRADO')),
    token_expira_em          timestamptz  not null,
    verificado_em            timestamptz,
    criado_em                timestamptz  not null default now(),
    atualizado_em            timestamptz  not null default now(),
    constraint ck_verificacoes_universitarias_status
        check ((status = 'VERIFICADO' and verificado_em is not null)
            or (status <> 'VERIFICADO' and verificado_em is null))
);

create index idx_verificacoes_universitarias_dominio_status
    on verificacoes_universitarias (dominio, usuario_id) where status = 'VERIFICADO';
