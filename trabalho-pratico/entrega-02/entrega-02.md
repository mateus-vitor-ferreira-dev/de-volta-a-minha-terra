---
projeto: De volta à minha terra
tipo: entrega 2 — validação do problema, clientes e mercado
data: 13/10/2026
---

# Entrega 2 — Validação do problema, clientes e mercado

**Disciplina:** Empreendedorismo em Sistemas de Informação — Prof. Johnatan Oliveira — UFLA, 2026/2

**Data de entrega:** 13/10/2026

| Integrante |
|---|
| Mateus Vitor Ferreira |
| Thales Maia Mendonca Negrao |
| Carlos Eduardo Oliveira Ferreira Santos |
| Gabriel Luis Moreira Cantanhede |
| Maike Gabriel Rosa |

- **Repositório:** https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra
- **Board de atividades:** https://github.com/users/mateus-vitor-ferreira-dev/projects/6
- **Evidências brutas:** fichas das entrevistas em `trabalho-pratico/pesquisa/entrevistas/` e respostas do questionário em `trabalho-pratico/pesquisa/questionario/`

## Resumo

Ouvimos **6 estudantes em entrevistas semiestruturadas** e recebemos **28 respostas a um questionário** (26 do público-alvo), entre 01/10 e 13/10/2026. São **32 interações registradas**, de pelo menos 27 pessoas diferentes, acima do mínimo de 8 interações e 5 entrevistas (seção 15.2).

- O problema existe, mas não do jeito que imaginamos. Quase ninguém deixa de ir para casa; **81% passaram por alguma dificuldade na última viagem**, e a principal é **achar um horário que sirva (42%)**, não a falta total de transporte.
- **69% foram de carona.** O canal principal é o grupo de WhatsApp ou Facebook (35%), seguido da BlaBlaCar (27%). **Mesmo quem usou aplicativo marcou o horário como dificuldade (6 de 7).**
- As pessoas escolhem a carona por **afinidade com quem leva, horário e preço**. A confiança é resolvida pela rede de conhecidos, e não aparece como queixa.
- Passageiros **já pagam por aplicativo**. A hipótese de que não aceitariam taxa (H6) foi **rejeitada**.

**Decisão: prosseguir com ajustes** (seção 18).

## 1. Objetivo da validação

Responder à pergunta da Entrega 2: **os estudantes da UFLA que moram longe de casa realmente têm dificuldade para ir e voltar, e consideram isso relevante?** Na prática, queríamos saber:

- com que frequência viajam, como conseguem o transporte e quanto gastam;
- o que dá trabalho, e se já deixaram de ir por falta de transporte;
- como escolhem entre as opções e se já pagam por algum serviço;
- quem é mais afetado: passageiro ou motorista, perto ou longe.

Com isso, testar as seis hipóteses da Entrega 1 e decidir se o projeto segue, muda ou para.

## 2. Hipóteses testadas

As hipóteses são as da Entrega 1 (seção 7), sem alteração:

| # | Tipo | Hipótese |
|---|---|---|
| H1 | Problema | Estudantes da UFLA que não são de Lavras voltam para casa pelo menos duas vezes por mês e, na maioria das vezes, têm dificuldade de encontrar transporte no dia e horário que querem |
| H2 | Cliente | Os mais afetados são estudantes sem carro de cidades a até cerca de 300 km; do outro lado, há motoristas que fazem a mesma rota toda semana e já oferecem carona |
| H3 | Necessidade | O que falta é **confiança**, **previsibilidade** (horário fixo) e **preço combinado antes**, não "mais uma lista de caronas" |
| H4 | Valor | Um lugar organizado por rota, com viagens recorrentes e identificação por vínculo com a universidade, reduz o tempo de busca e a insegurança |
| H5 | Risco | Motoristas anunciam viagens recorrentes mesmo conhecendo o risco de fiscalização, desde que o valor seja divisão de custos |
| H6 | Receita | Passageiros não aceitariam pagar taxa à plataforma |

## 3. Método

Usamos dois instrumentos, um complementando o outro:

| | Entrevistas semiestruturadas | Questionário |
|---|---|---|
| **Para quê** | Ouvir o que aconteceu de verdade na última viagem, com as palavras da pessoa | Medir a frequência dos comportamentos num grupo maior e recrutar entrevistados |
| **Como** | Conversa por chamada de 3 a 6 minutos, guiada pelo roteiro da seção 5, com áudio gravado mediante consentimento. As anotações eram feitas numa folha de entrevista no celular, que gera a ficha do participante | Google Forms "Como você volta para casa?", com 7 perguntas fechadas e uma pergunta de filtro ("Você estuda na UFLA e é de outra cidade?") |
| **Quando** | 13/10/2026 | 01/10 a 13/10/2026 |
| **Quem conduziu** | Carlos (P01 a P04 e P06) e Mateus (P05) | Divulgado pelo grupo em grupos de carona, repúblicas e turmas |
| **Quantidade** | 6 entrevistas | 28 respostas, 26 dentro do público-alvo |
| **Registro** | Uma ficha anonimizada por participante (`participante-01.md` a `participante-06.md`). O áudio fica fora do repositório | Planilha de respostas, transcrita sem nome e sem contato em `respostas.csv` |

