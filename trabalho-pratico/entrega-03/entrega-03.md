---
projeto: De volta à minha terra
tipo: entrega 3 — proposta de valor, modelo de negócio e definição do MVP
data: 27/10/2026
status: final
---

# Entrega 3 — Proposta de valor, modelo de negócio e definição do MVP

**Disciplina:** Empreendedorismo em Sistemas de Informação — Prof. Johnatan Oliveira — UFLA, 2026/2

**Data de entrega:** 27/10/2026

| Integrante |
|---|
| Mateus Vitor Ferreira |
| Thales Maia Mendonca Negrao |
| Carlos Eduardo Oliveira Ferreira Santos |
| Gabriel Luis Moreira Cantanhede |
| Maike Gabriel Rosa |

- **Repositório:** https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra
- **Board de atividades:** https://github.com/users/mateus-vitor-ferreira-dev/projects/6
- **Base desta entrega:** Entrega 2 (`trabalho-pratico/entrega-02/entrega-02.md`) e as decisões de escopo da issue [#69](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/69)

## Resumo

A Entrega 2 mostrou que o problema não é a falta de transporte, e sim **achar carona na data e no horário certos**: 42% marcaram essa dificuldade, e 6 dos 7 que usaram aplicativo também. A confiança, que era o centro da nossa ideia, apareceu em só 19%, porque as pessoas a resolvem viajando com conhecidos.

Por isso a proposta de valor mudou de "carona segura entre universitários" para **"ache a carona da sua rota na data que você precisa"**. O MVP ficou menor: **8 funcionalidades essenciais** em vez de 13. Saíram do MVP a verificação universitária, a calculadora de custos e a viagem recorrente. Entraram a busca com datas próximas e o compartilhamento da viagem no grupo de WhatsApp.

As 8 funcionalidades ficaram prontas e publicadas em 16/10, antes do previsto. Com a folga, entraram também quatro funcionalidades fora do MVP (minha rota, calculadora, cancelamento e avisos por e-mail), mas a hipótese testada continua a mesma (seção 7).

O MVP testa uma hipótese só (H4): **com a busca por rota e data, o passageiro acha uma carona na data que precisa mais facilmente do que no grupo de WhatsApp, e o motorista aceita anunciar a viagem no app.** O teste acontece na rota piloto **Lavras ⇄ Guapé**, com pelo menos 5 pessoas do público-alvo, antes de 10/11.

**Como a empresa ganha dinheiro.** Buscar e anunciar continuam grátis. A receita vem de uma **taxa pequena e fixa por vaga reservada, paga pelo passageiro à plataforma** (hipótese: R$ 2,00), cobrada só quando a reserva é confirmada e separada do valor da viagem, que segue indo direto ao motorista. O MVP ainda não cobra: o teste da Entrega 4 mostra a taxa no fluxo de reserva e observa quem continua (seção 3.3).

## 1. Do que aprendemos ao que vamos construir

### 1.1. O que a Entrega 2 mostrou

| Achado | Evidência | O que muda no produto |
|---|---|---|
| A dor nº 1 é **horário e data** | 11 de 26 (42%) marcaram "achar um horário que servisse"; "datas" em P02, P04 e P05 | Busca por rota **e data**, com datas próximas quando não há viagem no dia |
| Aplicativo genérico não resolve | 6 dos 7 que usaram BlaBlaCar ou outro aplicativo tiveram problema com horário | Concentrar a oferta nas rotas da UFLA, em vez de competir com uma rede nacional |
| O canal atual é o **grupo de WhatsApp** | 9 de 26 (35%) acharam a última carona assim; P05 também | Não brigar com o grupo: usar o grupo para divulgar a viagem |
| Confiança se resolve pela **rede de conhecidos** | Só 5 de 26 (19%) marcaram "achar alguém confiável"; P01, P02 e P05 escolhem por afinidade | Verificação universitária sai do MVP; curso e cidade natal aparecem no perfil |
| Divisão de custos já é a norma | P03 cobra pelo gasto do trajeto; P04 divide igualmente | Valor digitado pelo motorista; a calculadora sai do MVP |
| Viagem quinzenal e em rotina | 10 de 26 (38%) viajam a cada 15 dias; 5 de 6 entrevistados a cada 15 ou 20 dias | Viagem recorrente passa a aceitar quinzenal, mas fica para depois do MVP |
| Passageiros já pagam aplicativo | 7 de 26 foram por aplicativo; 4 de 6 entrevistados já pagaram serviço; H6 rejeitada | A receita volta a ser hipótese aberta (seção 3.2) |

### 1.2. Pivô registrado

No formato da seção 10 do enunciado:

| | |
|---|---|
| **Hipótese original** | Um lugar organizado por rota, com viagens semanais recorrentes e **identificação por vínculo com a universidade**, reduz o tempo de busca e a **insegurança** (H3 e H4 da Entrega 1) |
| **Evidências** | Horário é a dor nº 1 (42%); confiança, só 19%; 6 de 7 usuários de aplicativo reclamam do horário |
| **Resultado** | H3 dividida: previsibilidade confirmada, confiança enfraquecida como dor, preço combinado sem evidência |
| **Aprendizado** | O problema é o **encontro entre oferta e procura na mesma rota e data**, não a segurança |
| **Decisão** | Prosseguir com ajustes (Entrega 2, seção 18) |
| **Alteração** | A proposta de valor troca "segurança" por "achar na data certa"; o MVP troca verificação, calculadora e recorrência por busca com datas próximas, compartilhamento no WhatsApp e perfil com curso e cidade natal |

### 1.3. Decisões de escopo

Cada mudança foi discutida na issue [#69](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/69).

| Requisito | Antes | Agora | Por quê |
|---|---|---|---|
| RF09 Verificação universitária | Essencial, "principal diferencial" | Importante, depois do MVP | Confiança não é a dor (19%) |
| RF05 Filtro "só da minha faculdade" | Essencial | Volta com a verificação | Mesmo motivo |
| RF05 Datas próximas | — | **Essencial** | Ataca direto a dor do horário |
| RF18 Compartilhar no WhatsApp (novo) | — | **Essencial** | O grupo é o canal nº 1 (35%) |
| RF02 e RF06 Curso e cidade natal | — | **Essencial** | Escolha por afinidade (P01, P02, P05) |
| RF11 Calculadora | Essencial | Importante, depois do MVP | Preço combinado não é dor; motoristas já têm regra |
| RF04 Viagem recorrente | Essencial, semanal | Importante, semanal **ou quinzenal** | Não é necessária para testar H4; risco legal ainda não testado (H5) |
| RF15 Pedido de carona | Desejável | Desejável. Sobe se a busca vazia aparecer nos testes | Mantém o MVP pequeno |
| RF10 Minha rota | Essencial | Futura | É conveniência |

**O que aconteceu depois.** O núcleo do MVP ficou pronto em 16/10, duas semanas antes do previsto, e sobrou tempo para quatro funcionalidades fora dele: RF10 (minha rota), RF11 (calculadora), RF12 (cancelamento) e RF13 (avisos por e-mail). A classificação da tabela não mudou. Elas estão no app, mas não fazem parte da hipótese nem dos critérios de sucesso (seções 6 e 7).

## 2. Parte A — Proposta de valor

| Item | Definição |
|---|---|
| **1. Segmento prioritário** | **Passageiro:** estudante da UFLA sem carro, de cidade a até cerca de 300 km de Lavras, que volta para casa a cada 15 dias ou toda semana e hoje depende de grupo de WhatsApp ou de aplicativo genérico (Perfil A da Entrega 2). **Motorista:** estudante com carro que já leva gente na mesma rota e divide o custo (Perfil B). Sem motorista não há oferta, então os dois lados são necessários |
| **2. Problema prioritário** | O estudante não acha uma carona **no dia e no horário que precisa**. A oferta existe, mas está espalhada em grupos de mensagens e em aplicativos com pouca oferta por rota. Quem está fora da rede do motorista fica sem vaga, muda a data ou paga mais caro no ônibus |
| **3. Necessidade central** | Ver de uma vez **quem vai para a minha cidade na data que eu preciso** e garantir a vaga, sem garimpar mensagens nem pedir de um em um |
| **4. Proposta de valor** | **Passageiro:** "Ache a carona da sua rota na data que você precisa, sem garimpar o grupo de WhatsApp." **Motorista:** "Anuncie uma vez, mande o link no grupo e saiba quem vai, sem responder um por um." |
| **5. Benefício principal** | Menos tempo para achar e fechar a carona, e menos viagem perdida ou trocada de data por falta de vaga |
| **6. Diferenciais** | (1) Rede só de quem estuda em Lavras, que concentra a oferta nas rotas do Sul de Minas, onde a BlaBlaCar tem pouca oferta; (2) busca por rota e data que mostra as datas próximas, em vez de "nada encontrado"; (3) trabalha **junto** com o grupo de WhatsApp: a viagem vira um link que se compartilha no grupo; (4) curso e cidade natal visíveis, para escolher por afinidade; (5) o valor da viagem vai direto ao motorista pelo Pix, sem a plataforma ficar com parte dele |
| **7. Justificativa** | Seção 1.1. Em resumo: horário é a dor nº 1 (42%) e atinge até quem usa aplicativo (6 de 7); o grupo de WhatsApp é o canal principal (35%), mas não tem busca nem reserva; e nenhuma alternativa resolve o horário em rotas pequenas (Entrega 2, seção 17.3) |

**O que não prometemos.** Não somos transporte e não cobramos pela viagem: a carona serve só para **dividir custos** entre quem já faria o trajeto (regra RN02). Por isso o valor não é "viagem mais barata", e sim "achar a carona certa mais fácil". O que a plataforma cobra (seção 3.3) é pelo **serviço de achar e garantir a vaga**, não pela viagem: é uma taxa à parte, que não entra na divisão de custos nem vai para o motorista.

## 3. Parte B — Business Model Canvas

### 3.1. Os nove blocos

| Bloco | Conteúdo | Base |
|---|---|---|
| **1. Segmentos de clientes** | Plataforma de dois lados: **passageiros** (estudantes da UFLA sem carro, até 300 km, quinzenais) e **motoristas** (estudantes com carro que dividem custos). Começa pela rota piloto Lavras ⇄ Guapé e depois as rotas do Sul de Minas. Fora do foco inicial: quem mora a mais de 300 km e vai de ônibus nos feriados (a dor é o preço) | Entrega 2, seções 15 e 16 |
| **2. Proposta de valor** | Seção 2. Achar a carona da rota na data certa; para o motorista, anunciar uma vez e divulgar no grupo | Seção 2 |
| **3. Canais** | **Aquisição:** link da viagem compartilhado nos grupos de carona de WhatsApp e Facebook; convite direto a motoristas que já anunciam nos grupos; repúblicas, centros acadêmicos e DCE; boca a boca entre conhecidos da mesma cidade. **Entrega:** aplicação web responsiva, aberta no celular, sem instalar nada | 35% acham carona em grupo; a rede de conhecidos é o filtro de confiança |
| **4. Relacionamento com clientes** | Autoatendimento no app. No início, contato pessoal com os motoristas da rota piloto (o grupo convida, ajuda a anunciar e acompanha as primeiras viagens). Contato entre motorista e passageiro pelo WhatsApp, depois da reserva | Motoristas acham passageiros "por ordem de contato" (P04) |
| **5. Fontes de receita** | **Principal:** taxa de reserva, fixa e pequena, paga pelo passageiro à plataforma por vaga confirmada (hipótese: R$ 2,00), devolvida se o motorista cancelar; separada da divisão de custos (seção 3.3). **Complementares, para depois:** (a) parceria institucional com a universidade ou o DCE, no modelo B2B de caronas corporativas; (b) destaque pago para comércio local voltado a estudantes (repúblicas, mudanças etc.). **No MVP:** nenhuma cobrança; a taxa é só exibida no teste (seção 9.3) | H6 rejeitada; BlaBlaCar testa taxa do passageiro (usuários relatam 15% a 20%); Zumpy é B2B; Caronaê parou por falta de receita |
| **6. Recursos-chave** | A plataforma (software e hospedagem); a **base de motoristas ativos** em cada rota, que é o recurso mais difícil de conseguir; a equipe (desenvolvimento, pesquisa e divulgação); a rede de contatos dos integrantes nos grupos e cursos | — |
| **7. Atividades-chave** | Desenvolver e manter a plataforma; **ativar a oferta** rota por rota (convidar motoristas, divulgar nos grupos); acompanhar o uso e ouvir os usuários; manter as regras de divisão de custos claras (termos de uso, lembrete no anúncio) | Risco legal: Entrega 1, seção 5.4 |
| **8. Parceiros-chave** | Administradores de grupos de carona; DCE, centros acadêmicos e repúblicas (divulgação); UFLA (parceria futura e credibilidade); provedores de tecnologia: hospedagem com Docker, envio de e-mail (Resend), registro de domínio | — |
| **9. Estrutura de custos** | **Fixos:** servidor EC2 na AWS (cerca de US$ 26 por mês, pagos pelo crédito do Free Plan, sem custo para o grupo até o fim do semestre; issues #81 e #83), domínio gratuito (sslip.io) por enquanto, e e-mail e monitoramento nos planos gratuitos. Um domínio próprio custaria cerca de R$ 40 por ano. **Variáveis:** tarifa do intermediador de Pix sobre cada taxa recebida, quando a cobrança existir; e-mail pago ao passar de cerca de 40 reservas por dia; impostos sobre a receita (simulação na Entrega 5, #50). **Não monetários, mas reais:** tempo da equipe para desenvolver e ativar rotas. **Futuro:** consulta jurídica antes do lançamento público | Arquitetura, seção 9; `deploy/README.md` |

### 3.2. Hipóteses do modelo que ainda precisam de evidência

| Bloco | Hipótese | Como vamos testar | Quando |
|---|---|---|---|
| Receita | O passageiro reserva mesmo vendo uma taxa de R$ 2,00 por vaga, quando acha a carona na data certa | No teste do MVP, a tela de reserva mostra "Taxa de reserva: R$ 2,00" antes de confirmar. Registramos quem continua e quem desiste ou hesita, e por quê. Nada é cobrado, e o facilitador explica isso no fim. É comportamento observado, mais forte que perguntar "você pagaria?", mas ainda sem dinheiro real | E4 (#21) |
| Receita | A taxa não empurra o passageiro de volta para o grupo de WhatsApp, que é grátis | Mesma rodada: perguntar, depois da tarefa, o que a pessoa faria se a taxa fosse cobrada de verdade, e comparar com o que ela fez na tela | E4 (#21) |
| Recursos-chave | Motoristas aceitam anunciar no app em vez de só no grupo | Pelo menos 2 motoristas reais publicam viagens na rota piloto | E4 (#21) |
| Atividades-chave | Motoristas aceitam anunciar viagens repetidas apesar da fiscalização (H5) | Perguntas ao motorista depois da tarefa, no teste do MVP (seção 9.3) | E4 (#21) |
| Relacionamento | Motoristas aceitam a reserva automática, sem escolher quem vai | Mesma conversa; P04 hoje atende "por ordem de contato" | E4 (#21) |

As duas últimas hipóteses seriam testadas em entrevistas complementares com motoristas até 24/10 (#34). Elas não aconteceram a tempo, então as perguntas passaram para o teste do MVP, que já precisa de pelo menos 2 motoristas reais.

### 3.3. Modelo de receita

**Quem paga: o passageiro.** O motorista é o lado mais difícil de conseguir, e sem ele não há oferta. Cobrar dele afastaria justamente quem a plataforma mais precisa e faria a carona parecer um negócio do motorista, o que a aproxima do transporte remunerado que o DER-MG fiscaliza (Entrega 1, seção 5.4). O passageiro, por outro lado, já paga por aplicativo (H6 rejeitada).

**Quanto e quando: R$ 2,00 por vaga, só na reserva confirmada.** É um valor fixo, e não um percentual da viagem, por dois motivos: deixa claro que é o preço do serviço da plataforma, e não uma parte da divisão de custos; e não cresce quando o motorista cobra mais. Num trecho de R$ 30 a R$ 60, o caso mais comum na Entrega 2 (54%), a taxa fica entre 3% e 7%, bem abaixo dos 15% a 20% que usuários relatam pagar à BlaBlaCar. Se o motorista cancelar a viagem ou remover o passageiro, a taxa volta. O valor é uma hipótese e muda conforme o teste.

**O que continua grátis:** buscar, ver os detalhes, anunciar e compartilhar no grupo. Quem só olha não paga, e o motorista nunca paga.

**Como seria cobrado, depois do MVP.** Hoje o Pix vai direto do passageiro ao motorista, e isso não muda: o valor da viagem nunca passa pela plataforma (seção 6.4). A taxa seria um segundo Pix, pequeno, pago à empresa por meio de um intermediador de pagamentos com confirmação automática. A reserva só se confirma quando ele é pago. Antes de cobrar de verdade, é preciso uma consulta jurídica sobre a taxa e a fiscalização (bloco 9).

**Conta ilustrativa** (suposições, não dados): quem volta a cada 15 dias faz ida e volta, cerca de **4 reservas por mês**. Com 500 passageiros ativos pagando R$ 2,00 por vaga reservada, a receita bruta seria de cerca de **R$ 4.000 por mês**, contra um servidor de cerca de US$ 26 por mês. O custo é pequeno; o que decide se a empresa se sustenta é **quantas pessoas usam e pagam**. Na simulação, com os custos fixos de hoje (servidor, domínio e contador, cerca de R$ 340 por mês), a operação **empata a partir de cerca de 48 passageiros ativos**; no cenário base (40 passageiros no mês 1, crescendo 15% ao mês), isso acontece no 3º mês. A simulação completa, com cenários, impostos e o ponto de equilíbrio, fica na Entrega 5 (`trabalho-pratico/entrega-05/simulacao-financeira.xlsx`, #50).

**Por que o negócio não para na UFLA.** Uma universidade sozinha é um mercado pequeno. O crescimento vem de **repetir o modelo campus a campus**, em universidades do interior com o mesmo padrão: muitos estudantes de cidades a até 300 km, voltando a cada 15 dias. O software já busca qualquer cidade; o que muda de um campus para outro é a ativação dos motoristas, que é a atividade-chave (bloco 7).

**Riscos do modelo.**
- O grupo de WhatsApp é de graça. Se a taxa parecer alta, o passageiro volta para ele. Por isso ela é pequena, fixa e cobrada só quando a vaga está garantida.
- Cobrar exige receber pagamento: é uma funcionalidade nova (intermediador de Pix, confirmação e devolução), e só vale fazer depois de o teste mostrar que as pessoas reservam mesmo vendo a taxa.
- A fronteira entre taxa de serviço e transporte remunerado precisa de parecer jurídico antes do lançamento público.

## 4. Parte C — Personal Business Model Canvas da equipe

> O PBMC veio das próprias pessoas: os 5 integrantes responderam às mesmas oito perguntas com as próprias palavras, e a tabela traz as respostas de cada um.

| Bloco | Pergunta | Mateus | Maike | Gabriel | Carlos | Thales |
|---|---|---|---|---|---|---|
| **Quem sou / competências** | O que eu sei fazer bem e que ajuda este projeto? | Desenvolvimento web e infraestrutura em nuvem. Ajudar a pensar a arquitetura do software para ele crescer sem precisar ser refeito, e transformar o que o grupo descobre nas entrevistas em funcionalidades | Criatividade para pensar em soluções nos momentos em que ela é exigida | Participar do processo criativo do projeto e coletar dados reais por meio de conversas, já que está inserido no problema que o projeto quer resolver | Comunicação e conhecimento do público-alvo | Participar das decisões estruturais e funcionais, por já ter usado plataformas parecidas e entender bem dificuldades e necessidades da persona |
| **Recursos disponíveis** | Que tempo, equipamento e dinheiro eu posso pôr no projeto? | De 5 a 7 h por semana; tem equipamento; sem dinheiro (hospedagem no plano gratuito da AWS) | 10 h por semana, além do fim de semana; tem equipamento; sem dinheiro | De 8 a 10 h por semana; não tem equipamento nem dinheiro para pôr | De 8 a 10 h por semana; não tem equipamento nem dinheiro para pôr | De 3 a 5 h por semana; tem um pequeno aporte para investir em projetos de alto risco |
| **Conhecimentos** | O que eu já estudei ou vivi que se aplica aqui? Já deu ou pegou carona? | Engenharia de Software e Administração Aplicada à Engenharia; curso do DevClub (arquitetura e desenvolvimento escalável); desenvolvedor backend no GEDAI, no software do novo SIDAGRO (Agro Digital). Nunca pegou carona; já deu de Lavras para Ijaci, de Lavras para Bom Sucesso e de Bom Sucesso para Lavras | Experiência em cibersegurança; já pegou carona | Desde 2023/1 viaja todos os dias entre Campo Belo e Lavras, então vive o contexto do projeto | Pega carona toda semana e conhece muita gente que pega carona com frequência | Pelo menos metade das disciplinas de Sistemas de Informação cursadas até o 7º período, em especial Interação Humano-Computador. Usa carona há vários anos: grupos fechados nas redes sociais, grupos abertos e aplicativos concorrentes |
| **Rede de contatos** | Quem eu conheço no público-alvo (grupos de carona, repúblicas, cidades de origem)? | Só a pessoa que entrevistou, amiga do Carlos | Ninguém; sempre pega carona com pessoas desconhecidas | Grupo de caronas, motoristas e universitários | Grupos de carona, motoristas e estudantes em geral | Muitas pessoas do público, por já usar serviço parecido e participar de vários grupos com elas |
| **Limitações** | O que me impede ou atrapalha? | O custo com infraestrutura é o principal bloqueio para desenvolver mais | Tempo e dinheiro | Projetos e estudos de outras disciplinas | Projetos pessoais e outras atividades da UFLA | Tempo e engajamento |
| **Apoios** | Quem me ajuda (professor, colegas, família, UFLA)? | É autodidata; a família é o alicerce que não o deixou desistir quando ficou desmotivado ou travado nos estudos | Família e UFLA | No lado financeiro, não tem ajuda nos gastos da universidade | Família | No lado financeiro, não tem ajuda; no emocional, Deus |
| **Benefícios esperados** | O que eu ganho com o projeto (nota, portfólio, aprendizado, renda)? | Nota, portfólio e aprendizado | Aprendizado, que é o principal | Aprendizado e, talvez, ajudar outras pessoas, facilitando a vida delas | Conhecimento, aprendizado e portfólio, além de ser uma experiência massa | Aprendizado teórico sobre empreendedorismo e desenvolvimento de projetos, junto com análise crítica do assunto |
| **Esforços necessários** | O que vou precisar fazer ou abrir mão? | Nada; consegue conciliar e aproveitar o tempo livre | Não acha que deixaria muita coisa de lado; sempre é possível encontrar tempo para conciliar | Atividades físicas | Reorganizar a rotina para encaixar as 8 a 10 h de dedicação ao projeto | Deixar o pouco tempo de lazer, hobbies ou serviços para desenvolver o projeto |

**Leitura da equipe.** A maior força do grupo está na rede de contatos: Gabriel, Carlos e Thales usam carona com frequência e conhecem grupos, motoristas e passageiros, e a rotina do Gabriel entre Campo Belo e Lavras leva o recrutamento para além do círculo de Guapé. Isso responde ao maior risco do teste da E4, que é conseguir motoristas reais. Somadas, as horas declaradas dão cerca de 34 a 42 por semana, e a experiência da equipe cobre as duas frentes: produto e uso real de carona, de um lado, e desenvolvimento e infraestrutura, de outro. O limite comum é o dinheiro, já que só um integrante tem um pequeno aporte, por isso a hospedagem fica no plano gratuito da AWS. O outro limite é o tempo dividido com outras disciplinas e atividades.

## 5. Parte D — Visão do produto de software

| Item | Definição |
|---|---|
| **1. Nome provisório** | De volta à minha terra |
| **2. Descrição** | Aplicação web, aberta no celular, onde estudantes da UFLA que vão para casa a cada 15 dias acham carona na rota e na data que precisam. O motorista anuncia a viagem em menos de um minuto, com o ponto de encontro, e compartilha o link no grupo de WhatsApp de sempre. Se quiser, calcula o valor justo por passageiro. O passageiro vê as caronas da sua rota na página inicial ou busca pela rota e pela data, vê as datas próximas quando não há viagem no dia, escolhe pelo horário, pelo valor e por quem leva (curso e cidade natal) e reserva a vaga na hora. Depois da reserva, vê o valor, a chave Pix e o WhatsApp do motorista, e o resto se combina como sempre. |
| **3. Usuário principal** | O passageiro do Perfil A, estudante sem carro que viaja a cada 15 dias para uma cidade a até 300 km. O motorista do Perfil B é o usuário que gera a oferta |
| **4. Objetivo principal** | Fazer o passageiro achar e garantir uma vaga na data que precisa em menos tempo do que no grupo de WhatsApp |
| **5. Jornada principal** | Seção 5.1 |
| **6. Resultado produzido** | Uma **reserva confirmada** na data desejada, com valor, chave Pix e WhatsApp do motorista na tela |
| **7. Funcionalidades candidatas** | As 18 da seção 6, do cadastro ao chat interno. Em 26/10, 12 estão prontas: as 8 do MVP e mais RF10, RF11, RF12 e RF13 |

### 5.1. Jornada principal do usuário

Os dois lados se encontram pelo link da viagem.

| # | Quem | Momento | O que faz no app | Hoje, sem o app |
|---|---|---|---|---|
| 1 | Motorista | Decide que vai para casa na sexta | Entra, informa origem, destino, ponto de encontro, data, hora, vagas e valor por pessoa, e publica | Escreve a mensagem no grupo |
| 2 | Motorista | Logo depois de publicar | Toca em "Compartilhar no WhatsApp" e manda o link no grupo de carona | A mensagem some embaixo de outras |
| 3 | Passageiro | Vê o link no grupo **ou** procura direto no app | Busca "Lavras → Guapé, sexta". Se cadastrou a cidade de estudo e a natal, já vê as próximas viagens da rota na página inicial | Rola o grupo procurando a cidade e a data |
| 4 | Passageiro | Não há viagem na sexta | Vê as viagens de quinta e sábado na mesma rota | Pergunta no grupo e espera resposta |
| 5 | Passageiro | Escolhe a viagem | Vê horário, ponto de encontro, vagas, valor e quem leva (nome, curso, cidade natal) | Chama o motorista no privado para saber |
| 6 | Passageiro | Decide ir | Reserva a vaga, confirmada na hora | Espera o motorista responder se ainda tem vaga |
| 7 | Os dois | Depois da reserva | O passageiro vê o valor, a chave Pix e o WhatsApp; o motorista vê quem reservou | Combinam tudo no privado, um por um |
| 8 | Os dois | Fora do app | Acertam o Pix e os detalhes da saída pelo WhatsApp | Igual |

```mermaid
flowchart LR
  M1["Motorista anuncia<br/>rota, data, vagas, valor"] --> M2["Compartilha o link<br/>no grupo de WhatsApp"]
  M2 --> P1
  P0["Passageiro busca<br/>rota e data"] --> P1["Lista de viagens<br/>ou datas próximas"]
  P1 --> P2["Detalhes da viagem<br/>horário, valor, curso e cidade de quem leva"]
  P2 --> P3["Reserva<br/>confirmada na hora"]
  P3 --> P4["Valor, Pix e WhatsApp<br/>do motorista"]
```

## 6. Parte E — Priorização de funcionalidades

Método MoSCoW, ligado às categorias do enunciado (seção 16.6). Cada funcionalidade cita a evidência que justifica a posição. A coluna **Situação** mostra o que já está no app em 26/10. Uma funcionalidade pronta não muda de categoria: a categoria diz se ela é necessária para testar a hipótese, não se já foi feita.

### 6.1. Essenciais para o MVP (Must)

| Código | Funcionalidade | Por que é essencial | Issue | Situação |
|---|---|---|---|---|
| RF01 | Cadastro e login | Identifica motorista e passageiro | #2 | ✅ 29/09 |
| RF02 | Perfil com WhatsApp, Pix, **curso e cidade natal** | Contato e pagamento acontecem fora do app; curso e cidade apoiam a escolha por afinidade (P01, P02, P05) | #5 | ✅ 15/10 |
| RF03 | Anunciar viagem (ponto de encontro, valor digitado, com lembrete de divisão de custos) | Sem oferta não há produto | #8 | ✅ 15/10 |
| RF05 | Buscar por rota e data, **com datas próximas** | É a dor nº 1: horário e data (42%) | #10 | ✅ 16/10 |
| RF06 | Detalhes da viagem | O passageiro escolhe por horário, preço e afinidade | #11 | ✅ 16/10 |
| RF07 | Reservar vaga, com confirmação automática | Ação que entrega o resultado; trava a última vaga | #13 | ✅ 16/10 |
| RF08 | Valor, Pix e WhatsApp depois da reserva | Fecha a viagem fora do app, como já acontece hoje | #14 | ✅ 16/10 |
| RF18 | Compartilhar a viagem no WhatsApp | Leva o app para o canal nº 1 (35%) em vez de competir com ele | #73 | ✅ 16/10 |

### 6.2. Importantes, mas podem esperar (Should)

As que faltam entram depois da E4, até a entrega final, na ordem em que os testes mostrarem necessidade.

| Código | Funcionalidade | Por que espera | Issue | Situação |
|---|---|---|---|---|
| RF12 | Minhas viagens e reservas, com cancelamento | Imprevistos acontecem, mas não é preciso cancelar para testar H4 | #16 | ✅ 16/10: o passageiro cancela a reserva; o motorista remove um passageiro ou cancela a viagem |
| RF11 | Calculadora de divisão de custos | Motoristas já dividem "igualmente" ou "pelo gasto" | #9 | ✅ 16/10: opcional e fechada por padrão no anúncio; avisa se o valor passar do sugerido |
| RF13 | Notificações por e-mail | No teste, o motorista acompanha pelo app e pelo WhatsApp | #17 | ✅ 19/10: avisos de nova reserva, confirmação, cancelamento e remoção. O envio em produção espera o domínio de e-mail (#7) |
| RF04 | Viagem recorrente, semanal ou quinzenal | Combina com a rotina quinzenal (38%), mas "rota repetida" é o critério da fiscalização e H5 ainda não foi testada | #15 | Espera o teste de H5 na E4 |
| RF09 | Verificação universitária e filtro por faculdade | Confiança não é a dor (19%); vira apoio para quem não é da rede | #6 | Backlog |
| RF15 | Pedido de carona | Sobe se a busca vazia aparecer nos testes | #24 | Backlog |
| RF14 | Vaga cativa em viagem recorrente | Depende do RF04 | #23 | Backlog |

RF12 e RF11 foram adiantadas porque o núcleo terminou cedo e as duas reduzem riscos do teste: sem cancelamento, uma reserva errada travaria a vaga de um motorista real; e a calculadora reforça a regra de só dividir custos (RN02). A RF13 veio depois, com a mesma folga: o motorista fica sabendo de uma reserva sem precisar abrir o app.

### 6.3. Futuras (Could)

| Código | Funcionalidade | Por que fica para o futuro | Situação |
|---|---|---|---|
| RF10 | Minha rota na página inicial | Conveniência; a busca já resolve | ✅ 16/10 (#18): as próximas viagens nos dois sentidos, para quem cadastrou a cidade de estudo e a natal |
| RF16 | Avaliação de usuários | A confiança hoje vem da rede de conhecidos | Backlog |
| RF17 | Chat interno | A conversa já acontece no WhatsApp | Backlog |

A RF10 foi feita porque custou pouco: reusa a consulta da busca. Ela continua classificada como futura e fica fora das métricas: nos testes, o passageiro faz a tarefa pela busca (seção 9.3).

### 6.4. Fora do escopo (Won't)

- **Intermediar o pagamento da viagem:** o Pix da viagem vai direto do passageiro ao motorista (RN01). Intermediar esse valor aproximaria a plataforma de transporte remunerado. A taxa de reserva da plataforma (seção 3.3) é outra coisa: um valor à parte, pago à empresa, e não entra no MVP.
- **Rotas acima de 300 km:** a dor desse público é o preço do ônibus, outro problema.
- **Aplicativo nativo, notificações push, mapas e rastreamento:** a web no celular basta para testar a hipótese.
- **Aprovação manual de reservas:** a confirmação é automática; o motorista pode remover um passageiro depois. Revisar se os motoristas do teste da E4 pedirem para escolher quem vai.

## 7. Parte F — Escopo do MVP

| Item | Definição |
|---|---|
| **1. Hipótese testada** | **H4:** com a busca por rota e data, o passageiro acha uma carona na data que precisa mais facilmente do que no grupo de WhatsApp, e o motorista aceita anunciar a viagem no app |
| **2. Fluxo principal** | Motorista anuncia → compartilha no grupo → passageiro busca por rota e data (com datas próximas) → vê os detalhes → reserva → recebe valor, Pix e WhatsApp do motorista (seção 5.1) |
| **3. O que será implementado** | As 8 funcionalidades essenciais da seção 6.1, publicadas na internet e abertas no celular. **Todas prontas desde 16/10** |
| **4. O que já está no app, mas fora da hipótese** | Cancelamento (RF12), calculadora (RF11), minha rota (RF10), avisos por e-mail (RF13), termos de uso, política de privacidade e exclusão da conta (#19). Ficam disponíveis no teste, mas nenhuma métrica depende delas |
| **5. O que não será implementado** | O resto das seções 6.2 a 6.4: recorrência, vaga cativa, verificação universitária, pedido de carona, avaliações, chat e pagamento no app |
| **6. Por que o escopo basta** | A hipótese tem duas partes, e o fluxo cobre as duas: o **motorista** consegue anunciar e divulgar (RF03, RF18), e o **passageiro** consegue achar na data e reservar (RF05, RF06, RF07, RF08). Tudo o que ficou de fora melhora a experiência, mas nenhuma dessas funcionalidades muda a resposta à pergunta "o passageiro acha a carona na data certa?" |
| **7. Evidência de sucesso** | Seção 9.3 |

**Situações inválidas tratadas no MVP** (enunciado, seção 17.4): reservar mais vagas do que as livres; duas pessoas disputando a última vaga ao mesmo tempo; anunciar com divisão de custos sem chave Pix cadastrada; busca sem nenhuma viagem na rota nem nas datas próximas; abrir o link de uma viagem lotada; reservar sem estar logado (vai para o login e volta para a viagem).

## 8. Wireframes iniciais

Baixa fidelidade, mobile primeiro (320px de largura), do fluxo principal da seção 5.1. Os textos entre marcadores ("XX", "Nome do motorista") não são dados reais. Cada tela também está em tamanho real em `fontes/wireframes/`, gerada por `gerar-wireframes.py`.

![Wireframes do fluxo principal](fontes/wireframes/fluxo-principal.svg)

| # | Tela | Conteúdo | Funcionalidade |
|---|---|---|---|
| 1 | Anunciar viagem | Origem e destino (autocompletar), data, hora, vagas, "com divisão de custos?", valor por pessoa, lembrete de que é só divisão de custos, botão Publicar | RF03 |
| 2 | Viagem publicada | Resumo da viagem e botão **"Compartilhar no WhatsApp"** com a mensagem pronta | RF18 |
| 3 | Buscar | Origem, destino e data; botão Buscar | RF05 |
| 4 | Resultados | Lista por horário (hora, vagas, valor, nome de quem leva). Sem viagem no dia: aviso "nenhuma viagem na sexta" e as viagens de ±2 dias com a data em destaque | RF05 |
| 5 | Detalhes da viagem | Motorista (nome, foto, curso, cidade natal), rota, data e hora, vagas restantes, valor; botão Reservar; **sem** WhatsApp nem Pix | RF06 |
| 6 | Reserva confirmada | Valor total, chave Pix com botão "copiar", botão "Chamar no WhatsApp" | RF07, RF08 |
| 7 | Perfil | Nome, foto, WhatsApp, curso, cidade natal; para quem dirige, chave Pix | RF02 |

**Decisões de tela que vêm das evidências:** o aviso de divisão de custos fica no anúncio (risco legal, Entrega 1); o botão de WhatsApp aparece logo depois de publicar (o grupo é o canal nº 1); quando não há viagem no dia, os resultados mostram as datas próximas em vez de uma tela vazia (a dor nº 1 é a data); e WhatsApp e Pix só aparecem depois da reserva (RN07).

## 9. Plano de desenvolvimento e de validação

### 9.1. Planejamento técnico mínimo

| Item | Definição |
|---|---|
| **Tipo de aplicação** | Aplicação web responsiva (SPA), usada no navegador do celular, sem instalar nada |
| **Tecnologias** | Front: Vue 3 + TypeScript + Tailwind. API: Kotlin + Spring Boot. Testes: JUnit, Testcontainers e Vitest. Escolha registrada no ADR 0001 |
| **Armazenamento** | PostgreSQL. Tabelas do MVP: `usuarios` (com curso, cidade natal, cidade de estudo, WhatsApp, Pix e consumo do carro), `cidades`, `faculdades`, `viagens` (com ponto de encontro), `reservas`, a fila `emails_pendentes` e as sessões do Spring Session |
| **APIs externas** | Localidades do IBGE, carregadas uma vez por migration para o autocompletar de cidades (ADR 0003); link `wa.me` do WhatsApp para compartilhar e conversar, sem API paga. Fora do MVP: Resend para os avisos por e-mail (RF13), ativo quando o domínio de envio estiver configurado (#7) |
| **Serviços de IA** | Nenhum no produto. IA foi usada como apoio no desenvolvimento e na documentação, registrada em `trabalho-pratico/uso-de-ia.md` |
| **Execução e hospedagem** | Uma imagem Docker com front e API juntos, mais PostgreSQL e Caddy (HTTPS automático), em qualquer servidor com Docker (ADR 0005). Em produção desde 16/10 numa EC2 t4g.small da AWS em São Paulo, criada por script (`deploy/README.md`, #81). O crédito da conta atual dura até cerca de 24/11, antes do pitch; a migração para uma conta nova do grupo no Free Plan está na #83 |
| **Principais riscos técnicos** | (1) **Um único desenvolvedor** com 4 semanas até a E4: mitigado pelo corte de 13 para 8 funcionalidades; (2) reserva dupla da última vaga: trava na transação (`SELECT ... FOR UPDATE`) e teste de concorrência; (3) deploy deixado para o fim: servidor publicado junto com o fluxo principal; (4) **crédito da AWS acabar antes do pitch**: migrar para uma conta nova do grupo (#83); (5) link compartilhado aberto por quem não tem conta: a tela de detalhes é pública e só a reserva pede login |

**O que já está pronto (26/10):** repositório e CI; as 8 funcionalidades do MVP, com o ponto de encontro no anúncio (#94); RF10, RF11, RF12 e RF13 (#97); a taxa de reserva exibida só nas sessões de teste (#96); termos de uso, privacidade e exclusão de conta (#19); layout a partir de 320px com Lighthouse mobile ≥ 80 (#20); carga das cidades do IBGE e das faculdades do e-MEC; e o app publicado na AWS.

### 9.2. Plano de desenvolvimento até a E4

O plano inicial previa o fluxo principal completo em 02/11. Ele ficou pronto em 16/10, e o tempo que sobrou vai para os testes e para a oferta na rota piloto.

| Semana | Período | Entregas | Issues | Marco |
|---|---|---|---|---|
| 0 | até 16/10 | Perfil, anunciar, buscar com datas próximas, detalhes, compartilhar, reservar, valor/Pix/WhatsApp; servidor na AWS; acabamento mobile; cancelamento, calculadora e minha rota | #2–#5, #8–#11, #13, #14, #16, #18–#20, #73, #81 | ✅ **Fluxo principal completo em produção** |
| 1 | 17/10 – 22/10 | Avisos por e-mail; ponto de encontro no anúncio; conta AWS do grupo e migração da produção. As entrevistas com motoristas (#34) passaram para os testes da semana 3 | #17, #94, #83 | Produção garantida até o pitch |
| 2 | 23/10 – 29/10 | Convidar os motoristas da rota piloto a anunciar viagens reais; testes-piloto internos do roteiro. A taxa de teste na tela de reserva ficou pronta em 19/10 (#96) | #21 | **Entrega 3 (27/10)** |
| 3 | 30/10 – 05/11 | Testes com pelo menos 5 pessoas do público-alvo | #21 | Testes registrados |
| 4 | 06/11 – 10/11 | Correções que os testes apontarem e documento da Entrega 4 | #45 | **Entrega 4 (10/11)** |

**Se o prazo apertar,** o risco agora não é o software, e sim conseguir motoristas e participantes. Se faltar motorista real na rota piloto até 30/10, o teste do passageiro usa viagens anunciadas por integrantes do grupo, e o lado do motorista é medido só com quem anunciar de verdade.

### 9.3. Plano de validação do MVP

| Item | Definição |
|---|---|
| **Pergunta** | Quando estudantes do público-alvo usam o MVP, acham e reservam uma carona na data que precisam mais facilmente do que no grupo de WhatsApp? E os motoristas anunciam? |
| **Rota piloto** | **Lavras ⇄ Guapé**: a rota com mais gente na Entrega 2 (4 dos 6 entrevistados), com motorista (P04) e passageiros (P01, P02, P05). Sempre que possível, os testes usam viagens reais dessa rota |
| **Participantes** | Pelo menos 5 pessoas do público-alvo, uma por integrante. Pelo menos 2 motoristas e 3 passageiros, e pelo menos 1 pessoa de fora do círculo de Guapé. Integrantes do grupo não contam |
| **Formato** | Presencial ou por chamada, no celular do participante, com o link público. O facilitador dá a tarefa e **não explica como fazer**. Áudio gravado só com consentimento, como na Entrega 2 |
| **Tarefa do motorista** | "Anuncie a sua próxima viagem para casa e mande o link no grupo" |
| **Tarefa do passageiro** | "Encontre uma carona para a data em que você vai para casa e reserve." Uma das rodadas usa uma data sem viagem, para testar as datas próximas. O participante começa sem a cidade de estudo no perfil, para que a tarefa passe pela busca e não pela "Sua rota" da página inicial |
| **O que registrar** | Os 8 campos da seção 17.6 do enunciado (objetivo, tarefa, observação, dificuldade, comentário, percepção de valor, sugestão, decisão do grupo), mais tempo, erros e pedidos de ajuda. Um arquivo por teste em `trabalho-pratico/entrega-04/testes/` |
| **Taxa de reserva** | Na tarefa do passageiro, a tela de reserva mostra "Taxa de reserva: R$ 2,00" antes do botão de confirmar. Nada é cobrado. O facilitador anota se a pessoa continua, hesita ou desiste, e o que ela diz nesse momento. No fim, explica que a taxa era um teste e que nada foi cobrado (seção 3.2) |
| **Perguntas ao motorista** | "Hoje, como você divulga que vai viajar e acha quem vai junto?"; "Você prefere escolher quem vai ou aceitar por ordem de reserva?" (reserva automática); "Você anunciaria a mesma viagem toda semana por aqui? Já ouviu falar de fiscalização de carona?" (H5). Substituem as entrevistas complementares da #34 (seção 3.2) |
| **Perguntas depois da tarefa** | "Da última vez que você foi para casa, como achou a carona? Comparando com hoje, o que foi diferente?"; "O que faltou para você usar isso na próxima viagem?"; "Você paga alguma taxa hoje para achar carona ou passagem? Quanto?"; "Se a taxa de R$ 2,00 fosse cobrada de verdade, você reservaria por aqui ou voltaria para o grupo? Por quê?" (receita, seção 3.2) |
| **Responsáveis** | Um teste por integrante; consolidação no documento da Entrega 4 (#45) |

**Critérios de sucesso.** Medem comportamento, não opinião do tipo "você usaria?":

| Métrica | Sucesso | Ligação |
|---|---|---|
| Passageiros que acham e reservam a carona para a data pedida em menos de 2 minutos, sem ajuda | **4 de 5** ou mais | H4, lado do passageiro; RNF04 |
| Motoristas reais que publicam uma viagem de verdade na rota piloto | **2 ou mais** | H4, lado do motorista |
| Participantes que, na conversa, apontam uma vantagem concreta sobre o grupo de WhatsApp, com as próprias palavras registradas | **3 de 5** ou mais | Percepção de valor |
| Passageiros que confirmam a reserva vendo a taxa de R$ 2,00, sem desistir | **3 de 5** ou mais | Receita (seção 3.3) |
| Pedidos de ajuda por teste | No máximo 1 | RNF04 |

**Como vamos decidir.** Se os critérios forem atingidos, o MVP segue para as funcionalidades importantes (seção 6.2). Se o passageiro não achar viagem porque **falta oferta**, o problema é de ativação de motoristas e o pedido de carona (RF15) sobe de prioridade. Se ele achar, mas **não perceber vantagem** sobre o grupo, a hipótese H4 enfraquece e o grupo volta a avaliar a proposta de valor. Se a maioria **desistir diante da taxa**, o grupo testa um valor menor ou a cobrança só na primeira reserva do mês, e reforça as receitas complementares (bloco 5).

## 10. Checklist da Entrega 3 (seção 27)

| Pergunta | Resposta |
|---|---|
| A proposta de valor está clara? | Sim (seção 2) |
| O cliente prioritário está definido? | Sim: passageiro do Perfil A, com o motorista do Perfil B como lado da oferta (seção 2) |
| O Business Model Canvas está completo? | Sim, 9 blocos (seção 3.1), com as hipóteses em aberto (seção 3.2) e o modelo de receita (seção 3.3) |
| O Personal Business Model Canvas foi apresentado? | Sim, com as respostas dos 5 integrantes (seção 4) |
| O produto de software está descrito? | Sim (seção 5) |
| Existe uma jornada principal? | Sim (seção 5.1) |
| As funcionalidades foram priorizadas? | Sim, MoSCoW com evidência (seção 6) |
| O MVP está claramente delimitado? | Sim (seção 7) |
| Está claro o que ficou fora do MVP? | Sim (seções 6.2 a 6.4 e 7) |
| Existe um plano para desenvolver e validar? | Sim (seção 9) |

## Uso de inteligência artificial

Usamos o Claude Code (Anthropic) para organizar as decisões de escopo da issue #69 e redigir o rascunho deste documento a partir da Entrega 2, do documento de requisitos e da arquitetura. **Nenhum dado, participante ou resultado foi gerado por IA:** todos os números vêm da Entrega 2 e podem ser recalculados com `entrega-02/fontes/analise.py`. Os wireframes foram gerados por um script escrito com IA a partir da lista de telas da seção 8 e revisados pelo grupo. O Personal Business Model Canvas foi deixado para o grupo, porque descreve as próprias pessoas. O registro completo está em `trabalho-pratico/uso-de-ia.md`.
