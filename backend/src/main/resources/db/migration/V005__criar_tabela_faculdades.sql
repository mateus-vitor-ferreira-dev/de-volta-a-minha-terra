-- Instituições de ensino superior do cadastro e-MEC (ADR 0004). Carga na V007.
create table faculdades (
    id              bigint       primary key,  -- código da instituição no e-MEC
    nome            varchar(150) not null,
    sigla           varchar(30),
    cidade_sede_id  bigint       references cidades(id),
    criado_em       timestamptz  not null default now(),
    atualizado_em   timestamptz  not null default now()
);
