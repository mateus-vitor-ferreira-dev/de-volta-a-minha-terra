-- Saída de e-mails. A linha entra na mesma transação que gerou o evento; o envio fica para o
-- agendador, que tenta de novo sem derrubar a reserva ou o cancelamento.
-- O corpo leva dados pessoais (Pix e WhatsApp do motorista), então a fila não é histórico: o e-mail
-- enviado sai da tabela na hora, e os que falharam ou foram descartados saem depois de alguns dias.
-- Reversão: drop table emails_pendentes;
create table emails_pendentes (
    id                   bigint generated always as identity primary key,
    destinatario         varchar(254) not null,
    assunto              varchar(200) not null,
    corpo_html           text         not null,
    status               varchar(20)  not null default 'PENDENTE'
                         check (status in ('PENDENTE', 'FALHOU', 'DESCARTADO')),
    tentativas           smallint     not null default 0 check (tentativas >= 0),
    proxima_tentativa_em timestamptz  not null default now(),
    ultimo_erro          varchar(500),
    criado_em            timestamptz  not null default now(),
    atualizado_em        timestamptz  not null default now()
);

-- O que o agendador pega a cada minuto
create index idx_emails_pendentes_fila
    on emails_pendentes (proxima_tentativa_em) where status = 'PENDENTE';
-- Exclusão de conta apaga os e-mails da pessoa
create index idx_emails_pendentes_destinatario on emails_pendentes (destinatario);
