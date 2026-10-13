-- Em quais cidades cada faculdade tem cursos presenciais em atividade (e-MEC).
-- A quantidade de cursos ordena a lista: a universidade grande aparece antes.
create table faculdades_cidades (
    faculdade_id         bigint   not null references faculdades(id),
    cidade_id            bigint   not null references cidades(id),
    cursos_presenciais   smallint not null check (cursos_presenciais >= 0),
    criado_em            timestamptz not null default now(),
    atualizado_em        timestamptz not null default now(),
    primary key (faculdade_id, cidade_id)
);

-- "quais faculdades existem nesta cidade"
create index idx_faculdades_cidades_cidade_id on faculdades_cidades (cidade_id);
