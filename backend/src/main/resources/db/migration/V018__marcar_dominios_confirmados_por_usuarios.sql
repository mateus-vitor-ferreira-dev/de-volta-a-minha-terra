-- Domínios que entram na primeira verificação confirmada de uma faculdade sem domínio cadastrado.
-- Eles ligam o domínio à faculdade, mas não impedem que outro domínio da mesma faculdade seja aceito:
-- só os domínios cadastrados pela equipe (UFLA, USP) restringem a faculdade.
-- Reversão: alter table dominios_institucionais drop column confirmado_por_usuario;
alter table dominios_institucionais
    add column confirmado_por_usuario boolean not null default false;

-- A verificação guarda o domínio do e-mail como ele é (estudante.ufla.br, ou o de uma faculdade
-- ainda sem domínio cadastrado). A faculdade continua garantida por faculdade_id.
-- Reversão: alter table verificacoes_universitarias add constraint verificacoes_universitarias_dominio_fkey
--     foreign key (dominio) references dominios_institucionais(dominio);
alter table verificacoes_universitarias
    drop constraint verificacoes_universitarias_dominio_fkey;
