---
projeto: De volta à minha terra
tipo: entrega 1 — problema e oportunidade
data: 29/09/2026
---

# Entrega 1 — Descoberta do problema e da oportunidade

**Disciplina:** Empreendedorismo em Sistemas de Informação — Prof. Johnatan Oliveira — UFLA, 2026/2

**Data de entrega:** 29/09/2026

## 1. Identificação do grupo

| Integrante |
|---|
| Mateus Vitor Ferreira |
| Thales Maia Mendonca Negrao |
| Carlos Eduardo Oliveira Ferreira Santos |
| Gabriel Luis Moreira Cantanhede |
| Maike Gabriel Rosa |

- **Nome provisório do empreendimento:** De volta à minha terra
- **Repositório:** https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra
- **Board de atividades (GitHub Projects):** https://github.com/users/mateus-vitor-ferreira-dev/projects/6

## 2. Três problemas inicialmente considerados

<!-- Conferir: estes devem ser os três problemas que o grupo de fato discutiu. -->

| # | Problema | Público relacionado | Por que parece relevante |
|---|---|---|---|
| 1 | **Voltar para a cidade natal no fim de semana.** Estudantes que moram em Lavras só durante o curso dependem de ônibus caros e com poucos horários, ou de caronas combinadas em grupos de mensagens desorganizados. | Estudantes da UFLA de outras cidades; estudantes com carro que fazem o mesmo trajeto | A maior parte dos estudantes da UFLA não é de Lavras (seção 5), o deslocamento se repete toda semana e envolve custo, tempo e segurança |
| 2 | **Encontrar moradia estudantil confiável.** Calouros escolhem república ou kitnet à distância, a partir de anúncios espalhados em grupos, sem conseguir visitar nem checar quem anuncia. | Calouros e suas famílias; proprietários e repúblicas | A UFLA teve recorde de 1.527 matrículas no ingresso 2026/1 (seção 5); a decisão é cara e difícil de desfazer |
| 3 | **Dividir contas e tarefas em repúblicas.** Água, luz, internet, compras e limpeza divididas "de cabeça" ou em planilhas geram cobranças esquecidas e conflitos entre moradores. | Moradores de repúblicas estudantis | Situação mensal e recorrente, com impacto financeiro e na convivência |

## 3. Problema escolhido

**Estudantes universitários que estudam longe da cidade natal têm dificuldade de encontrar, com antecedência e segurança, um jeito acessível de voltar para casa e retornar à cidade da universidade.**

| | |
|---|---|
| **Contexto** | Estudantes da UFLA em Lavras (MG) que voltam para cidades de origem, sobretudo do Sul de Minas e de Minas Gerais, ao fim da semana, em feriados e nas férias. A ida costuma ser na sexta-feira e a volta no domingo |
| **Frequência esperada** | Semanal ou quinzenal para quem é de cidades próximas; mensal ou em feriados para quem é de mais longe — a validar na Entrega 2 |
| **Como é resolvido hoje** | Ônibus intermunicipal (preço alto e horários fixos), caronas combinadas em grupos de WhatsApp e Facebook, aplicativos genéricos como a BlaBlaCar e o fretamento da Buser (seção 6) |
| **Consequências** | Gasto alto com passagem; tempo perdido procurando carona a cada semana; insegurança ao viajar com desconhecidos; viagens de volta canceladas por falta de opção; para o motorista, carro com lugares vazios e custo de combustível não dividido |
| **Afetados** | Passageiros (estudantes sem carro), motoristas (estudantes e servidores com carro que já fazem o trajeto) e, indiretamente, famílias |

**Por que este e não os outros dois:** o problema se repete toda semana (dá para observar e medir dentro do semestre), o grupo tem acesso direto ao público (colegas de curso, repúblicas e grupos de carona), a solução depende de software como componente central (encontrar pessoas com a mesma rota e horário) e o problema tem hipóteses claras e testáveis. Moradia (problema 2) acontece uma vez por ano por pessoa, o que dificulta observar o problema no período da disciplina; a divisão de contas (problema 3) já tem soluções consolidadas de uso geral.

## 4. Público-alvo preliminar

