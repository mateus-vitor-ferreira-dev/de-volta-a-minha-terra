-- Alternativa em texto para leitores de e-mail que não mostram HTML.
-- Reversão: alter table emails_pendentes drop column corpo_texto;
alter table emails_pendentes add column corpo_texto text not null default '';
