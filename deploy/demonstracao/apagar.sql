-- Apaga os dados de demonstração: tudo o que pertence às contas @demo.devolta.invalid, inclusive
-- reservas que alguém de verdade tenha feito numa viagem de demonstração. Não mexe em mais nada.
-- Roda sozinho (apagar.sh) e no começo do semear.sh, para o seed poder rodar de novo.

create temporary table demo_usuarios on commit drop as
    select id from usuarios where email like '%@demo.devolta.invalid';

create temporary table demo_viagens on commit drop as
    select id from viagens where motorista_id in (select id from demo_usuarios);

delete from reservas
where passageiro_id in (select id from demo_usuarios) or viagem_id in (select id from demo_viagens);

delete from vagas_cativas
where passageiro_id in (select id from demo_usuarios)
   or viagem_recorrente_id in (select id from viagens_recorrentes where motorista_id in (select id from demo_usuarios));

delete from viagens where id in (select id from demo_viagens);
delete from viagens_recorrentes where motorista_id in (select id from demo_usuarios);
delete from verificacoes_universitarias where usuario_id in (select id from demo_usuarios);
delete from emails_pendentes where destinatario like '%@demo.devolta.invalid';
delete from spring_session where principal_name in (select id::text from demo_usuarios);
delete from usuarios where id in (select id from demo_usuarios);