**Como analisamos.** As respostas fechadas do questionário foram contadas e cruzadas (frequência × dificuldade, distância × dificuldade, meio de transporte × gasto) por um script versionado, `entrega-02/fontes/analise.py`. Qualquer pessoa pode refazer as contas. As entrevistas foram lidas lado a lado, pergunta por pergunta, para achar o que se repete. Cada hipótese foi confrontada com as duas fontes. Quando a marcação do entrevistador na ficha diverge do que a resposta registra, a análise segue a resposta e aponta a divergência (seção 10).

**Limitações que pesam na leitura:**

1. **Fizemos 6 das 10 entrevistas planejadas.** As 5 que cabiam ao Gabriel (issue #34) não foram feitas até a data da entrega. Por isso só 2 entrevistados são motoristas.
2. **As entrevistas foram curtas** (3 a 6 minutos) e quatro das seis respostas ficaram resumidas pelo entrevistador. Não há citações literais registradas.
3. **A amostra das entrevistas é concentrada:** 4 dos 6 entrevistados são de Guapé (MG) e parecem fazer parte do mesmo círculo.
4. **Pode haver sobreposição** entre entrevistados e questionário. As linhas 24 a 28 da planilha foram enviadas em 13/10, entre 16h14 e 16h25, no dia das entrevistas, e duas delas são de quem vai de carro próprio, como os dois motoristas entrevistados. Por isso contamos "pelo menos 27 pessoas", e não 32.
5. **O questionário foi transcrito de capturas de tela** da planilha (que é privada). Só as colunas A a G foram transcritas, e 6 células da pergunta sobre dificuldades estavam cortadas. Por isso as contagens de "vaga em cima da hora" e "combinar encontro" são mínimas. A pergunta "deixou de ir para casa nos últimos 3 meses?" e as perguntas para motoristas ficaram nas colunas seguintes e não entram nesta análise.
6. **26 respostas não formam uma amostra representativa.** Os percentuais servem para comparar grupos e indicar tendências, não para estimar a população da UFLA.

## 4. Perfil dos participantes

### 4.1. Entrevistados

| Participante | Papel | Curso | Origem | Viaja a cada | Entrevistador | Duração |
|---|---|---|---|---|---|---|
| P01 | Passageiro | Engenharia Florestal | Guapé (MG) | 15 dias | Carlos | 5 min |
| P02 | Passageiro | Engenharia de Controle e Automação | Guapé (MG) | 15 dias | Carlos | 4 min |
| P03 | Motorista | Engenharia Civil | Cambuquira (MG) | 15 dias | Carlos | 4 min |
| P04 | Motorista | Engenharia Ambiental | Guapé (MG) | 20 dias | Carlos | 4 min |
| P05 | Passageiro | Sistemas de Informação | Guapé (MG), 150 km | 15 dias | Mateus | 3 min |
| P06 | Passageiro | Engenharia Ambiental | Osasco (SP), 400 km | 2 meses (feriados) | Carlos | 6 min |

São 4 passageiros e 2 motoristas, de 5 cursos e 3 cidades de origem. Todos são estudantes da UFLA de fora de Lavras e nenhum é integrante do grupo.

### 4.2. Respondentes do questionário

Das 28 respostas, 2 marcaram que não são estudantes da UFLA de outra cidade e foram descartadas. Entre as 26 válidas:

![Distância de Lavras até a cidade de origem](fontes/graficos/distancia.svg)

![Com que frequência vai para a sua cidade](fontes/graficos/frequencia.svg)

- **77% moram a até 300 km** de Lavras, e metade a até 100 km.
- **54% viajam pelo menos duas vezes por mês** (toda semana ou a cada 15 dias). O caso mais comum é viajar a cada 15 dias (38%).

## 5. Roteiro utilizado

### 5.1. Entrevista (até 5 minutos)

O roteiro foi construído sem perguntas indutivas: pergunta pelo passado ("da última vez…") e **não apresenta o aplicativo**. Se a pessoa perguntar, ele só é mencionado no fim.

> **Abertura:** "É para um trabalho da UFLA sobre como os estudantes voltam para casa. São 5 minutinhos, sem anotar seu nome. Posso gravar o áudio só para não esquecer?"

| # | Pergunta | Itens da seção 15.4 que cobre |
|---|---|---|
| 1 | Me conta da última vez que você foi para casa: como você foi e como achou esse transporte? | situação real, comportamento atual, ferramentas, esforço |
| 2 | O que foi mais difícil? | intensidade, insatisfação com as alternativas |
| 3 | Com que frequência você viaja? Já quis ir e não conseguiu? | frequência, consequências |
| 4 | Quando tem mais de uma opção, o que faz você escolher uma? | critérios de escolha |
| 5 | Já pagou algum serviço ou aplicativo para resolver isso? | custo |
| — | *Só para quem dirige:* Como você acha quem vai com você e define quanto cada um paga? | comportamento atual do motorista |
| — | *Para fechar:* Conhece mais alguém que viaja muito ou dá carona? | recrutamento por indicação |

### 5.2. Questionário

1. Você estuda na UFLA e é de outra cidade? *(filtro)*
2. Qual a distância de Lavras até a sua cidade?
3. Com que frequência você vai para a sua cidade?
4. Da última vez que você foi para casa, como você foi?
5. O que deu trabalho nessa viagem? *(várias respostas)*
6. Quanto você gastou só na ida?
7. Nos últimos 3 meses, você deixou de ir para casa por não achar transporte?
8. Você tem carro em Lavras? Se tem: como acha quem vai junto e como fica o valor de cada um?
9. Toparia uma conversa de 5 minutos? *(se sim, deixa o primeiro nome e o WhatsApp, que são apagados no fim do trabalho)*

O roteiro completo, o texto de consentimento e o script que cria o formulário estão em `trabalho-pratico/pesquisa/entrevistas/kit/`.

## 6. Síntese das entrevistas

**P01 — passageiro, Guapé, a cada 15 dias.** Voltou com o amigo que mora com ele. Diz que geralmente não tem dificuldade e que nunca ficou sem ir: "sempre achou carona". Escolhe por quem está oferecendo e dá preferência a quem já conhece. Já usou serviço pago.

**P02 — passageiro, Guapé, a cada 15 dias.** Foi de carona com um conhecido. Não teve dificuldade porque já viaja com frequência com a mesma pessoa, mas **já ficou sem vaga por causa de datas**. Escolhe por afinidade e horário. Nunca pagou serviço ou aplicativo.

**P03 — motorista, Cambuquira, a cada 15 dias.** A dificuldade foi a estrada ruim. **Já deixou de ir por não achar carona para a sua cidade.** Escolhe por horário e preço, já usou a BlaBlaCar e define o preço pelo trajeto e pelo gasto da viagem.

**P04 — motorista, Guapé, a cada 20 dias.** Foi dirigindo o próprio carro. As dificuldades são a distância e a organização das datas. Nunca deixou de ir. Quem vai com ele são amigos que entram em contato, atendidos por ordem de contato, e os custos são divididos igualmente. Já pagou serviço.

**P05 — passageiro, Guapé, a cada 15 dias.** Achou a carona num grupo de WhatsApp. A dificuldade foi **conseguir vaga e acertar a data**. Nunca deixou de ir. Escolhe por afinidade com o motorista e preço. Já pagou serviço.

**P06 — passageiro, Osasco (SP), a cada dois meses, nos feriados.** Foi de ônibus, "demorado e desconfortável". Diz não ter insatisfação, mas **já deixou de ir por causa do preço**. Escolhe pelo valor, pelo horário e pela data. Nunca usou aplicativo. Não conhece carona para Osasco, só grupos para a capital paulista.

### 6.1. Visão agrupada

| Tema | P01 | P02 | P03 | P04 | P05 | P06 |
|---|---|---|---|---|---|---|
| Meio na última viagem | Carona (amigo) | Carona (conhecido) | — | Carro próprio | Carona (grupo WhatsApp) | Ônibus |
| Dificuldade relatada | Nenhuma | Nenhuma | Estrada ruim | Distância, datas | Vaga e data | Nenhuma ("demorado e desconfortável") |
| Já deixou de ir ou ficou sem vaga? | Não | **Sim, datas** | **Sim, sem carona** | Não | Não | **Sim, preço** |
| Critério de escolha | Conhecer quem leva | Afinidade, horário | Horário, preço | Ordem de contato | Afinidade, preço | Valor, horário, data |
| Já pagou serviço ou aplicativo? | Sim | Não | Sim (BlaBlaCar) | Sim | Sim | Não |

## 7. Evidências da realização

| Evidência | Onde está |
|---|---|
| 6 fichas de entrevista, com data, entrevistador, formato, duração, consentimento e gravação | `trabalho-pratico/pesquisa/entrevistas/participante-01.md` a `participante-06.md` |
| Áudio das 6 entrevistas, gravado com consentimento | Guardado pelos entrevistadores fora do repositório (seção 22 do enunciado) e disponível ao professor se solicitado |
| Respostas do questionário, sem nome e sem contato | `trabalho-pratico/pesquisa/questionario/respostas.csv` |
| Roteiro, folha de entrevista e script do formulário | `trabalho-pratico/pesquisa/entrevistas/kit/` |
| Script da análise e gráficos | `trabalho-pratico/entrega-02/fontes/analise.py` e `fontes/graficos/` |
| Tarefas e responsáveis | Issues #30, #33, #34, #36, #37 e #38 no board |

Capturas da planilha de respostas em 13/10/2026 (colunas A a G; as colunas com nome e WhatsApp não aparecem):

![Planilha de respostas, linhas 2 a 24](fontes/evidencias/planilha-linhas-02-a-24.png)

![Planilha de respostas, linhas 13 a 29](fontes/evidencias/planilha-linhas-13-a-29.png)

## 8. Principais achados

![Como foi para casa da última vez](fontes/graficos/meio.svg)

![O que deu trabalho nessa viagem](fontes/graficos/dificuldades.svg)

*\* Contagem mínima: 6 células estavam cortadas na captura (seção 3).*

1. **A dificuldade é comum, mas raramente impede a viagem.** No questionário, 21 de 26 (81%) marcaram alguma dificuldade na última viagem. Nas entrevistas, 3 de 6 já ficaram sem vaga ou deixaram de ir (P02, P03, P06), e os outros 3 dizem que "sempre acham" um jeito.
2. **O horário é o maior problema.** "Achar um horário que servisse" foi a dificuldade mais marcada (11 de 26), à frente do preço (7). Nas entrevistas, aparecem "datas" (P02, P04) e "vaga e data" (P05).
3. **Aplicativo não resolve o horário.** Dos 7 que foram por BlaBlaCar ou outro aplicativo, **6 marcaram o horário como dificuldade**. Ter um aplicativo genérico não basta quando a oferta para a rota é pequena.
4. **A carona domina, e o grupo de WhatsApp ainda é o canal principal.** Foram de carona 18 de 26 (69%): 9 por grupo de WhatsApp ou Facebook, 7 por aplicativo e 2 com amigos. Entre os 6 entrevistados, 3 foram de carona, sempre com conhecidos ou pelo grupo.
5. **Quem mora longe tem outra dor: o preço.** Todos os 6 respondentes acima de 300 km tiveram dificuldade, e 3 dos 5 que foram de ônibus marcaram o preço. P06 (400 km) deixou de ir por causa do preço e só viaja nos feriados.
6. **O gasto típico é de R$ 30 a R$ 60 por trecho** (14 de 26). Quem vai de ônibus para mais longe gasta mais de R$ 100.
7. **Quem tem carro não sente o problema.** Os 2 respondentes que foram de carro próprio marcaram "nada, foi tranquilo". Os motoristas entrevistados levam amigos que os procuram e dividem os custos (P04) ou cobram pelo gasto do trajeto (P03).
8. **Confiança se resolve pela rede de conhecidos.** Três entrevistados escolhem por afinidade ou por já conhecer quem leva (P01, P02, P05), e só 5 de 26 marcaram "achar alguém confiável" como dificuldade.

![Quanto gastou só na ida](fontes/graficos/gasto.svg)

## 9. Padrões identificados

| Padrão | Evidência |
|---|---|
| **Viagem quinzenal e em rotina.** O público típico volta a cada 15 dias, muitas vezes com a mesma pessoa | 5 de 6 entrevistados viajam a cada 15 ou 20 dias; 38% do questionário viaja a cada 15 dias; P02 "viaja com frequência com a mesma pessoa" |
| **O problema é encaixar a data, não achar "algum" transporte** | Horário é a dificuldade nº 1 (42%); "datas" aparece em P02, P04 e P05 |
| **Rede de conhecidos como filtro de confiança** | P01, P02 e P05 escolhem por conhecer ou ter afinidade; P04 leva quem entra em contato |
| **Dois mundos por distância.** Até 300 km a solução é carona e a dor é o horário; acima de 300 km, a solução é ônibus e a dor é o preço | Questionário: entre os 6 acima de 300 km, 4 foram de ônibus ou têm o preço como dificuldade; P06 |
| **Divisão de custos já é a norma entre motoristas** | P03 calcula pelo trajeto e gasto; P04 divide igualmente; gasto típico de R$ 30 a R$ 60 |
| **Pagar por aplicativo é normal** | 7 de 26 usaram aplicativo na última viagem; 4 de 6 entrevistados já pagaram serviço ou aplicativo |

## 10. Hipóteses confirmadas

**H1 (problema) — confirmada com ajuste.** A frequência se confirma: 54% do questionário e 4 de 6 entrevistados viajam pelo menos duas vezes por mês (P04 vai a cada 20 dias e P06, a cada dois meses). A dificuldade também: entre os que viajam duas ou mais vezes por mês, **10 de 14 tiveram dificuldade (71%), ou 10 de 12 (83%) sem contar os 2 que vão de carro próprio**. O ajuste está no tipo de dificuldade: não é "não encontrar transporte", e sim **não encontrar no dia e no horário que precisa**. A maioria acaba indo, às vezes no horário que não queria.

**H2 (cliente) — confirmada com ajuste.** O público está perto: 77% moram a até 300 km. Quem tem carro não sente o problema (os 2 de carro próprio marcaram "nada"). Do outro lado, os dois motoristas entrevistados de fato levam gente com frequência. O ajuste: quem mora a mais de 300 km também sofre (6 de 6 com dificuldade), mas com outro problema, o preço do ônibus. Esse grupo fica fora do foco inicial (seção 15).

## 11. Hipóteses enfraquecidas

**H3 (necessidade) — dividida.** Das três partes:

- **Previsibilidade de horário: confirmada.** É a dificuldade mais citada (42%) e atinge até quem usa aplicativo (6 de 7).
- **Confiança: enfraquecida como dor e confirmada como critério.** Só 19% marcaram "achar alguém confiável". Mas as pessoas **escolhem** por afinidade e por conhecer quem leva: a confiança importa, só que hoje é resolvida pela rede de amigos e não é sentida como problema.
- **Preço combinado antes: sem evidência.** Ninguém citou combinar preço como dificuldade. Os motoristas já usam regras simples (dividir igualmente, cobrar pelo gasto).

**H4 (valor) — sem evidência direta, com indícios favoráveis.** Por método, o roteiro **não apresentou a solução**, então não há como dizer se "um lugar organizado por rota" seria usado. Os indícios a favor: a dor nº 1 é horário e data; o canal atual (grupo de mensagens) é desorganizado; P03 não acha carona para a cidade dele; e as viagens são quinzenais e repetidas, o que combina com viagens recorrentes. Os entrevistadores marcaram "confirma" em 5 fichas, mas sem uma fala do participante sobre a solução. H4 continua aberta e passa a ser a hipótese do MVP (Entrega 3).

**H5 (risco) — não testada.** Só 2 motoristas foram entrevistados e nenhum foi perguntado sobre fiscalização. O que apareceu foi a prática de **dividir custos** (P03, P04), que é a condição da hipótese. O risco legal, o principal da Entrega 1, **continua sem evidência primária** e precisa ser investigado com mais motoristas.

## 12. Hipóteses rejeitadas

**H6 (receita): "passageiros não aceitariam pagar taxa à plataforma" — rejeitada.** O comportamento atual contradiz a hipótese: 7 de 26 respondentes foram por aplicativo de carona na última viagem, e a própria BlaBlaCar já testa uma taxa de serviço para o passageiro nas caronas no Brasil (seção 17). Além disso, 4 dos 6 entrevistados dizem já ter pago serviço ou aplicativo, incluindo P03 ("já, blablacar"). A ressalva: "pagar serviço" não detalha quanto nem para quem. O que fica rejeitado é a ideia de que o passageiro **nunca** pagaria. Quanto ele aceitaria pagar é uma pergunta para a Entrega 3.

> **Divergência com as fichas.** Nas fichas, os entrevistadores marcaram H6 como "confirma" em 4 casos. A marcação foi feita durante a conversa e reflete a impressão do entrevistador, não a resposta registrada à pergunta 5. Também foram revistas as marcações de P06 em H1 (viaja a cada dois meses), H2 (mora a 400 km) e H5 (é passageiro): a análise segue as respostas.

| Hipótese | Marcações nas fichas (C / E / não apareceu) | Resultado da análise |
|---|---|---|
| H1 | 2 / 4 / 0 | Confirmada com ajuste |
| H2 | 5 / 0 / 1 | Confirmada com ajuste |
| H3 | 1 / 2 / 3 | Dividida: horário confirmado, confiança enfraquecida, preço sem evidência |
| H4 | 5 / 0 / 1 | Sem evidência direta |
| H5 | 4 / 0 / 2 | Não testada |
| H6 | 4 / 0 / 2 | Rejeitada |

## 13. Comportamento atual dos participantes

- **Como acham transporte:** carona em grupo de WhatsApp ou Facebook (35%), BlaBlaCar ou outro aplicativo (27%), ônibus (19%), amigo ou conhecido (8%). Os entrevistados que vão de carona viajam com amigos, conhecidos ou "a mesma pessoa" de sempre.
- **Como escolhem:** afinidade ou conhecer quem leva (P01, P02, P05), horário (P02, P03, P06), preço (P03, P05, P06), ordem de contato (P04).
- **Quanto gastam:** R$ 30 a R$ 60 por trecho é o caso mais comum (54%). Ônibus de longa distância passa de R$ 100.
- **Como os motoristas se organizam:** os passageiros chegam por contato direto de amigos, e o valor é a divisão do gasto (igual para todos ou pelo trajeto).
- **Quando não dá:** ficam sem vaga numa data (P02), deixam de ir (P03, P06) ou vão de ônibus, mais caro e "demorado e desconfortável" (P06).

## 14. Definição revisada do problema

**Entrega 1:** estudantes que estudam longe da cidade natal têm dificuldade de encontrar, com antecedência e segurança, um jeito acessível de voltar para casa e retornar.

**Revisada:** **estudantes da UFLA de cidades a até cerca de 300 km, que voltam para casa a cada 15 dias, têm dificuldade de encontrar uma carona no dia e no horário que precisam.** A oferta existe, mas está espalhada em grupos de mensagens e em aplicativos genéricos, com pouca oferta por rota. Quem está fora da rede de conhecidos do motorista fica sem vaga, muda a data ou paga mais caro no ônibus.

O que mudou: a **segurança** sai do centro (as pessoas resolvem isso escolhendo conhecidos), e o **horário e a data** entram no lugar. O problema passa a ser de **encontro entre oferta e demanda na mesma rota e na mesma data**, não de falta de transporte.

## 15. Público-alvo revisado

| | Antes (Entrega 1) | Agora |
|---|---|---|
| **Passageiro (usuário principal)** | Estudante da UFLA de outra cidade, sem carro em Lavras | Estudante da UFLA **sem carro**, de cidade **a até cerca de 300 km**, que viaja **a cada 15 dias ou toda semana** e hoje depende de grupo de WhatsApp ou de aplicativo genérico |
| **Motorista (usuário que gera a oferta)** | Estudante ou servidor com carro que faz o trajeto | Estudante com carro que já leva amigos e **divide o custo**; hoje só alcança quem é da rede dele |
| **Fora do foco inicial** | — | Quem mora a mais de 300 km e vai de ônibus nos feriados: a dor é o preço, e a carona de longa distância tem menos oferta |
| **Pagador** | Hipótese: motorista ou parceiros, nunca o passageiro | **Em aberto.** O passageiro já paga taxa a aplicativos (H6 rejeitada); o modelo de receita volta para a Entrega 3 |

## 16. Perfis representativos

Os perfis abaixo **não são pessoas inventadas**. Cada um agrupa participantes reais, indicados na última linha.

| | Perfil A — passageiro quinzenal da região | Perfil B — motorista que divide custos | Perfil C — estudante de longe que vai nos feriados |
|---|---|---|---|
| **Quem é** | Sem carro, cidade a até 300 km, viaja a cada 15 dias | Tem carro, viaja a cada 15 a 20 dias, leva amigos | Cidade a mais de 300 km, viaja a cada um ou dois meses |
| **Como resolve hoje** | Grupo de WhatsApp, BlaBlaCar ou carona com o mesmo conhecido | Amigos entram em contato; divide gasolina e trajeto | Ônibus |
| **O que dá trabalho** | Achar vaga no horário e na data que precisa | Organizar datas; achar passageiros para a cidade dele | Preço; viagem longa e desconfortável |
| **Como escolhe** | Afinidade com quem leva, horário, preço | Ordem de contato | Valor, horário, data |
| **Gasto por trecho** | R$ 30 a R$ 60 | Divide o custo da viagem | Mais de R$ 100 |
| **Baseado em** | P01, P02, P05; 18 respondentes que foram de carona | P03, P04; 2 respondentes de carro próprio | P06; 6 respondentes acima de 300 km |

O **Perfil A** é o usuário prioritário. O **Perfil B** é indispensável, porque sem motorista não há oferta. O **Perfil C** fica para depois.

## 17. Análise de concorrentes

Pesquisa feita na web em 13/10/2026. Os preços são os que as páginas mostravam no dia ("a partir de" ou média), e variam com data e antecedência. Os links estão na lista de fontes, no fim desta seção. **Não dizemos que não há concorrentes:** a carona entre estudantes concorre com pelo menos cinco alternativas em uso.

### 17.1. Tabela comparativa

| Alternativa | Tipo | Acesso | Modelo de receita | Preço (a partir de Lavras) | Ponto forte | Limitação |
|---|---|---|---|---|---|---|
| **Grupos de WhatsApp e Facebook** | Alternativa manual | WhatsApp e Facebook, por convite | Nenhum | Gratuito; valor combinado entre as pessoas | Custo zero, é onde a demanda já está, confiança por indicação | Mensagens se perdem; sem filtro por rota ou data; sem reserva |
| **BlaBlaCar** | Concorrente direto | App e site | Taxa de serviço do passageiro (nas caronas no Brasil, em teste para viagens acima de 75 km) e venda de passagens de ônibus | Valor definido pelo motorista; percentual da taxa não divulgado | Escala (22 milhões de contas no Brasil), verificação de perfil, pagamento integrado | Pouca oferta em rotas pequenas; conflito com o DER-MG (liminar provisória); sem vínculo universitário |
| **Buser** | Concorrente indireto | App e site | Intermediação, sem taxa de serviço | Varginha R$ 16,90 · BH R$ 37,90 · São Paulo R$ 65,90 | Muito barato e atende Lavras | Poucos destinos e horários; embarque no Posto Trevão; Lei mineira 23.941/2021 restringe o modelo |
| **Ônibus regular** (Saritur, Sul Minas, Serro, UTIL) | Concorrente indireto | Rodoviária, sites e revendedores | Venda de passagens | Varginha R$ 55 · BH R$ 61 · São Paulo R$ 118,90 a R$ 375,99 · Guapé sem linha direta | Regular, autorizado e previsível | Caro para o estudante; baldeação para cidades pequenas (Guapé: cerca de 4h25, via Boa Esperança) |
| **Apps de carona universitária** (Caronaê, Carona Phone, WePool, Zumpy) | Diretos, em outro nicho | App restrito à instituição ou à empresa | Sem fins lucrativos, publicidade ou contrato B2B | Gratuito para o usuário | Confiança pelo vínculo institucional | Foco no trajeto urbano até o campus; Caronaê parou em 2020; os demais sem operação confirmada em 2026 |
| **Waze Carpool** | Indireto, encerrado | App | Repasse por viagem | R$ 4 a R$ 25 (quando ativo) | Integrado ao Waze | Encerrado no mundo todo em 2022, por baixa demanda |

### 17.2. Análise de cada alternativa

**Grupos de carona no WhatsApp e no Facebook — o principal concorrente real.**
- **Solução e público:** grupos informais em que motoristas postam "vou para X no dia Y" e estudantes e moradores da região respondem.
- **Problema e funcionalidades:** achar carona barata com gente conhecida ou indicada, com mensagem livre, contato direto e pagamento combinado à parte (Pix ou dinheiro).
- **Acesso, receita e preço:** entrada por convite ou link, sem receita, e uso gratuito.
- **Pontos fortes:** custo zero e confiança por indicação.
- **Limitações:** não há busca por rota ou data, reserva nem histórico, e os grupos são fragmentados por cidade.
- **Na nossa pesquisa:** 9 de 26 respondentes acharam a última carona assim, e P05 também. Não encontramos grupo público de Lavras ou da UFLA indexado na web: são grupos fechados.
- **Oportunidade:** manter o que funciona (afinidade, rede da UFLA, Pix direto) e acrescentar o que falta, ou seja, busca por rota e data e reserva de vaga.

**BlaBlaCar.**
- **Solução e público:** plataforma nacional que liga motoristas com lugar sobrando a passageiros do mesmo trajeto, para quem viaja entre cidades em geral, sem recorte universitário.
- **Funcionalidades:** busca por origem, destino e data; chat; reserva automática ou aprovada pelo motorista; pagamento no app (cartão ou Pix); verificação de documento e telefone; avaliações; preço sugerido com limite para o motorista.
- **Receita:** em 2025 o CEO disse que a receita no Brasil vinha da venda de passagens de ônibus. Depois disso, a empresa respondeu a reclamações que testa uma taxa de serviço para o passageiro nas caronas acima de 75 km. O percentual não é divulgado (usuários relatam 15% a 20%).
- **Limitações:** o DER-MG trata carona paga entre desconhecidos como transporte clandestino, com 1.121 autuações em 2025 e multa de R$ 5.789,90. Uma liminar do TJMG suspendeu as multas em junho de 2026, mas é provisória.
- **Oportunidade:** 7 de 26 respondentes já usam aplicativo, mas 6 deles marcaram o horário como dificuldade, e P03, que usa a BlaBlaCar, não acha carona para Cambuquira. A oferta para rotas pequenas é rala. Uma rede só da UFLA pode concentrar a oferta nas rotas do Sul de Minas.

**Buser.**
- **Solução:** fretamento colaborativo, que vende assentos individuais em ônibus fretados e passagens de linhas regulares.
- **Público e funcionalidades:** quem viaja de ônibus e procura preço baixo. Oferece busca por rota e data, escolha de poltrona e seguro incluído.
- **Receita e preço:** intermediação, com margem não divulgada e sem taxa de serviço.
- **Pontos fortes:** é o preço mais baixo saindo de Lavras.
- **Limitações:** poucos destinos (Varginha, BH, Pouso Alegre, São Paulo, Brasília), poucos horários e embarque fora do centro. Cidades pequenas como Guapé e Cambuquira não aparecem. A Lei mineira 23.941/2021 proíbe a venda individual de passagem por aplicativo, e o julgamento no STF segue sem data.
- **Oportunidade:** a Buser ganha em preço nas rotas grandes. A carona cobre as cidades pequenas e os horários que a Buser não tem.

**Ônibus intermunicipal regular.**
- **Solução e acesso:** linhas regulares com horários fixos, vendidas na rodoviária, nos sites das viações e em revendedores. A receita é a venda de passagens.
- **Preços:** Lavras–Varginha a partir de R$ 55 (média de R$ 73, cerca de 2h40); Lavras–BH a partir de R$ 61 (cerca de 4h15); Lavras–São Paulo de R$ 118,90 a R$ 375,99. Para Guapé não há linha direta: são cerca de 4h25 com baldeação, por cerca de R$ 94 a R$ 139 (estimativa).
- **Pontos fortes:** regularidade e segurança jurídica.
- **Limitações:** preço e tempo para as cidades pequenas.
- **Na nossa pesquisa:** 5 de 26 respondentes foram de ônibus e 3 deles marcaram o preço. P06 achou "demorado e desconfortável". O gasto típico de quem vai de carona (R$ 30 a R$ 60) fica abaixo do ônibus.
- **Oportunidade:** competir em preço e em tempo, principalmente para cidades sem linha direta.

**Apps de carona universitária.**
- **Caronaê (UFRJ):** chegou a ter mais de 15 mil alunos e parou em 2020 por falta de recursos para manter servidores e lojas.
- **Carona Phone (UnB, 2016) e WePool (Fecaf, 2018, 771 usuários, receita planejada por publicidade):** não têm operação confirmada em 2026.
- **Zumpy (BH):** atua com carona corporativa e é paga por contratos com empresas.
- **Em comum:** são gratuitos para o usuário, restritos à comunidade e voltados ao **trajeto diário até o campus**, não à viagem para a cidade natal.
- **Oportunidade:** mostram que o vínculo institucional atrai uso, e também que **sem receita ou com custo alto de manutenção o produto morre** (Caronaê). O modelo B2B da Zumpy aponta uma possível parceria com a UFLA. Projetos de disciplina recentes, como o Rachô (UFSCar), mostram que a ideia se repete, mas nenhum opera em Lavras.

**Waze Carpool.** Carona urbana casa–trabalho, no Brasil desde 2018 (R$ 4 a R$ 25), encerrada no mundo todo em 2022 por baixa demanda. **Lição:** carona sem fluxo previsível não se sustenta. A viagem quinzenal de estudantes tem demanda concentrada em dias e rotas conhecidos.

### 17.3. O que a análise mostra

- **Nenhuma alternativa resolve a dor nº 1, o horário em rotas pequenas.** O ônibus e a Buser têm horários fixos e poucos destinos. A BlaBlaCar tem pouca oferta fora das rotas grandes. O grupo de WhatsApp tem oferta, mas sem busca.
- **O concorrente a vencer é o grupo de WhatsApp,** não a BlaBlaCar. Ele é gratuito e é onde a demanda está, então o produto precisa ser mais fácil que mandar mensagem no grupo.
- **O risco legal é do setor inteiro:** DER-MG contra a BlaBlaCar e a Lei 23.941 contra a Buser. Reforça a regra da Entrega 1, de que a carona tem de ser só divisão de custos.
- **A sustentabilidade é o ponto fraco dos apps universitários.** O modelo de receita precisa ser definido na Entrega 3.

### 17.4. Fontes (acessadas em 13/10/2026)

- BlaBlaCar — [termos e condições](https://legal.blablacar.com/pt-br/terms-and-conditions/); [verificar perfil](https://www.blablacar.com.br/carpool/how-to/verificar-perfil); [Bloomberg Línea, 30/10/2025](https://www.bloomberglinea.com.br/tech/blablacar-faz-do-brasil-seu-principal-mercado-e-preve-expansao-em-latam-diz-ceo/); taxa em teste: [Reclame Aqui](https://www.reclameaqui.com.br/bla-bla-car/taxa-de-servico_tFvMbnlJIUnA8gSY/); DER-MG e TJMG: [Rede 98, 13/07/2026](https://rede98.com.br/noticias/minas-gerais/der-intensifica-combate-a-caronas-irregulares-e-embate-com-blablacar-vai-parar-na-justica/)
- Buser — [ônibus saindo de Lavras](https://www.buser.com.br/onibus/lavras-mg); [Lavras–Varginha](https://www.buser.com.br/onibus/lavras-mg/varginha-mg); Lei 23.941 e STF: [Ônibus & Transporte, 25/08/2026](https://onibusetransporte.com/2026/08/25/stf-julga-lei-buser-fretamento-colaborativo-minas-gerais/); ANTT: [Portal Unibus, 28/10/2025](https://portalunibus.com.br/2025/10/28/justica-rejeita-embargos-da-buser-e-do-sindpas-e-mantem-validade-da-fiscalizacao-da-antt-sobre-fretamento-colaborativo/)
- Ônibus — [Saritur, Lavras–Varginha](https://www.saritur.com.br/rotas-onibus/lavras-varginha/); [Saritur, Lavras–BH](https://www.saritur.com.br/rotas-onibus/lavras-belo-horizonte/); [Quero Passagem, Lavras–Varginha](https://queropassagem.com.br/onibus/lavras-mg-para-varginha-mg); [Quero Passagem, Lavras–BH](https://queropassagem.com.br/onibus/lavras-mg-para-belo-horizonte-central-mg); [BuscaOnibus, Lavras–São Paulo](https://www.buscaonibus.com.br/horario/lavras/sao-paulo); [Rome2rio, Lavras–Guapé](https://www.rome2rio.com/pt/s/Lavras/Guap%C3%A9)
- Apps universitários — [Caronaê, Parque Tecnológico UFRJ](https://parque.ufrj.br/programas_especiais/caronae/); [Carona Phone, Correio Braziliense, 28/03/2016](https://www.correiobraziliense.com.br/app/noticia/cidades/2016/03/28/interna_cidadesdf,524447/alunos-da-unb-lancam-aplicativo-de-carona-solidaria.shtml); [WePool, Projeto Draft, 14/11/2018](https://www.projetodraft.com/o-wepool-facilita-a-vida-de-universitarios-paulistas-que-precisam-de-carona/); [Zumpy, Liga Ventures](https://liga.ventures/insights/artigos/a-carona-que-deu-liga/); [Rachô, GitHub](https://github.com/leo-morikio/racho)
- Waze Carpool — [Olhar Digital, 26/08/2022](https://olhardigital.com.br/2022/08/26/carros-e-tecnologia/google-anuncia-o-fim-do-servico-de-caronas-waze-carpool/)

**Não confirmado:** o percentual da taxa da BlaBlaCar, a oferta de caronas da BlaBlaCar saindo de Lavras (página bloqueada), a operação em 2026 do Carona Phone, do WePool e do Zumpy, e a tarifa oficial Lavras–Guapé.

## 18. Decisão do grupo

### Prosseguir com ajustes

**Por que prosseguir:**

- O problema existe e é frequente: 81% tiveram dificuldade na última viagem, e 54% viajam duas ou mais vezes por mês.
- A dor principal (horário e data) **não é resolvida pelas alternativas atuais**: 6 dos 7 que usaram aplicativo ainda tiveram problema com horário, e o grupo de WhatsApp é desorganizado por natureza.
- O público é acessível ao grupo e o comportamento de dividir custos já existe.

**Por que não prosseguir sem mudanças:**

| O que muda | Evidência | Efeito no projeto |
|---|---|---|
| O foco passa de "confiança" para **encontrar a carona na data e no horário certos** | Horário é a dificuldade nº 1; confiança é resolvida pela rede de conhecidos | A busca por rota **e data** e as viagens recorrentes sobem de prioridade. A verificação universitária deixa de ser o diferencial principal e passa a ser um apoio, mostrando curso e vínculo para quem não é da rede |
| O público é **até 300 km** | 77% do questionário; a dor acima de 300 km é outra | O MVP mira as rotas do Sul de Minas a partir de Lavras |
| O modelo de receita volta a ser **hipótese aberta** | H6 rejeitada | A Entrega 3 testa o quanto o passageiro aceita pagar, sem presumir que é zero |
| O **risco legal** continua sem evidência primária | H5 não testada | Na próxima rodada, mais motoristas entrevistados, com a pergunta sobre fiscalização |

**Próximos passos:**

1. Completar as entrevistas que faltam (issue #34), **priorizando motoristas** e pessoas fora do círculo de Guapé, e incluir no roteiro a percepção de fiscalização (H5).
2. Transcrever as colunas restantes do questionário ("deixou de ir nos últimos 3 meses" e as perguntas para quem dirige) e atualizar esta análise.
3. Revisar os requisitos e o escopo do MVP com estas evidências (issue #12) e levar H4 como a hipótese principal do MVP na Entrega 3.

## Checklist da Entrega 2 (seção 26)

| Pergunta | Resposta |
|---|---|
| As hipóteses testadas estão claras? | Sim (seção 2) |
| Foram realizadas interações com pessoas reais? | Sim: 6 entrevistas e 26 respostas válidas ao questionário |
| Os participantes pertencem ao público-alvo? | Sim: estudantes da UFLA de fora de Lavras. O questionário filtra e descartou 2 respostas |
| O instrumento de pesquisa está documentado? | Sim (seção 5) |
| Existem evidências? | Sim (seção 7) |
| Os resultados foram analisados? | Sim: contagens, cruzamentos e leitura das entrevistas (seções 8 e 9) |
| Foram identificados padrões? | Sim (seção 9) |
| Existem hipóteses rejeitadas ou modificadas? | Sim: H6 rejeitada; H1, H2 e H3 modificadas |
| Os concorrentes foram analisados? | Sim (seção 17) |
| O grupo declarou sua decisão? | Sim: prosseguir com ajustes (seção 18) |

## Uso de inteligência artificial

Usamos o Claude Code (Anthropic) para transcrever a planilha de respostas, escrever o script de contagem e dos gráficos, pesquisar os concorrentes na web e redigir este documento a partir das fichas e das respostas. **Nenhuma resposta, entrevista ou dado foi gerado por IA:** todos os números vêm de `respostas.csv` e das fichas dos participantes, e podem ser recalculados com `analise.py`. O registro completo está em `trabalho-pratico/uso-de-ia.md`.
