-- Dados de demonstração para gravar o vídeo do pitch. NÃO são uso real nem evidência de validação:
-- pessoas, cursos e viagens são fictícios. Tudo pertence a contas @demo.devolta.invalid, e o
-- ponto de encontro de cada viagem termina em "(demonstração)". Apague com apagar.sh ao terminar.
--
-- As datas partem do dia em que o script roda (horário de Brasília): as viagens caem na próxima
-- sexta, sábado e domingo e nas duas semanas seguintes. O hash da senha chega pela configuração
-- demo.senha_hash, definida pelo semear.sh.

do $$
declare
    senha text := current_setting('demo.senha_hash');
    hoje date := (now() at time zone 'America/Sao_Paulo')::date;
    -- Próxima sexta-feira (hoje, se for sexta)
    sexta date := hoje + ((5 - extract(isodow from hoje)::int + 7) % 7);
    ufla bigint := 592;
    lavras bigint; guape bigint; perdoes bigint; campo_belo bigint; boa_esperanca bigint;
    varginha bigint; bh bigint; formiga bigint; nepomuceno bigint;
    ana bigint; bruno bigint; carla bigint; diego bigint; fernanda bigint; gustavo bigint;
    helena bigint; igor bigint; julia bigint; lucas bigint; marina bigint; pedro bigint;
    rec bigint; v bigint; semana int;
