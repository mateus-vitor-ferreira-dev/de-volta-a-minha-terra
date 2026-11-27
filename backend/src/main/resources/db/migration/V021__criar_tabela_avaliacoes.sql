-- Avaliações mútuas entre motorista e passageiros após a viagem (RF16).
-- Reversão:
--   drop table avaliacoes;
create table avaliacoes (
    id bigserial primary key,
    viagem_id bigint not null references viagens(id),
    avaliador_id bigint not null references usuarios(id),
    avaliado_id bigint not null references usuarios(id),
    nota smallint not null check (nota between 1 and 5),
    comentario varchar(500),
    criado_em timestamptz not null,
    atualizado_em timestamptz not null,
    constraint uq_avaliacoes_viagem_avaliador_avaliado unique (viagem_id, avaliador_id, avaliado_id),
    constraint ck_avaliacoes_sem_autoavaliacao check (avaliador_id <> avaliado_id)
);

create index idx_avaliacoes_avaliado_id
    on avaliacoes (avaliado_id, criado_em desc, id desc);

create index idx_avaliacoes_viagem_id
    on avaliacoes (viagem_id);
