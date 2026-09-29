-- Municípios do IBGE: origem e destino das viagens, cidade natal e de estudo do usuário.
-- A carga das 5.570 cidades vem numa migration própria, gerada pelo script do IBGE (ADR 0003).
create extension if not exists pg_trgm;

create table cidades (
    id             bigint       primary key,  -- código do município no IBGE (7 dígitos)
    nome           varchar(100) not null,
    uf             char(2)      not null,
    criado_em      timestamptz  not null default now(),
    atualizado_em  timestamptz  not null default now()
);

-- autocompletar por trecho do nome: "lav" encontra Lavras
create index idx_cidades_nome on cidades using gin (lower(nome) gin_trgm_ops);