begin
    select id into lavras from cidades where nome = 'Lavras' and uf = 'MG';
    select id into guape from cidades where nome = 'Guapé' and uf = 'MG';
    select id into perdoes from cidades where nome = 'Perdões' and uf = 'MG';
    select id into campo_belo from cidades where nome = 'Campo Belo' and uf = 'MG';
    select id into boa_esperanca from cidades where nome = 'Boa Esperança' and uf = 'MG';
    select id into varginha from cidades where nome = 'Varginha' and uf = 'MG';
    select id into bh from cidades where nome = 'Belo Horizonte' and uf = 'MG';
    select id into formiga from cidades where nome = 'Formiga' and uf = 'MG';
    select id into nepomuceno from cidades where nome = 'Nepomuceno' and uf = 'MG';

    -- Motoristas. WhatsApp em faixa de teste (35 90000-00xx) e chave Pix no e-mail de demonstração.
    insert into usuarios (nome, email, senha_hash, whatsapp, chave_pix, tipo_chave_pix, curso,
                          cidade_natal_id, cidade_estudo_id, consumo_km_por_litro, termos_aceitos_em)
    values ('Ana Clara Ribeiro', 'ana@demo.devolta.invalid', senha, '35900000011', 'ana@demo.devolta.invalid', 'EMAIL',
            'Agronomia', guape, lavras, 12.5, now())
    returning id into ana;
    insert into usuarios (nome, email, senha_hash, whatsapp, chave_pix, tipo_chave_pix, curso,
                          cidade_natal_id, cidade_estudo_id, consumo_km_por_litro, termos_aceitos_em)
    values ('Bruno Teixeira', 'bruno@demo.devolta.invalid', senha, '35900000012', 'bruno@demo.devolta.invalid', 'EMAIL',
            'Engenharia Florestal', campo_belo, lavras, 11.0, now())
    returning id into bruno;
    insert into usuarios (nome, email, senha_hash, whatsapp, chave_pix, tipo_chave_pix, curso,
                          cidade_natal_id, cidade_estudo_id, consumo_km_por_litro, termos_aceitos_em)
    values ('Carla Mendes', 'carla@demo.devolta.invalid', senha, '35900000013', 'carla@demo.devolta.invalid', 'EMAIL',
            'Medicina Veterinária', perdoes, lavras, 13.0, now())
    returning id into carla;
    insert into usuarios (nome, email, senha_hash, whatsapp, chave_pix, tipo_chave_pix, curso,
                          cidade_natal_id, cidade_estudo_id, consumo_km_por_litro, termos_aceitos_em)
    values ('Diego Andrade', 'diego@demo.devolta.invalid', senha, '35900000014', 'diego@demo.devolta.invalid', 'EMAIL',
            'Zootecnia', boa_esperanca, lavras, 10.5, now())
    returning id into diego;
    insert into usuarios (nome, email, senha_hash, whatsapp, chave_pix, tipo_chave_pix, curso,
                          cidade_natal_id, cidade_estudo_id, consumo_km_por_litro, termos_aceitos_em)
    values ('Fernanda Lopes', 'fernanda@demo.devolta.invalid', senha, '35900000015', 'fernanda@demo.devolta.invalid', 'EMAIL',
            'Administração', varginha, lavras, 14.0, now())
    returning id into fernanda;
    insert into usuarios (nome, email, senha_hash, whatsapp, chave_pix, tipo_chave_pix, curso,
                          cidade_natal_id, cidade_estudo_id, consumo_km_por_litro, termos_aceitos_em)
    values ('Gustavo Pereira', 'gustavo@demo.devolta.invalid', senha, '35900000016', 'gustavo@demo.devolta.invalid', 'EMAIL',
            'Ciência da Computação', bh, lavras, 12.0, now())
    returning id into gustavo;

    -- Passageiros
    insert into usuarios (nome, email, senha_hash, whatsapp, curso, cidade_natal_id, cidade_estudo_id, termos_aceitos_em)
    values ('Helena Souza', 'helena@demo.devolta.invalid', senha, '35900000021', 'Nutrição', guape, lavras, now())
    returning id into helena;
    insert into usuarios (nome, email, senha_hash, whatsapp, curso, cidade_natal_id, cidade_estudo_id, termos_aceitos_em)
    values ('Igor Martins', 'igor@demo.devolta.invalid', senha, '35900000022', 'Direito', guape, lavras, now())
    returning id into igor;
    insert into usuarios (nome, email, senha_hash, whatsapp, curso, cidade_natal_id, cidade_estudo_id, termos_aceitos_em)
    values ('Júlia Castro', 'julia@demo.devolta.invalid', senha, '35900000023', 'Engenharia Química', campo_belo, lavras, now())
    returning id into julia;
    insert into usuarios (nome, email, senha_hash, whatsapp, curso, cidade_natal_id, cidade_estudo_id, termos_aceitos_em)
    values ('Lucas Prado', 'lucas@demo.devolta.invalid', senha, '35900000024', 'Ciências Biológicas', perdoes, lavras, now())
    returning id into lucas;
    insert into usuarios (nome, email, senha_hash, whatsapp, curso, cidade_natal_id, cidade_estudo_id, termos_aceitos_em)
    values ('Marina Alves', 'marina@demo.devolta.invalid', senha, '35900000025', 'Física', varginha, lavras, now())
    returning id into marina;
    insert into usuarios (nome, email, senha_hash, whatsapp, curso, cidade_natal_id, cidade_estudo_id, termos_aceitos_em)
    values ('Pedro Henrique Lima', 'pedro@demo.devolta.invalid', senha, '35900000026', 'Sistemas de Informação', formiga, lavras, now())
    returning id into pedro;

    -- Selo universitário (UFLA) para parte das pessoas, como se tivessem confirmado o e-mail
    insert into verificacoes_universitarias (usuario_id, email_institucional, dominio, faculdade_id, curso,
                                             token_hash, status, token_expira_em, verificado_em)
    select u.id, split_part(u.email, '@', 1) || '@estudante.ufla.demo.invalid', 'estudante.ufla.br', ufla, u.curso,
           encode(sha256(convert_to('demo-' || u.email, 'UTF8')), 'hex'), 'VERIFICADO', now(), now()
    from usuarios u where u.id in (ana, carla, fernanda, gustavo, helena, julia, pedro);

    -- Viagem recorrente: Ana faz Lavras → Guapé toda sexta, e o Igor tem vaga cativa
    insert into viagens_recorrentes (motorista_id, origem_cidade_id, destino_cidade_id, dia_da_semana, data_inicio,
                                     horario_saida, frequencia, vagas_total, tem_divisao_de_custos, preco_centavos,
                                     ponto_de_encontro)
    values (ana, lavras, guape, 5, sexta, '17:30', 'SEMANAL', 3, true, 3000,
            'Portaria principal da UFLA (demonstração)')
    returning id into rec;
    insert into vagas_cativas (viagem_recorrente_id, passageiro_id, vagas) values (rec, igor, 1);
    for semana in 0..3 loop
        insert into viagens (motorista_id, origem_cidade_id, destino_cidade_id, partida_em, vagas_total,
                             tem_divisao_de_custos, preco_centavos, ponto_de_encontro, viagem_recorrente_id)
        values (ana, lavras, guape, ((sexta + 7 * semana) + time '17:30') at time zone 'America/Sao_Paulo', 3,
                true, 3000, 'Portaria principal da UFLA (demonstração)', rec)
        returning id into v;
        insert into reservas (viagem_id, passageiro_id, vagas) values (v, igor, 1);
    end loop;

    -- Viagens únicas: sexta de ida, domingo de volta, nas três próximas semanas
    for semana in 0..2 loop
        -- Lavras → Guapé, mais tarde na sexta, com uma vaga só sobrando
        insert into viagens (motorista_id, origem_cidade_id, destino_cidade_id, partida_em, vagas_total,
                             tem_divisao_de_custos, preco_centavos, ponto_de_encontro)
        values (diego, lavras, guape, ((sexta + 7 * semana) + time '19:00') at time zone 'America/Sao_Paulo', 4,
                true, 2800, 'Rodoviária de Lavras (demonstração)')
        returning id into v;
        insert into reservas (viagem_id, passageiro_id, vagas) values (v, helena, 2), (v, pedro, 1);

        -- Guapé → Lavras no domingo
        insert into viagens (motorista_id, origem_cidade_id, destino_cidade_id, partida_em, vagas_total,
                             tem_divisao_de_custos, preco_centavos, ponto_de_encontro)
        values (ana, guape, lavras, ((sexta + 2 + 7 * semana) + time '16:00') at time zone 'America/Sao_Paulo', 3,
                true, 3000, 'Praça da Matriz de Guapé (demonstração)')
        returning id into v;
        insert into reservas (viagem_id, passageiro_id, vagas) values (v, igor, 1);

        -- Lavras → Campo Belo na sexta
        insert into viagens (motorista_id, origem_cidade_id, destino_cidade_id, partida_em, vagas_total,
                             tem_divisao_de_custos, preco_centavos, ponto_de_encontro)
        values (bruno, lavras, campo_belo, ((sexta + 7 * semana) + time '18:00') at time zone 'America/Sao_Paulo', 4,
                true, 2500, 'Portaria principal da UFLA (demonstração)')
        returning id into v;
        insert into reservas (viagem_id, passageiro_id, vagas) values (v, julia, 1);

        -- Lavras → Perdões, carona gratuita, no sábado de manhã
        insert into viagens (motorista_id, origem_cidade_id, destino_cidade_id, partida_em, vagas_total,
                             tem_divisao_de_custos, preco_centavos, ponto_de_encontro)
        values (carla, lavras, perdoes, ((sexta + 1 + 7 * semana) + time '08:00') at time zone 'America/Sao_Paulo', 3,
                false, 0, 'Posto na saída para Perdões (demonstração)')
        returning id into v;
        insert into reservas (viagem_id, passageiro_id, vagas) values (v, lucas, 1);

        -- Lavras → Varginha na sexta
        insert into viagens (motorista_id, origem_cidade_id, destino_cidade_id, partida_em, vagas_total,
                             tem_divisao_de_custos, preco_centavos, ponto_de_encontro)
        values (fernanda, lavras, varginha, ((sexta + 7 * semana) + time '17:00') at time zone 'America/Sao_Paulo', 3,
                true, 3500, 'Portaria principal da UFLA (demonstração)')
        returning id into v;
        insert into reservas (viagem_id, passageiro_id, vagas) values (v, marina, 1);

        -- Lavras → Belo Horizonte na sexta e a volta no domingo
        insert into viagens (motorista_id, origem_cidade_id, destino_cidade_id, partida_em, vagas_total,
                             tem_divisao_de_custos, preco_centavos, ponto_de_encontro)
        values (gustavo, lavras, bh, ((sexta + 7 * semana) + time '14:00') at time zone 'America/Sao_Paulo', 4,
                true, 6000, 'Rodoviária de Lavras (demonstração)');
        insert into viagens (motorista_id, origem_cidade_id, destino_cidade_id, partida_em, vagas_total,
                             tem_divisao_de_custos, preco_centavos, ponto_de_encontro)
        values (gustavo, bh, lavras, ((sexta + 2 + 7 * semana) + time '18:00') at time zone 'America/Sao_Paulo', 4,
                true, 6000, 'Estação BH Shopping (demonstração)');
    end loop;

    -- Lavras → Formiga e Lavras → Nepomuceno no primeiro sábado, com reserva cancelada no histórico
    insert into viagens (motorista_id, origem_cidade_id, destino_cidade_id, partida_em, vagas_total,
                         tem_divisao_de_custos, preco_centavos, ponto_de_encontro)
    values (bruno, lavras, formiga, ((sexta + 1) + time '09:00') at time zone 'America/Sao_Paulo', 3,
            true, 4000, 'Rodoviária de Lavras (demonstração)')
    returning id into v;
    insert into reservas (viagem_id, passageiro_id, vagas) values (v, pedro, 1);
    insert into reservas (viagem_id, passageiro_id, vagas, status) values (v, lucas, 1, 'CANCELADA');

    insert into viagens (motorista_id, origem_cidade_id, destino_cidade_id, partida_em, vagas_total,
                         tem_divisao_de_custos, preco_centavos, ponto_de_encontro)
    values (diego, lavras, nepomuceno, ((sexta + 1) + time '10:00') at time zone 'America/Sao_Paulo', 2,
            false, 0, 'Portaria principal da UFLA (demonstração)');

    raise notice 'Dados de demonstração criados: 12 contas, viagens a partir de %', sexta;
end
$$;
