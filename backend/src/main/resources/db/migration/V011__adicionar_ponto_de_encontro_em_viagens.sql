-- Onde o motorista pega os passageiros (RF03). Aparece nos detalhes públicos da viagem, então
-- é um lugar público, não um endereço de casa. Fica nulo nas viagens anunciadas antes deste campo;
-- a API exige o ponto de encontro em toda viagem nova.
-- Reversão: alter table viagens drop column ponto_de_encontro;
alter table viagens add column ponto_de_encontro varchar(200);
