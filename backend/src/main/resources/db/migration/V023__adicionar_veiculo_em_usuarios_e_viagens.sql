-- Veículo padrão do motorista no perfil e snapshot opcional por viagem (Issue #02 — Entrega 05).
-- Reversão:
--   alter table viagens_recorrentes drop column veiculo_placa, drop column veiculo_cor, drop column veiculo_modelo;
--   alter table viagens drop column veiculo_placa, drop column veiculo_cor, drop column veiculo_modelo;
--   alter table usuarios drop column veiculo_placa, drop column veiculo_cor, drop column veiculo_modelo;
alter table usuarios
    add column veiculo_modelo varchar(80),
    add column veiculo_cor varchar(40),
    add column veiculo_placa varchar(10);

alter table viagens
    add column veiculo_modelo varchar(80),
    add column veiculo_cor varchar(40),
    add column veiculo_placa varchar(10);

alter table viagens_recorrentes
    add column veiculo_modelo varchar(80),
    add column veiculo_cor varchar(40),
    add column veiculo_placa varchar(10);
