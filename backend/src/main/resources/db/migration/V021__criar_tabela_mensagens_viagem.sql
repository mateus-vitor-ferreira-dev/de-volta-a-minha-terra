-- Mensagens do chat interno da viagem (RF17): conversa entre motorista e passageiros com reserva confirmada.
-- Reversão:
--   drop table mensagens_viagem;
create table mensagens_viagem (
    id bigserial primary key,
    viagem_id bigint not null references viagens(id),
    autor_id bigint not null references usuarios(id),
    conteudo varchar(1000) not null,
    criado_em timestamptz not null,
    atualizado_em timestamptz not null
);

create index idx_mensagens_viagem_viagem_id_criado_em
    on mensagens_viagem (viagem_id, criado_em, id);
