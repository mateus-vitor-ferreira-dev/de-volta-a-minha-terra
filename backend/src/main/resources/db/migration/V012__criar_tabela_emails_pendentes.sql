-- Saída de e-mails dos eventos críticos (RF13). A linha entra na mesma transação que gerou o
-- evento; o envio fica para o agendador, que tenta de novo sem derrubar a reserva ou o cancelamento.
-- Reversão: drop table emails_pendentes;
create table emails_pendentes (
    id                   bigint generated always as identity primary key,
    destinatario         varchar(254) not null,
    assunto              varchar(200) not null,
    corpo_html           text         not null,
    status               varchar(20)  not null default 'PENDENTE'
                         check (status in ('PENDENTE', 'ENVIADO', 'FALHOU')),
    tentativas           smallint     not null default 0 check (tentativas >= 0),
    proxima_tentativa_em timestamptz  not null default now(),
    criado_em            timestamptz  not null default now(),
    enviado_em           timestamptz,
    ultimo_erro          varchar(500)
);

create index idx_emails_pendentes_fila
    on emails_pendentes (proxima_tentativa_em) where status = 'PENDENTE';
