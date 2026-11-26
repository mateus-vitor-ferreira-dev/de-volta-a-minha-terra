-- Viagens anunciadas pelos motoristas (RF03, RN04). Vagas livres não são gravadas: saem de
-- vagas_total menos as reservas confirmadas. A ligação com viagens recorrentes (RF04) entra
-- numa migration própria, junto com a tabela viagens_recorrentes.
-- Reversão: drop table viagens;
create table viagens (
    id                     bigint generated always as identity primary key,
    motorista_id           bigint      not null references usuarios(id),
    origem_cidade_id       bigint      not null references cidades(id),
    destino_cidade_id      bigint      not null references cidades(id),
    partida_em             timestamptz not null,                          -- UTC; a tela mostra no horário de Brasília
    vagas_total            smallint    not null check (vagas_total between 1 and 6),
    tem_divisao_de_custos  boolean     not null,
    preco_centavos         integer     not null default 0 check (preco_centavos >= 0), -- por passageiro
    status                 varchar(20) not null default 'PUBLICADA'
                           check (status in ('PUBLICADA', 'CANCELADA', 'CONCLUIDA')),
    criado_em              timestamptz not null default now(),
    atualizado_em          timestamptz not null default now(),
    check (origem_cidade_id <> destino_cidade_id),
    -- RN02: com divisão de custos há valor por passageiro; sem ela, a carona é gratuita (0)
    check (
        (tem_divisao_de_custos and preco_centavos > 0)
        or (not tem_divisao_de_custos and preco_centavos = 0)
    )
);

-- busca (RF05) e Minha rota (RF10)
create index idx_viagens_origem_destino_partida
    on viagens (origem_cidade_id, destino_cidade_id, partida_em) where status = 'PUBLICADA';
-- Minhas viagens
create index idx_viagens_motorista_id on viagens (motorista_id);