| | Passageiro | Motorista |
|---|---|---|
| **Quem** | Estudante de graduação da UFLA que não é de Lavras e não tem carro em Lavras | Estudante (ou servidor) com carro que faz o mesmo trajeto com frequência |
| **Características relevantes** | 18 a 24 anos, orçamento apertado, usa o celular para tudo, volta para casa com frequência | Já oferece carona em grupos de mensagens; quer dividir o custo do combustível e dos pedágios |
| **Contexto de uso** | Planejar a volta da semana (quinta ou sexta) e a ida de domingo, no celular | Anunciar a viagem da semana e acertar quem vai, o valor e o ponto de encontro |
| **É usuário?** | Sim | Sim |
| **É cliente ou pagador?** | Hipótese: não paga à plataforma; paga ao motorista a divisão de custos, direto por Pix | Hipótese a investigar: poderia pagar por recursos extras (ex.: viagem recorrente destacada); ou a receita viria de parcerias (DCE, universidade) ou anúncios locais |

O modelo de receita é a maior incerteza do público pagador: a carona só pode **dividir custos**, sem lucro para o motorista (seção 5.4), o que limita quem pode pagar e quanto.

## 5. Evidências secundárias

As fontes abaixo foram consultadas em 29/09/2026.

### 5.1. Estudantes que estudam longe de casa

