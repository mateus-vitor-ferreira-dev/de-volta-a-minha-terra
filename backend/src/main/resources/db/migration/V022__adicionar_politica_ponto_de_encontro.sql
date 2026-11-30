-- Regra de fixação do ponto de encontro/embarque (Issue #01 — Entrega 05):
-- true = ponto fixo; false = combinável com o motorista.
-- Reversão:
--   alter table viagens_recorrentes drop column ponto_de_encontro_fixo;
--   alter table viagens drop column ponto_de_encontro_fixo;
alter table viagens add column ponto_de_encontro_fixo boolean not null default true;
alter table viagens_recorrentes add column ponto_de_encontro_fixo boolean not null default true;
