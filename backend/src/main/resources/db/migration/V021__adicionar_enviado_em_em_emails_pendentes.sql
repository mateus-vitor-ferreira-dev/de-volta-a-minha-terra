-- Marca o instante em que o e-mail saiu da fila (issue #7), limpando o corpo sensível após o
-- envio para manter conformidade com a LGPD. Registros ENVIADO saem na limpeza periódica (7 dias).
-- Reversão:
--   alter table emails_pendentes drop constraint if exists emails_pendentes_status_check;
--   delete from emails_pendentes where status = 'ENVIADO';
--   alter table emails_pendentes add constraint emails_pendentes_status_check
--       check (status in ('PENDENTE', 'FALHOU', 'DESCARTADO'));
--   alter table emails_pendentes drop column enviado_em;
alter table emails_pendentes add column enviado_em timestamptz;

alter table emails_pendentes drop constraint if exists emails_pendentes_status_check;
alter table emails_pendentes
    add constraint emails_pendentes_status_check
    check (status in ('PENDENTE', 'ENVIADO', 'FALHOU', 'DESCARTADO'));