- **3,8 milhões de brasileiros estudam fora do município onde moram**; entre jovens de 18 a 24 anos, a proporção é de **20,1%** (IBGE, Censo 2022). [Voz da Bahia, 09/10/2025](https://vozdabahia.com.br/censo-2022-38-milhoes-de-brasileiros-estudam-fora-do-municipio-de-origem/)
- Estimativa de mercado de **cerca de 1,5 milhão de universitários morando longe da cidade de origem**, entre mais de 9 milhões de matriculados na graduação (consultoria Brain, não é dado oficial). [Paraná Portal, 13/08/2026](https://www.paranaportal.com/economia/mais-de-15-milhao-de-estudantes-vivem-longe-da-cidade-de-origem-e-mobilidade-universitaria-cresce-no-segundo-semestre/)
- A **UFLA tem 10.430 estudantes de graduação** e registrou recorde de **1.527 matrículas** no ingresso 2026/1. [UFLA, 24/04/2026](https://ufla.br/noticias/ensino/18457-ufla-registra-recorde-historico-de-matriculas-na-graduacao-em-2026-1)
- Em 2020, **85% dos estudantes da UFLA eram de Minas Gerais**, com alunos de mais de 400 localidades (principalmente do Sul de Minas); **3.047 de mais de 11,5 mil eram de Lavras** — ou seja, cerca de **74% vinham de outras cidades**. [Lavras24horas, 21/10/2020, reproduzindo painel da UFLA](https://www.lavras24horas.com.br/portal/painel-mostra-localidade-de-origem-dos-estudantes-da-graduacao-da-ufla/). *Limitação: dado de 2020, e o painel pode medir residência e não naturalidade; a versão atual do painel será consultada na Entrega 2.*

### 5.2. Transporte intermunicipal a partir de Lavras

- A rodoviária de Lavras é atendida por **Gontijo, Gardenia, Sampaio, Transur e Sertaneja/São Cristóvão**. [UFLA — Blog do Calouro](https://ufla.br/calouros/morando-em-lavras/transporte/)
- **Lavras–Belo Horizonte:** passagem de **R$ 110 a R$ 158**, cerca de 4h45 de viagem. [Buson, 2026](https://www.buson.com.br/passagem-de-onibus/lavras-mg/belo-horizonte-mg)
- **Lavras–Varginha:** cerca de 18 ônibus por dia, de 2h a 3h45; preços a partir de R$ 17 (Buser), R$ 64 (Saritur) e R$ 73 (Sul Minas). [CheckMyBus, 2026](https://www.checkmybus.com.br/lavras/varginha)
- Em 2015, grupos de carona de Lavras no Facebook tinham **em média 10 mil membros**, e a carona Lavras–BH custava R$ 35–40, contra R$ 69,14 do ônibus. [Lavras24horas, 18/07/2015](https://www.lavras24horas.com.br/portal/carona-solidaria-muda-relacao-de-usuarios-com-o-transporte-interestadual-em-lavras/). *Dado antigo: mostra que o comportamento existe há anos; o cenário atual será verificado nas entrevistas.*

### 5.3. Mercado de caronas

- A **BlaBlaCar tem 22 milhões de contas no Brasil, seu maior mercado**; no 1º semestre de 2025, as caronas na plataforma cresceram 19% no país. [Bloomberg Línea, 30/10/2025](https://www.bloomberglinea.com.br/tech/blablacar-faz-do-brasil-seu-principal-mercado-e-preve-expansao-em-latam-diz-ceo/)
- Em Minas Gerais, no 1º semestre de 2026, **60% dos usuários da BlaBlaCar tinham entre 18 e 34 anos**, e o estado é o 2º maior mercado da empresa no país. [Diário do Comércio, 23/08/2026](https://diariodocomercio.com.br/economia/economia-carona-compartilhada-minas-gerais/)

### 5.4. Aspecto legal: carona × transporte remunerado

- O Código de Trânsito Brasileiro (art. 231, VIII) proíbe transportar pessoas de forma remunerada sem licença. [Lei 9.503/1997](https://www.planalto.gov.br/ccivil_03/leis/l9503.htm)
- O **DER-MG trata carona entre desconhecidos como transporte clandestino**: foram **1.121 autuações em 2025** e 520 de janeiro a maio de 2026, cada uma com multa de **R$ 5.789,90** e apreensão do veículo. Em junho de 2026, uma liminar do TJMG suspendeu as multas aplicadas a usuários da BlaBlaCar, entendendo que se trata de divisão de custos; não há decisão definitiva. [Rede 98, 2026](https://rede98.com.br/noticias/minas-gerais/der-intensifica-combate-a-caronas-irregulares-e-embate-com-blablacar-vai-parar-na-justica/)
- No Paraná, uma liminar de dezembro de 2024 chegou a proibir a BlaBlaCar por **"rotas repetidas"** e **"atividade habitual"**. [Gazeta do Povo](https://www.gazetadopovo.com.br/parana/justica-proibe-operacao-de-aplicativo-de-caronas-blablacar-no-parana/)

**Leitura do grupo:** a legislação é o **principal risco do empreendimento**. Viagens recorrentes na mesma rota — justamente o que torna a ideia útil para estudantes — são o critério usado por fiscalização e Justiça para caracterizar transporte irregular. Qualquer proposta precisa garantir que a carona seja apenas **divisão de custos**, e esse risco precisa ser investigado com os próprios motoristas na Entrega 2.

## 6. Soluções atuais

| Solução | Tipo | Como resolve | Limitações percebidas |
|---|---|---|---|
| **Ônibus intermunicipal** (Gontijo, Gardenia, Saritur, Sul Minas…) | Concorrente indireto | Linhas regulares a partir da rodoviária de Lavras | Preço alto para trajetos longos (R$ 110–158 até BH); horários fixos; nem toda cidade pequena é atendida |
| **Grupos de carona no WhatsApp e Facebook** | Alternativa manual | Motoristas e passageiros publicam mensagens de "ofereço" e "procuro" | Mensagens se perdem; sem filtro por rota ou data; sem identificação de quem é quem; valor e vaga combinados no privado |
| **BlaBlaCar** | Concorrente direto | Aplicativo nacional de caronas com divisão de custos | Público geral, sem foco universitário nem verificação de vínculo com a faculdade; termos preveem taxa de serviço; alvo de disputas judiciais |
| **Buser** | Concorrente indireto | Fretamento colaborativo de ônibus; em 2026 comprou duas viações | Atende rotas de maior demanda; a partir de R$ 17 em Lavras–Varginha, mas não cobre toda cidade de origem; também enfrenta disputas com a ANTT |
| **Apps de carona universitária** (Caronaê/UFRJ, Carona Phone/UnB, WePool/FECAF) | Concorrentes diretos em outras universidades | Carona restrita à comunidade de uma universidade | Caronaê está inativo desde 2020; os demais são restritos às próprias universidades e não se sabe se ainda operam |
| **Waze Carpool** | Concorrente extinto | Carona para deslocamentos casa–trabalho | Encerrado no mundo todo em 2022 |
| **Pontos de carona da UFLA** | Alternativa institucional | Pontos físicos de carona no câmpus e na cidade | Voltados a trajetos locais, não intermunicipais |

Fontes: as da seção 5, além de [Caronaê](https://caronae.org/), [O Tempo, 30/03/2026 (Buser)](https://www.otempo.com.br/economia/2026/3/30/buser-compra-duas-viacoes-tradicionais-que-atendem-a-minas-sao-paulo-e-goias) e [termos da BlaBlaCar](https://legal.blablacar.com/pt-br/terms-and-conditions/). A análise completa de concorrentes (com modelo de receita, preço e funcionalidades) fica para a Entrega 2.

## 7. Hipóteses iniciais

| # | Tipo | Hipótese | Como será testada (Entrega 2) |
|---|---|---|---|
| H1 | Problema | Estudantes da UFLA que não são de Lavras voltam para casa pelo menos duas vezes por mês e, na maioria das vezes, têm dificuldade de encontrar transporte no dia e horário que querem | Relatos da última viagem: quando foi, como resolveu, quanto tempo levou |
| H2 | Cliente | Os mais afetados são estudantes sem carro de cidades a até cerca de 300 km; do outro lado, há motoristas que fazem a mesma rota toda semana e já oferecem carona | Perfil dos entrevistados e frequência das viagens |
| H3 | Necessidade | O que falta não é "mais uma lista de caronas", e sim **confiança** (saber quem é o motorista ou passageiro), **previsibilidade** (horário fixo semanal) e **preço combinado antes** | O que foi mais difícil nas últimas viagens e o que faria mudar da solução atual |
| H4 | Valor | Um lugar organizado por rota, com viagens semanais recorrentes e identificação por vínculo com a universidade, reduz o tempo de busca e a insegurança em relação aos grupos de mensagens | Critérios de escolha e insatisfações com as alternativas atuais |
| H5 | Risco | Motoristas estão dispostos a anunciar viagens recorrentes mesmo conhecendo o risco de fiscalização, desde que o valor seja claramente divisão de custos | Percepção de risco e experiências com fiscalização |
| H6 | Receita | Passageiros não aceitariam pagar taxa à plataforma; se houver pagador, ele está entre os motoristas ou parceiros institucionais | "Você já pagou para resolver isso?", sem apresentar a solução |

## 8. Plano para a Entrega 2

| | |
|---|---|
| **Quem será entrevistado** | Passageiros (estudantes da UFLA de outras cidades, sem carro) e motoristas (estudantes ou servidores que oferecem carona) |
| **Como encontrar** | Grupos de carona de Lavras, repúblicas, DCE e centros acadêmicos, colegas de cursos com muitos alunos de fora |
| **Quantidade** | 10 entrevistas semiestruturadas (2 por integrante: cerca de 6 passageiros e 4 motoristas), complementadas por um questionário curto — acima do mínimo de 8 interações e 5 entrevistas |
| **Registro** | Anotações ou gravação autorizada, guardadas em `trabalho-pratico/pesquisa/entrevistas/`, sem dados pessoais desnecessários |

**Perguntas iniciais** (baseadas no Anexo B do enunciado; o roteiro final é a issue [#30](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/30)):

1. Conte como costuma ser a sua ida para casa e a volta para Lavras.
2. Quando foi a última vez que você foi para casa? Como foi?
3. Como você conseguiu o transporte? Quanto tempo levou para resolver?
4. O que foi mais difícil?
5. Quanto você gastou? Isso pesa no seu orçamento?
6. Com que frequência você faz esse trajeto?
7. Já deixou de ir ou voltar por falta de transporte? O que aconteceu?
8. O que funciona bem nos grupos de carona, na BlaBlaCar ou no ônibus? E o que funciona mal?
9. Já teve alguma situação de insegurança ou problema com uma carona?
10. (Motoristas) Como você decide quem leva e quanto cobra? Já se preocupou com fiscalização?
11. Você já pagou para resolver esse problema de outra forma?
12. O que faria você mudar da forma como resolve hoje?

**Cronograma e responsabilidades:**

| Atividade | Responsável | Prazo | Issue |
|---|---|---|---|
| Roteiro final e recrutamento | Carlos | 02/10 | [#30](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/30) |
| Entrevistas (2 cada) | Todos | 03/10 a 10/10 | [#31](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/31) a [#35](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/35) |
| Análise de ≥ 5 concorrentes | Gabriel | 10/10 | [#37](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/37) |
| Síntese, padrões e personas | Thales | 12/10 | [#36](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/36) |
| Documento da Entrega 2 e decisão | Maike | 13/10 | [#38](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/38) |
| Revisão dos requisitos com as evidências | Todos | 13/10 | [#12](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/12) |

A divisão das tarefas está registrada no [board do projeto](https://github.com/users/mateus-vitor-ferreira-dev/projects/6), com responsável, prazo e situação de cada atividade.
