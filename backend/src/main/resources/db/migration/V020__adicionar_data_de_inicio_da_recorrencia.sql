-- Primeira data da viagem recorrente, escolhida no anúncio. As ocorrências só começam nela, e a
-- quinzenal conta as semanas a partir dela. As regras já gravadas começam no dia em que foram criadas.
-- Reversão: alter table viagens_recorrentes drop column data_inicio;
alter table viagens_recorrentes add column data_inicio date;
update viagens_recorrentes set data_inicio = (criado_em at time zone 'America/Sao_Paulo')::date;
alter table viagens_recorrentes alter column data_inicio set not null;
