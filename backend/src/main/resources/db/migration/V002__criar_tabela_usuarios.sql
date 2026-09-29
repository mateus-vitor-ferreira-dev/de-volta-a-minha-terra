create table usuarios (
    id                       bigint generated always as identity primary key,
    nome                     varchar(120) not null,
    email                    varchar(254) not null,
    senha_hash               varchar(100) not null,
    whatsapp                 varchar(20),
    foto_url                 text,
    chave_pix                varchar(140),
    consumo_km_por_litro     numeric(4,1),
    cidade_natal_id          bigint references cidades(id),
    cidade_estudo_id         bigint references cidades(id),
    tentativas_login_falhas  smallint not null default 0,          -- RNF02
    bloqueado_ate            timestamptz,                          -- RNF02
    termos_aceitos_em        timestamptz not null,                 -- RNF01
    criado_em                timestamptz not null default now(),
    atualizado_em            timestamptz not null default now(),
    removido_em              timestamptz                           -- exclusão de conta (anonimização)
);

-- um e-mail por conta ativa, sem diferenciar maiúsculas
create unique index uq_usuarios_email on usuarios (lower(email)) where removido_em is null;
