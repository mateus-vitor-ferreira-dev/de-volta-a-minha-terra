-- Tipo da chave Pix, escolhido no perfil antes de digitar a chave. Chaves antigas ficam sem tipo
-- até a pessoa editar o perfil.
-- Reversão: alter table usuarios drop column tipo_chave_pix;
alter table usuarios
    add column tipo_chave_pix varchar(10)
        check (tipo_chave_pix in ('CPF', 'CNPJ', 'EMAIL', 'TELEFONE', 'ALEATORIA'));
