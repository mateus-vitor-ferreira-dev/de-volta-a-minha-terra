-- Reservas de vagas (RF07, RN05, RN06). Confirmadas na hora, sem aprovação do motorista. As vagas
-- livres da viagem saem de vagas_total menos a soma das reservas CONFIRMADA (nunca são gravadas).
-- Reversão: drop table reservas;
create table reservas (
    id             bigint generated always as identity primary key,
    viagem_id      bigint      not null references viagens(id),
    passageiro_id  bigint      not null references usuarios(id),
    vagas          smallint    not null check (vagas between 1 and 6),
    status         varchar(20) not null default 'CONFIRMADA'
                   check (status in ('CONFIRMADA', 'CANCELADA', 'REMOVIDA')),     -- RN06
    criado_em      timestamptz not null default now(),
    atualizado_em  timestamptz not null default now()
);

-- um passageiro tem no máximo uma reserva ativa por viagem
create unique index uq_reservas_viagem_id_passageiro_id
    on reservas (viagem_id, passageiro_id) where status = 'CONFIRMADA';
-- vagas livres (soma das confirmadas da viagem) e "minhas reservas" (RF12)
create index idx_reservas_viagem_id on reservas (viagem_id) where status = 'CONFIRMADA';
create index idx_reservas_passageiro_id on reservas (passageiro_id);
