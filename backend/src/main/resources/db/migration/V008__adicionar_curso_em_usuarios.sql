-- Curso do usuário, em texto livre (RF02): o passageiro escolhe a carona por afinidade.
-- Reversão: alter table usuarios drop column curso;
alter table usuarios add column curso varchar(120);
