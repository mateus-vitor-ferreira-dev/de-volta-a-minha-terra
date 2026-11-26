-- Viagens recorrentes (RF04, RN04) e vagas cativas (RF14).
-- O motorista anuncia uma regra que se repete semanal ou quinzenalmente, e o agendador mantém
-- 4 semanas de ocorrências publicadas em viagens. O passageiro fixa a vaga cativa na regra
-- e tem reserva automática garantida em todas as ocorrências geradas daquela viagem recorrente.

create table viagens_recorrentes (
    id                     bigint generated always as identity primary key,
    motorista_id           bigint       not null references usuarios(id),
    origem_cidade_id       bigint       not null references cidades(id),
    destino_cidade_id      bigint       not null references cidades(id),
    dia_da_semana          integer      not null check (dia_da_semana between 1 and 7), -- 1 = Segunda, 7 = Domingo (ISO-8601)
    horario_saida          time         not null,
    frequencia             varchar(20)  not null check (frequencia in ('SEMANAL', 'QUINZENAL')),
    vagas_total            smallint     not null check (vagas_total between 1 and 6),
    tem_divisao_de_custos  boolean      not null,
    preco_centavos         integer      not null default 0 check (preco_centavos >= 0),
    ponto_de_encontro      varchar(200) not null,
    status                 varchar(20)  not null default 'ATIVA'
                           check (status in ('ATIVA', 'ENCERRADA')),
    criado_em              timestamptz  not null default now(),
    atualizado_em          timestamptz  not null default now(),
    check (origem_cidade_id <> destino_cidade_id),
    check (
        (tem_divisao_de_custos and preco_centavos > 0)
        or (not tem_divisao_de_custos and preco_centavos = 0)
    )
);

create index idx_viagens_recorrentes_motorista_id on viagens_recorrentes (motorista_id);
create index idx_viagens_recorrentes_ativa on viagens_recorrentes (status) where status = 'ATIVA';

-- Ligação com viagens geradas (RF04)
alter table viagens add column viagem_recorrente_id bigint references viagens_recorrentes(id);

-- Restrição única e idempotente para o job: impede duplicar ocorrência no mesmo horário
create unique index uq_viagens_recorrente_partida
    on viagens (viagem_recorrente_id, partida_em) where viagem_recorrente_id is not null;

-- Vagas cativas em viagens recorrentes (RF14)
create table vagas_cativas (
    id                    bigint generated always as identity primary key,
    viagem_recorrente_id  bigint      not null references viagens_recorrentes(id),
    passageiro_id         bigint      not null references usuarios(id),
    vagas                 smallint    not null default 1 check (vagas between 1 and 6),
    status                varchar(20) not null default 'ATIVA'
                          check (status in ('ATIVA', 'CANCELADA')),
    criado_em             timestamptz not null default now(),
    atualizado_em         timestamptz not null default now()
);

create unique index uq_vagas_cativas_passageiro
    on vagas_cativas (viagem_recorrente_id, passageiro_id) where status = 'ATIVA';

create index idx_vagas_cativas_recorrente on vagas_cativas (viagem_recorrente_id) where status = 'ATIVA';
create index idx_vagas_cativas_passageiro on vagas_cativas (passageiro_id);
