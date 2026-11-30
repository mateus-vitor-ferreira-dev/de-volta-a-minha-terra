---
projeto: De volta à minha terra
tipo: entrega 5 — relatório final
data: 01/12/2026
tarefa: "#51"
---

<section class="capa">
  <img class="logo" src="../../frontend/src/assets/marca/horizontal-negativo.svg" alt="De volta à minha terra">
  <p class="rotulo">Seção 1 — Capa</p>
  <h1>Relatório final</h1>
  <p class="subtitulo">De volta à minha terra: caronas universitárias entre a cidade onde se estuda e a cidade onde se nasceu</p>
  <p class="curso">Empreendedorismo em Sistemas de Informação · UFLA · 2026/2</p>
  <div class="integrantes">
    <p>Mateus Vitor Ferreira</p>
    <p>Thales Maia Mendonça Negrão</p>
    <p>Carlos Eduardo Oliveira Ferreira Santos</p>
    <p>Gabriel Luis Moreira Cantanhede</p>
    <p>Maike Gabriel Rosa</p>
  </div>
  <p class="data">Lavras, 1º de dezembro de 2026</p>
  <p class="links">Repositório: github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra<br>
  Aplicação: devolta.digitalcodexa.com · Board: github.com/users/mateus-vitor-ferreira-dev/projects/6<br>
  Vídeo do pitch: youtu.be/rRDeVXUiVns</p>
</section>

## 2. Resumo executivo

O **De volta à minha terra** é uma plataforma web de caronas intermunicipais para estudantes universitários. O motorista anuncia uma viagem única ou recorrente, com vagas, ponto de encontro e valor de divisão de custos; o passageiro busca pela rota e pela data, reserva na hora e recebe o valor, a chave Pix e o WhatsApp do motorista. O pagamento da carona acontece direto entre as pessoas, fora da plataforma. A empresa cobra uma taxa de serviço do passageiro, separada do valor da vaga.

O problema foi identificado e validado com dados reais: **81%** dos 26 participantes do questionário tiveram dificuldade na última viagem para casa, e **42%** apontaram o horário como a maior dificuldade, à frente do preço. Dos entrevistados, **69%** já viajavam de carona; o grupo de WhatsApp era o canal mais usado (**35%**), enquanto **27%** usavam BlaBlaCar. A hipótese inicial de que o problema central era segurança foi enfraquecida: apenas **19%** marcaram confiança, contra **42%** que marcaram horário. A decisão foi reposicionar o produto para **“achar a carona da sua rota na data certa”**, mantendo a universidade como fonte de confiança e reduzindo o MVP de 13 para 8 funcionalidades essenciais.

O MVP foi publicado na release **v1.0.0**, em 26/11/2026, e evoluído na **v1.1.0**, em 30/11/2026. A aplicação está no ar, com API, banco, e-mails transacionais, CI/CD e testes automatizados. Os cinco testes presenciais com o público-alvo foram concluídos por **5 de 5 participantes sem ajuda**; quatro deles terminaram em menos de 1 minuto e 41 segundos, e o primeiro levou 8 minutos e 2 segundos por uma dúvida de interpretação da busca. Dois dos três passageiros aceitariam a taxa de reserva; o terceiro voltaria ao grupo de WhatsApp. O resultado confirma o valor do fluxo, mas mostra que clareza da busca, densidade de oferta e aceitação da taxa ainda precisam ser trabalhadas.

A viabilidade financeira simulada indica custo fixo de **R$ 327,53/mês**, investimento inicial de **R$ 1.794,00**, ponto de equilíbrio com **27 passageiros ativos/mês** e payback no **mês 6** no cenário base. A estrutura jurídica simulada é uma **sociedade limitada**, com 20% de quotas para cada um dos cinco sócios, capital de **R$ 20.000,00**, CNAE principal **6319-4/00** e enquadramento no **Simples Nacional — Anexo III (6%)**. A marca estava livre na base do INPI em 06/11/2026, e o código pertence à sociedade por cláusula contratual, com repositório público sem licença aberta.

A conclusão é que o empreendimento é **viável como projeto de nicho e de baixo custo**, desde que a operação comece por uma rota piloto, que a taxa seja testada com cobrança real e que a fronteira legal entre carona solidária e transporte remunerado seja confirmada por advogado antes da escala.

## 3. Introdução

Este relatório encerra o trabalho prático de **Empreendedorismo em Sistemas de Informação** da UFLA, no segundo semestre de 2026. Ele percorre o caminho completo exigido pela disciplina: problema, evidências, proposta de valor, modelo de negócio, MVP, validação com usuários, viabilidade, formalização simulada, propriedade intelectual, LGPD, uso de IA e próximos passos. O objetivo não é defender a ideia a qualquer custo, mas mostrar o que foi aprendido com dados reais e o que ainda precisa ser provado.

O texto está organizado na ordem da seção 19 do enunciado. A seção 2 resume os resultados; as seções 3 a 12 tratam da descoberta e do modelo; as seções 13 a 20 descrevem o software e a validação; as seções 21 a 38 analisam viabilidade, formalização, marca, dados e finanças; as seções 39 a 43 discutem riscos, ética, IA, próximos passos e conclusão; as seções 44 e 45 trazem referências e apêndices.

Uma observação de método: os números de pesquisa vêm das fichas de entrevista, do questionário e dos registros de teste. A IA foi usada para organizar, revisar e redigir, mas **não criou entrevistas, participantes, respostas ou resultados**. Quando a versão anterior da Entrega 4 divergiu da ficha registrada, a versão revisada em 30/11/2026 corrigiu o dado e este relatório usa a correção. Essa transparência é parte do aprendizado.

## 4. Problema e contexto

O problema de pesquisa foi formulado a partir de uma situação cotidiana: o estudante universitário que estuda longe de casa precisa voltar para a cidade natal com frequência, mas nem sempre encontra uma carona no horário e na data em que consegue viajar. A busca acontece em grupos de WhatsApp e Facebook, onde as mensagens se perdem, as vagas não são controladas e cada interessado precisa perguntar individualmente se ainda há lugar, quanto custa e de onde sai.

O contexto é o da **UFLA, em Lavras (MG)**. A universidade tinha **10.430 alunos de graduação** em 2026/1; cerca de **74%** eram de fora de Lavras, **77%** dos alunos de fora residiam em um raio de até 300 km e **54%** viajavam para casa ao menos duas vezes por mês. A cidade fica no Sul de Minas, região com muitas cidades pequenas e médias, cujas linhas de ônibus têm poucos horários e, em alguns casos, exigem baldeação. Para quem volta a cada 15 dias, o horário do ônibus raramente coincide com o fim da aula.

O problema não é a ausência total de oferta. É a **dificuldade de conectar oferta e demanda na mesma rota, na mesma data e no mesmo horário**, com informação confiável sobre vaga, preço e ponto de encontro. A carona existe, mas está dispersa em redes sociais e depende de conhecidos. O custo dessa ineficiência é tempo, dinheiro e ansiedade: o estudante perde tempo garimpando mensagens, paga mais caro no ônibus ou desiste de viajar.

Há também um contexto legal que atravessa o problema. O **DER-MG** e a legislação estadual tratam o transporte remunerado irregular como atividade sujeita a fiscalização. A carona solidária é permitida quando há rateio de custos, sem lucro e sem habitualidade profissional. O produto foi desenhado para reforçar esse caráter: o valor é uma divisão de custos, o pagamento vai direto ao motorista e a plataforma não intermedeia a viagem. Ainda assim, a **viagem recorrente** pode ser lida pela fiscalização como “atividade habitual”, o que é um risco a ser validado juridicamente. Esse risco foi tratado como hipótese desde a Entrega 1 e não foi resolvido pelo MVP.

## 5. Público-alvo

O público foi dividido em três perfis. O **Perfil A — passageiro** é o estudante sem carro, que estuda em Lavras e viaja para casa a cada 15 dias ou uma vez por mês, em cidades de até 300 km. É o usuário que sente mais a dor do horário e da organização. O **Perfil B — motorista** é o estudante com carro, que já oferece carona para conhecidos e divide combustível e pedágio, mas alcança pouca gente e repete as mesmas mensagens. O **Perfil C — fora do foco inicial** é o estudante que mora muito longe, para quem o preço do ônibus é a dor principal; ele não foi o centro do MVP.

| Perfil | Quem é | Dor principal | Comportamento atual | O que o produto oferece |
|---|---|---|---|---|
| **A — Passageiro** | Estudante sem carro, cidade de até 300 km, volta a cada 15 dias | Achar horário e data que sirvam; não saber se a vaga existe | Grupos de WhatsApp, Facebook, BlaBlaCar, ônibus | Busca por rota e data, datas próximas, reserva imediata, Pix e WhatsApp |
| **B — Motorista** | Estudante com carro que já leva conhecidos | Repetir anúncio, responder um a um, não saber quem vai | WhatsApp, Instagram, boca a boca | Anúncio único ou recorrente, link para o grupo, lista de passageiros, cálculo de custo |
| **C — Fora do foco** | Estudante de cidade muito distante | Preço da passagem | Ônibus, BlaBlaCar | Não é o foco inicial; pode usar a busca, mas o produto não resolve o preço |

A escolha do Perfil A como centro veio dos dados: **81%** do público teve dificuldade na última viagem, e **42%** apontaram o horário como a maior dificuldade. O Perfil B é o lado mais escasso da rede: sem motorista não há oferta, e a pesquisa mostrou que **6 de 7 usuários de aplicativo** também tiveram problema de horário, o que indica que os apps genéricos não resolvem a densidade local. O Perfil C foi deixado para depois porque o preço do ônibus é uma dor diferente, que exigiria outra proposta de valor.

## 6. Processo de descoberta

A descoberta seguiu três etapas. Primeiro, a **Entrega 1** levantou problemas candidatos e evidências secundárias: transporte, alimentação e moradia. A carona foi escolhida por ter dor frequente, público acessível e possibilidade de teste em pouco tempo. Foram formuladas hipóteses sobre frequência, dor, canais, disposição a pagar e risco legal.

Depois, a **Entrega 2** fez **6 entrevistas semiestruturadas** e um **questionário com 26 respostas válidas**, entre 1º e 13 de outubro de 2026. As entrevistas foram conduzidas por Carlos (5) e Mateus (1), com roteiro de problema, sem apresentar a solução. O questionário foi divulgado em grupos de estudantes e respondido por pessoas do público-alvo. Ao todo, o processo envolveu **32 interações reais** com pelo menos 27 pessoas. A análise foi feita com script de contagem e fichas de participante, e os resultados foram classificados contra as hipóteses.

Por fim, a **Entrega 3** transformou os achados em proposta de valor, Business Model Canvas, Personal Business Model Canvas e escopo do MVP. A **Entrega 4** construiu e testou o MVP com cinco pessoas. A **Entrega 5** consolidou viabilidade, formalização, marca, LGPD, finanças e pitch.

| Etapa | Método | Amostra | O que produziu | Limitação |
|---|---|---|---|---|
| E1 | Pesquisa secundária e ideação | Fontes públicas | Problema, público e hipóteses | Dados de imprensa e de anos diferentes |
| E2 | 6 entrevistas e questionário | 6 entrevistados; 26 respostas válidas | Evidências de dor, canais, preço e risco | Amostra pequena, concentrada em Guapé e em poucos cursos |
| E3 | Síntese e modelagem | 5 integrantes | Proposta de valor, BMC, PBMC e escopo | Canvas é hipótese, não prova |
| E4 | Teste de usabilidade | 5 participantes (3 passageiros, 2 motoristas) | Métricas de conclusão, tempo, erros e taxa | Teste presencial, amostra pequena; um consentimento não registrado |
| E5 | Viabilidade, formalização e finanças | Documentos e simulação | Parecer de viabilidade e plano | Projeções e custos são estimativas |

As limitações são relevantes. As entrevistas não foram uma amostra probabilística; duas pessoas entrevistadas eram motoristas; a maioria dos participantes era de Guapé ou de cidades próximas; e o questionário teve 26 respostas válidas, não 260. Os resultados servem para **orientar decisões**, não para generalizar para toda a UFLA. A triangulação entre entrevistas, questionário, concorrentes e testes reduz o risco de decisão baseada em uma única fonte, mas não o elimina.

## 7. Validação do problema

A validação confirmou que o problema é frequente e relevante, mas ajustou a hipótese central. Os principais achados foram:

| Achado | Número | Interpretação |
|---|---:|---|
| Teve dificuldade na última viagem para casa | **81%** | O problema é real e recorrente, não um caso isolado |
| Apontou o horário como maior dificuldade | **42%** | A dor principal é **quando** viajar, não apenas **com quem** |
| Apontou o preço como maior dificuldade | **35%** | O preço importa, mas não é a dor número um |
| Já viajou de carona | **69%** | O comportamento existe; falta organização |
| Usa grupos de WhatsApp/Facebook | **35%** | O canal atual é social e gratuito |
| Usa BlaBlaCar | **27%** | Há disposição para plataforma, mas oferta insuficiente em rotas pequenas |
| Usuários de app que também tiveram problema de horário | **6 de 7** | Apps genéricos não resolvem a densidade local |
| Confiança como fator principal | **19%** | A confiança é resolvida por conhecidos; não é a dor central |

As hipóteses da Entrega 1 foram revisadas:

| Hipótese | Formulação original | Resultado | Decisão |
|---|---|---|---|
| H1 | O estudante tem dificuldade frequente para voltar para casa | **Confirmada com ajuste**: 81% tiveram dificuldade; a frequência varia | Manter o problema, focar em quem volta a cada 15 dias |
| H2 | O horário é a principal dificuldade | **Confirmada**: 42%, à frente do preço (35%) | Focar a busca por data e horário, com datas próximas |
| H3 | O estudante não confia em carona com desconhecidos | **Enfraquecida**: 19% marcaram confiança; a rede resolve | Não construir reputação complexa no MVP; usar selo institucional |
| H4 | O passageiro não pagaria nada pela organização | **Rejeitada parcialmente**: 2 de 3 aceitaram a taxa; 1 voltaria ao grupo | Testar a taxa com cobrança real; manter gratuito o anúncio e a busca |
| H5 | O motorista teme fiscalização | **Não testada**: o tema apareceu, mas não foi medido | Consultar advogado antes de escalar a recorrência |
| H6 | O app precisa de chat interno e avaliações | **Rejeitada para o MVP**: WhatsApp resolve a conversa; avaliação é COULD | Deixar chat e avaliação fora do MVP |

A decisão da Entrega 2 foi **prosseguir com reposicionamento**: o produto não seria “a rede social segura de caronas”, mas **“a forma mais rápida de achar a carona da sua rota na data certa”**. A segurança continua importante, mas entra como **selo universitário opcional** e como consequência da reserva, não como promessa central. O MVP foi reduzido de 13 para **8 funcionalidades essenciais**, e o escopo passou a priorizar busca, reserva, contato e pagamento direto.

## 8. Evidências e aprendizados

A evidência mais forte veio da combinação entre o que as pessoas **dizem** e o que elas **fazem**. Nos testes, os participantes não precisaram de ajuda para concluir a tarefa, mas o primeiro teste revelou uma dúvida de interpretação: a participante não sabia se deveria buscar a cidade dela ou Guapé, e levou 8m02. Os outros quatro terminaram em 1m15, 1m40, 1m02 e 0m50. Isso mostra que o fluxo é aprendível, mas a **primeira tela ainda não explica bem o que é origem e o que é destino**.

Outro aprendizado veio da taxa. Dois passageiros aceitaram pagar 10% (R$ 2,50 a R$ 3,50) pela garantia da vaga; um disse que voltaria ao grupo porque prefere não gastar. A taxa não é rejeitada em bloco, mas também não é consenso. O motorista que travou na vírgula do preço pediu para salvar o carro no perfil; outro pediu atalho de WhatsApp para o passageiro. Essas sugestões viraram melhorias no produto, o que mostra o valor de testar antes de expandir.

| Aprendizado | Evidência | Consequência no produto |
|---|---|---|
| O problema é de **organização**, não de ausência de carona | 69% já viajam de carona; 81% têm dificuldade | Busca estruturada por rota e data, com vagas e reserva |
| O **horário** pesa mais que a confiança | 42% vs. 19% | Filtro por data, datas próximas e horário visível |
| O **WhatsApp** é aliado, não concorrente | 35% usam grupos; 6 de 7 usuários de app reclamam de horário | Link compartilhável e mensagem pronta para o grupo |
| A **taxa** é aceitável para parte do público | 2 de 3 passageiros aceitariam | Cobrar 10% com mínimo de R$ 2,00, mas testar de novo |
| O **motorista** quer menos repetição | Pedidos de carro salvo e lista de passageiros | Veículo no perfil, viagem recorrente e lista de reservas |
| A **busca** precisa de clareza | Teste 01 levou 8m02 por dúvida de origem/destino | Revisar textos e hierarquia da busca antes de novo teste |

O principal aprendizado de método foi **não tratar o canvas como prova**. A proposta inicial previa avaliações, chat e uma rede de confiança; os dados mostraram que o usuário já resolve a confiança via conhecidos e que o gargalo é a oferta no horário. O grupo aprendeu a separar **hipótese** de **evidência** e a registrar o que foi corrigido. A divergência entre a ficha do Teste 01 e o PDF original da E4 é um exemplo: a IA que organizou as anotações preencheu lacunas, e a revisão humana corrigiu o número. O registro de uso de IA documenta esse episódio.

## 9. Concorrentes e alternativas

O concorrente mais forte não é um aplicativo: é o **grupo de WhatsApp**. Ele é gratuito, já tem a demanda e resolve a confiança por meio de conhecidos. O problema é que não tem busca, não controla vagas, não mostra preço padronizado e não organiza a data. A plataforma não precisa substituir o grupo; precisa **alimentá-lo** com um link que leva à reserva.

| Alternativa | Uso na pesquisa | O que oferece | Limitação para o público UFLA | Oportunidade para o produto |
|---|---:|---|---|---|
| **WhatsApp/Facebook** | **35%** | Gratuito, rede existente, confiança | Mensagens se perdem; sem filtro por rota/data; sem controle de vaga | Link compartilhável, busca e reserva; o grupo continua sendo o canal |
| **BlaBlaCar** | **27%** | Marca conhecida, avaliações, alcance | Pouca oferta em rotas pequenas; 6 de 7 reclamaram de horário; taxa de 15% a 20% | Foco nas rotas da UFLA, taxa menor e filtro por faculdade |
| **Ônibus regular** | **19%** | Horário fixo, segurança jurídica | Preço alto (R$ 55 a R$ 158) e poucas linhas diretas | Carona direta por R$ 25 a R$ 50, ponto combinado |
| **Buser** | Incluído em apps | Preço baixo em grandes eixos | Só atende BH, Varginha, SP; embarque distante | Capilaridade em cidades pequenas |
| **Apps universitários** | **0%** (inativos) | Foco no campus | Descontinuados; não têm modelo de receita | Foco intermunicipal e sustentabilidade desde o início |
| **Waze Carpool** | Não citado | Carona urbana | Descontinuado no Brasil | Não é concorrente direto |

A análise competitiva mostra que **ninguém resolve simultaneamente** rota pequena, data, vaga em tempo real e preço transparente. BlaBlaCar tem marca, mas não densidade; o ônibus tem horário, mas não flexibilidade; o grupo tem demanda, mas não organização. A janela do produto é exatamente essa lacuna. Ao mesmo tempo, a existência de alternativas gratuitas impõe uma disciplina de preço: a taxa precisa ser percebida como pequena diante do benefício de garantir a vaga.

## 10. Proposta de valor

Para o **passageiro**: “Ache a carona da sua rota na data que você precisa, sem garimpar o grupo de WhatsApp.” A promessa é encontrar em poucos minutos uma viagem que já existe, com horário, valor, ponto de encontro e vaga confirmada. Para o **motorista**: “Anuncie uma vez, mande o link no grupo e saiba quem vai, sem responder um por um.” A promessa é reduzir o trabalho repetitivo de oferecer carona toda semana.

| Elemento | Passageiro | Motorista |
|---|---|---|
| **Trabalho do cliente** | Voltar para casa na data certa, com custo justo | Oferecer carona sem virar atendente de grupo |
| **Dor** | Não saber se há vaga; horário errado; mensagens perdidas | Repetir anúncio; negociar com cada pessoa; não saber quem confirmou |
| **Ganho** | Reserva imediata, valor claro, contato direto | Link pronto, lista de passageiros, recorrência |
| **Diferencial** | Busca por rota e data, datas próximas, selo UFLA | Viagem recorrente, cálculo de custo, compartilhamento no WhatsApp |
| **Prova** | 5/5 concluíram; 4/5 em menos de 1m41 | Motorista pediu carro salvo e lista de passageiros |
| **O que não prometemos** | Não somos transporte; não garantimos a viagem | Não somos app de motorista profissional; é rateio de custo |

A proposta evita duas armadilhas. A primeira é prometer **segurança total**: a plataforma verifica o e-mail institucional, mas não faz antecedentes, não monitora a viagem e não garante o comportamento do motorista. A segunda é prometer **preço de transporte**: a carona é divisão de custos, e a plataforma alerta quando o valor sugerido é ultrapassado. Essas limitações são explícitas nos termos e no produto, e reduzem o risco de expectativa errada.

## 11. Modelo de negócio

O modelo é de **plataforma de dois lados**, com receita do lado do passageiro. Anunciar, buscar e ver perfis é gratuito. O passageiro paga uma **taxa de reserva de 10% do valor da vaga, com mínimo de R$ 2,00**, separada do valor da carona. O valor da carona vai direto para o motorista por Pix. A plataforma não retém o dinheiro da viagem, não cobra do motorista e não intermedeia o pagamento da carona.

| Bloco do BMC | Conteúdo |
|---|---|
| **Segmentos** | Estudantes da UFLA que voltam para casa; motoristas estudantes; expansão para outros campi |
| **Proposta de valor** | Carona certa, na data certa, com reserva e contato direto; para o motorista, menos repetição |
| **Canais** | Grupos de WhatsApp por cidade, DCE, centros acadêmicos, repúblicas, QR Code no campus, link compartilhado |
| **Relacionamento** | Autoatendimento, suporte por e-mail, moderação de denúncias, comunidade |
| **Receita** | Taxa de 10% do passageiro, mínimo R$ 2,00; futuros serviços B2B e publicidade local |
| **Recursos** | Software, base de cidades do IBGE, marca, rede de motoristas, dados de rotas |
| **Atividades** | Desenvolver e operar a plataforma, atrair motoristas, moderar, medir, melhorar |
| **Parcerias** | DCE, CAs, repúblicas, universidades, provedores de hospedagem e e-mail |
| **Custos** | Servidor, domínio, contabilidade, jurídico, suporte, marketing orgânico |

O modelo tem três hipóteses críticas. A primeira é a **aceitação da taxa**: 2 de 3 passageiros aceitaram no teste, mas um voltaria ao grupo. A segunda é a **ativação do motorista**: sem oferta, o passageiro não volta. A terceira é a **recorrência**: a viagem semanal ou quinzenal é o que reduz o custo de aquisição e aumenta a frequência. O MVP testa a primeira e parte da segunda; a terceira foi implementada, mas ainda não foi testada em operação real por várias semanas.

## 12. Personal Business Model Canvas

O Personal Business Model Canvas foi usado para olhar a equipe como parte do modelo: quem tem tempo, competência, rede e dinheiro para sustentar o projeto. A leitura mostra um grupo pequeno, com habilidades complementares, mas com restrição de tempo e caixa.

| Integrante | Recursos e competências | Rede e acesso | Limitações | Papel no projeto |
|---|---|---|---|---|
| **Mateus** | Software, infraestrutura, produto, LGPD | Professores, comunidade de TI, fornecedores | Tempo dividido entre várias frentes | Produto, engenharia, deploy, slides e pitch |
| **Thales** | Pesquisa, síntese, marca, formalização | Entrevistados, rede acadêmica | Pouca experiência jurídica | Entrevistas, personas, formalização, marca |
| **Carlos** | Entrevistas, recrutamento, validação | Rede de estudantes | Sem tempo integral | Pesquisa de campo e plano de testes |
| **Gabriel** | Mercado, BMC, finanças, software | Rede de contatos e empresas | Curva de aprendizado em finanças | Modelo de negócio, viabilidade e recorrência |
| **Maike** | Documentação, concorrentes, escrita, front-end | Rede de estudantes e grupos | Tempo dividido com outras disciplinas | Entregas 2 e 3, relatório final, e-mails |

A equipe tem uma combinação rara para um trabalho acadêmico: alguém que constrói, alguém que pesquisa, alguém que vende e alguém que documenta. A principal restrição é **tempo**: todos são estudantes e nenhum está dedicado em tempo integral. O projeto foi desenhado para caber em **34 a 42 horas semanais** somadas, com escopo pequeno e automação. A segunda restrição é **dinheiro**: o investimento inicial é baixo, mas a operação real exigiria reserva para jurídico, suporte e imprevistos. A terceira é **experiência**: nenhum sócio tem empresa aberta, e a formalização é simulada; por isso o plano prevê contador e advogado antes da operação real.

## 13. Descrição da solução de software

O produto é uma **aplicação web responsiva**, acessível pelo navegador do celular, sem instalação. O motorista cria uma conta, cadastra o perfil, informa o veículo e publica uma viagem única ou recorrente, com origem, destino, data, horário, vagas, ponto de encontro e valor de divisão. O sistema gera um link e uma mensagem pronta para o WhatsApp. O passageiro busca por origem, destino e data, vê também datas próximas (±2 dias), abre os detalhes, reserva e recebe o valor total, a chave Pix e o WhatsApp do motorista. O contato e o pagamento acontecem fora da plataforma.

| Dimensão | Descrição |
|---|---|
| **Nome** | De volta à minha terra |
| **Tipo** | Plataforma web de caronas intermunicipais para universitários |
| **Usuário principal** | Estudante da UFLA que volta para casa com frequência |
| **Problema que resolve** | Dificuldade de achar carona na rota e na data certas |
| **Resultado esperado** | Reserva em poucos minutos, com valor e contato claros |
| **Escopo** | Cadastro, perfil, anúncio, busca, detalhes, reserva, Pix/WhatsApp, recorrência, e-mails |
| **Fora de escopo** | Chat interno, avaliações, pagamento dentro do app, rastreamento, transporte profissional |

O desenho segue três princípios. **Mobile-first**: a tela foi feita para 320 px e para uso em pé, no campus. **Mesma origem**: o Spring Boot serve o build do Vue e a API, o que simplifica cookies, CSRF e deploy. **Dados fora do app**: o pagamento da carona não passa pela plataforma, o que reduz risco regulatório e custo de intermediação. A plataforma cobra apenas a taxa de serviço, que é o produto.

## 14. Escopo do MVP

O MVP testa uma hipótese: **com busca por rota e data, o passageiro acha a carona mais fácil do que no grupo, e o motorista aceita anunciar no app**. O fluxo mínimo é: motorista anuncia → compartilha no WhatsApp → passageiro busca → vê detalhes → reserva → recebe Pix e WhatsApp → combina a viagem. Tudo o que não era necessário para esse fluxo ficou fora.

| Elemento | Definição |
|---|---|
| **Hipótese** | Busca estruturada + reserva imediata resolvem a dor melhor que o grupo |
| **Fluxo principal** | Anunciar, compartilhar, buscar, reservar, ver contato, combinar |
| **Dentro do MVP** | Cadastro/login, perfil, anúncio único e recorrente, busca com datas próximas, detalhes, reserva, Pix/WhatsApp, e-mails, Minha rota, calculadora |
| **Fora do MVP** | Chat, avaliações, pedido de carona, pagamento no app, rastreamento, app nativo |
| **Por que é suficiente** | Testa a dor central e o comportamento de reserva sem construir rede social |
| **Critério de sucesso** | 4 de 5 concluírem sem ajuda em até 2 min; maioria aceitar a taxa; motorista conseguir anunciar |
| **Resultado** | 5/5 concluíram; 2/3 aceitaram a taxa; 2 erros; 0 ajuda |

O escopo foi reduzido de 13 para 8 funcionalidades essenciais depois da E2. A decisão foi consciente: um MVP menor, com o fluxo completo, vale mais do que uma rede social incompleta. As funcionalidades SHOULD e COULD entraram depois da validação ou ficaram para o futuro. A recorrência, por exemplo, foi implementada porque o motorista que viaja toda semana é o caso de maior retenção, mas o teste não mediu retenção em várias semanas.

## 15. Funcionalidades

A tabela abaixo resume os requisitos funcionais e o estado no MVP publicado. “Entregue” significa que o fluxo está no app e foi coberto por teste automatizado ou manual; “fora do escopo” significa que não entrou na release.

| Código | Funcionalidade | Prioridade | Estado |
|---|---|---|---|
| RF01 | Cadastro e login | MUST | Entregue |
| RF02 | Perfil com WhatsApp, Pix e consumo do carro | MUST | Entregue |
| RF03 | Anunciar viagem única | MUST | Entregue |
| RF04 | Anunciar viagem recorrente | MUST | Entregue |
| RF05 | Buscar viagens, com filtro por faculdade | MUST | Entregue |
| RF06 | Detalhes da viagem | MUST | Entregue |
| RF07 | Reservar vaga com confirmação automática | MUST | Entregue |
| RF08 | Valor, Pix e WhatsApp após a reserva | MUST | Entregue |
| RF09 | Verificação universitária e selo | MUST | Entregue |
| RF10 | Minha rota na página inicial | MUST | Entregue |
| RF11 | Calculadora de divisão justa | MUST | Entregue |
| RF12 | Minhas viagens e reservas, com cancelamento | MUST | Entregue |
| RF13 | Notificações por e-mail | MUST | Entregue |
| RF14 | Vaga cativa em viagem recorrente | SHOULD | Entregue |
| RF15 | Pedido de carona | SHOULD | Fora do escopo |
| RF16 | Avaliação de usuários | COULD | Fora do escopo |
| RF17 | Chat interno | COULD | Fora do escopo |
| RF18 | Compartilhar no WhatsApp | SHOULD | Entregue |

As funcionalidades entregues cobrem o fluxo principal e os complementos que reduzem atrito: cálculo de custo, recorrência, vaga cativa, verificação e compartilhamento. O escopo inicial tinha 8 funcionalidades essenciais; a release incorporou também SHOULD/COULD priorizados, totalizando 15 requisitos entregues. As três pendências (RF15, RF16 e RF17) não bloqueiam a proposta central. O pedido de carona exigiria massa crítica de motoristas; a avaliação exige histórico; o chat concorre com o WhatsApp, que já é o canal natural. O roadmap deixa essas três para depois de a operação provar que há demanda e que a taxa funciona.

## 16. Jornada principal do usuário

A jornada do motorista e a do passageiro se encontram no mesmo link. O motorista publica uma vez; o passageiro encontra e reserva; os dois combinam no WhatsApp; o Pix vai direto. O quadro abaixo mostra o caminho completo.

| Passo | Motorista | Passageiro | O que o sistema faz |
|---:|---|---|---|
| 1 | Cria conta e completa o perfil | Cria conta e completa o perfil | Valida e-mail, guarda sessão segura |
| 2 | Informa veículo e ponto de encontro | Informa cidade natal e cidade de estudo | Salva dados e sugere rota |
| 3 | Publica viagem única ou recorrente | Busca por origem, destino e data | Lista viagens compatíveis e datas próximas |
| 4 | Copia a mensagem e compartilha no grupo | Abre os detalhes da viagem | Mostra horário, vagas, valor e ponto |
| 5 | Recebe a reserva | Reserva a vaga | Confirma na hora e trava a última vaga |
| 6 | Vê a lista de passageiros | Vê Pix e WhatsApp | Libera contato só para quem reservou |
| 7 | Combina no WhatsApp | Combina no WhatsApp | Não intermedeia a conversa |
| 8 | Recebe o Pix | Paga a carona direto | Não retém o valor da viagem |

A jornada foi desenhada para **não exigir que o usuário abandone o WhatsApp**. O link é o objeto que circula no grupo; a reserva é o que o grupo não oferece. A tela de sucesso mostra o valor da carona, a taxa de serviço e a chave Pix, com botão de copiar. O motorista vê quem reservou e pode remover um passageiro, o que libera a vaga e dispara e-mail. A privacidade é explícita: WhatsApp e Pix só aparecem para quem tem reserva confirmada na mesma viagem.

## 17. Tecnologias utilizadas

A aplicação é um **monólito modular** com frontend e backend na mesma imagem Docker. O frontend é uma SPA em **Vue 3.5, Vite 8, TypeScript 6, Pinia 4 e Tailwind CSS 4**. O backend é em **Kotlin 2.3, Spring Boot 4.1 e Java 21**, com Spring Data JPA, Bean Validation, Spring Security, Spring Session JDBC, Flyway e Actuator. O banco é **PostgreSQL 17**. A infraestrutura usa **Docker, Coolify, Hetzner, Traefik/Let’s Encrypt e GitHub Actions**.

| Camada | Tecnologia | Papel |
|---|---|---|
| **Frontend** | Vue 3.5, Vite 8, TypeScript 6, Pinia 4, Tailwind 4 | SPA mobile-first, acessível e responsiva |
| **Backend** | Kotlin 2.3, Spring Boot 4.1, Java 21 | API REST, regras de negócio, validação |
| **Banco** | PostgreSQL 17, Flyway | Dados, migrations versionadas, integridade |
| **Sessão** | Spring Security, Spring Session JDBC | Cookie HttpOnly, CSRF, bloqueio por tentativas |
| **E-mail** | Resend, fila `emails_pendentes`, ShedLock | Notificações assíncronas e recorrentes |
| **Infra** | Docker, Coolify, Hetzner, Traefik | Imagem única, HTTPS, deploy e backup |
| **CI/CD** | GitHub Actions, JUnit 5, Testcontainers, Vitest, axe-core | Lint, testes, build e deploy |
| **Observabilidade** | Actuator health/info, logs com IDs | Saúde, commit no ar e diagnóstico |

As decisões estão registradas nas ADRs 0001 a 0007. As principais: **sessão em vez de JWT** (ADR 0002), **imagem única sem Vercel** (ADR 0005), **produção no Coolify da Hetzner** (ADR 0006) e **taxa de 10% com mínimo de R$ 2,00** (ADR 0007). A arquitetura evita complexidade desnecessária: não há microsserviços, fila externa ou app nativo. O objetivo era entregar o fluxo completo com uma equipe pequena e um prazo curto.

## 18. MVP desenvolvido

O MVP foi publicado na **release v1.0.0**, em 26/11/2026, e recebeu a **v1.1.0**, em 30/11/2026. A aplicação está disponível em **devolta.digitalcodexa.com** e na URL compatível com a rede da UFLA, **elgditmwh6ckrzqhgxqu5xne.49.12.249.23.sslip.io**. O código está no GitHub, com CI em cada pull request e deploy automático depois dos testes. O `CHANGELOG.md` registra as mudanças.

| Item | Estado |
|---|---|
| **Release** | v1.0.0 (26/11/2026) e v1.1.0 (30/11/2026) |
| **Produção** | devolta.digitalcodexa.com e URL sslip.io para a rede da UFLA |
| **Fluxo principal** | Cadastro, anúncio, busca, reserva, Pix/WhatsApp, e-mails |
| **Complementos** | Recorrência, vaga cativa, verificação, calculadora, Minha rota, veículo, ponto combinável |
| **Testes** | 156 testes de backend e 223 de frontend na v1.0.0; CI completo antes do merge |
| **Infra** | Imagem Docker única, HTTPS, healthcheck, backup diário |
| **Documentação** | Requisitos, arquitetura, ADRs, rotas da API, deploy e demonstração |

O app foi validado tecnicamente em produção: login, perfil, anúncio, busca, reserva, e-mail e recorrência funcionaram. O teste manual em produção encontrou e corrigiu problemas de subdomínio de faculdade, máscara de Pix e WhatsApp, mesma cidade natal/estudo, data de início da recorrência e STARTTLS do e-mail. O envio real também foi testado: uma reserva gerou a mensagem “Reserva confirmada” e ela chegou a uma caixa externa em menos de um minuto. Esses ajustes mostram que o deploy real revela problemas que o ambiente local não mostra. O MVP não é um protótipo de tela: é uma aplicação com banco, autenticação, fila de e-mail e operação.

## 19. Validação do MVP

A validação aconteceu em **10/11/2026**, no campus da UFLA, com **5 participantes** do público-alvo: 3 passageiros e 2 motoristas. Cada sessão teve uma tarefa principal, observação e perguntas pós-tarefa. As fichas registram objetivo, tarefa, observação, dificuldade, comentário, percepção de valor, sugestão e decisão do grupo. O protocolo pedia consentimento no início; em uma ficha (Teste 04), o consentimento não foi registrado, o que é uma falha de processo a corrigir no próximo ciclo.

| Teste | Perfil | Tarefa | Tempo | Erros | Ajuda | Resultado |
|---|---|---|---:|---:|---:|---|
| 01 | Passageiro | Buscar Lavras → Guapé na sexta e reservar | **8m02** | 1 | 0 | Concluiu; dúvida de origem/destino; voltaria ao grupo com a taxa |
| 02 | Passageiro | Buscar Lavras → Varginha na sexta à noite | **1m15** | 0 | 0 | Concluiu; aceitou a taxa; dúvida sobre confirmação imediata |
| 03 | Motorista | Publicar Lavras → BH, 3 vagas, R$ 50 | **1m40** | 1 | 0 | Concluiu; travou na vírgula do preço; pediu carro salvo |
| 04 | Passageiro | Buscar Lavras → São João del-Rei no domingo | **1m02** | 0 | 0 | Concluiu; valorizou o selo; pediu mais destaque |
| 05 | Motorista | Abrir viagem e ver a lista de passageiros | **0m50** | 0 | 0 | Concluiu; pediu atalho de WhatsApp |

Os critérios de sucesso eram: **4 de 5 concluírem sem ajuda em até 2 minutos**, **maioria aceitar a taxa** e **motorista conseguir anunciar**. A conclusão sem ajuda foi **5/5**, mas apenas **4/5** ficaram abaixo de 2 minutos; o Teste 01 levou 8m02. A taxa foi aceita por **2 de 3** passageiros. O motorista conseguiu anunciar, com uma fricção de formatação. O resultado é **parcialmente positivo**: o fluxo funciona, mas a primeira experiência ainda tem atrito.

A versão revisada em 30/11/2026 corrigiu uma divergência importante. O PDF original da E4, organizado com apoio de IA a partir de anotações manuais, trazia **100% de aceitação** e **tempo médio de 1m18**; a ficha registrada do Teste 01 mostra **8m02** e **retorno ao grupo** se a taxa fosse cobrada. O relatório usa a ficha e a versão revisada. Esse episódio está registrado no `uso-de-ia.md` e é um alerta: IA pode preencher lacunas; a conferência humana é obrigatória.

A leitura qualitativa também importa. O Teste 01 não falhou por bug, mas por **interpretação**: a participante não sabia se buscava a cidade dela ou Guapé. O Teste 02 elogiou a visibilidade dos horários, mas quis saber se a confirmação era imediata. O Teste 03 gostou de não negociar com cada passageiro, mas travou na vírgula. O Teste 04 valorizou o selo e pediu mais destaque. O Teste 05 resumiu o valor para o motorista: “facilitou muito saber exatamente quem já garantiu a vaga”. Esses comentários orientaram as mudanças da seção 20.

## 20. Alterações realizadas após a validação

As mudanças foram priorizadas pelo impacto no fluxo principal e pelo custo. Nem tudo entrou antes da entrega; o que não entrou ficou registrado como próximo passo.

| Origem | Problema observado | Mudança | Estado |
|---|---|---|---|
| Teste 01 | Dúvida se a busca era pela cidade da pessoa ou por Guapé | Revisão dos textos e da hierarquia da busca | Planejado para o próximo ciclo |
| Teste 01 | Taxa faria a participante voltar ao grupo | Manter a taxa, mas testar com cobrança real e comunicar o benefício | Em validação |
| Teste 02 | Dúvida se a reserva era imediata | Texto e feedback de confirmação | Entregue |
| Teste 03 | Vírgula no campo de preço | Máscara e validação do campo | Entregue |
| Teste 03 | Digitar o carro a cada viagem | Veículo salvo no perfil e copiado para a viagem | Entregue na v1.1.0 |
| Teste 04 | Selo pouco visível | Mais contraste e destaque do selo | Entregue |
| Teste 05 | Sem atalho para o WhatsApp do passageiro | Atalho na lista de passageiros | Entregue |
| Teste 01/02 | Ponto de encontro pouco claro | Ponto fixo ou combinável, destacado no cartão | Entregue na v1.1.0 |

A mudança mais importante não foi visual: foi **de prioridade**. O teste mostrou que o passageiro entende o valor quando vê horário, preço e vaga juntos; o que atrapalha é a primeira decisão (origem/destino) e a dúvida sobre a confirmação. Por isso, o próximo ciclo deve simplificar a busca antes de adicionar funcionalidades. A recorrência e a vaga cativa já estão no app, mas ainda precisam ser testadas em uso real por várias semanas. A taxa precisa de um teste com cobrança de verdade, porque a intenção declarada não é o mesmo que o comportamento com dinheiro.

## 21. Viabilidade mercadológica

O mercado endereçável é grande, mas a entrada é hiperlocal. O **TAM** estimado é de **~1,5 milhão** de universitários que estudam fora do município de origem. O **SAM** da UFLA é de **~4.000 estudantes** em cidades de até 300 km, com retorno frequente. O **SOM** do ano 1 no cenário base é de **186 passageiros ativos/mês** (4,7% do SAM); no cenário otimista, **931** (23,3%). A expansão para UNIFAL, UFSJ, UNIFEI e UFV multiplica o mercado sem refazer o software.

| Nível | Escopo | Estimativa | Base |
|---|---|---:|---|
| **TAM** | Universitários no Brasil que estudam fora do município | ~1,5 milhão | IBGE/Censo 2022 e levantamento de mercado |
| **SAM** | UFLA, até 300 km, retorno frequente | ~4.000 | 10.430 alunos; 74% de fora; 77% até 300 km; 54% viajam 2x/mês |
| **SOM** | Ano 1, cenário base | 186 ativos/mês | 4,7% do SAM; 40 no mês 1, crescimento de 15% a.m. |
| **SOM otimista** | Ano 1, cenário otimista | 931 ativos/mês | 23,3% do SAM; 80 no mês 1, crescimento de 25% a.m. |

A demanda foi validada em parte: **81%** tiveram dificuldade, **69%** já usam carona e **5/5** concluíram o teste. A lacuna competitiva é clara: o grupo de WhatsApp é gratuito, mas não organiza; o BlaBlaCar tem marca, mas não tem densidade; o ônibus tem horário, mas não tem flexibilidade. A adoção, porém, depende de **oferta de motoristas**. O cenário base projeta 40 passageiros no mês 1 e 186 no mês 12; isso é plausível apenas se houver motoristas suficientes nas rotas. A estratégia de entrada começa por uma rota (Lavras–Guapé) e por motoristas que já oferecem carona, o que reduz o risco de marketplace vazio.

A leitura correta da viabilidade mercadológica é **condicional**: há demanda, há lacuna e há disposição para pagar em parte do público, mas o negócio só se sustenta se a densidade de motoristas crescer junto com a de passageiros. O projeto não precisa conquistar 4.000 pessoas no primeiro ano; precisa provar que uma rota funciona e que o modelo se repete.

## 22. Viabilidade técnica

A viabilidade técnica não é teórica: o software está em produção. A release **v1.0.0** trouxe o fluxo completo; a **v1.1.0** acrescentou veículo, ponto combinável e materiais do pitch. A arquitetura é um monólito modular em imagem Docker única, com PostgreSQL, Flyway, Spring Security, fila de e-mails e agendador com ShedLock. O CI roda lint, testes e build antes de cada merge; o deploy no Coolify publica a imagem e confere o commit no ar.

| Desafio | Solução | Evidência |
|---|---|---|
| **Overbooking da última vaga** | Transação com `SELECT ... FOR UPDATE` e cálculo de vagas por soma das reservas | Teste de concorrência com PostgreSQL real (Testcontainers) |
| **Viagem recorrente** | Regra semanal/quinzenal gera ocorrências comuns; restrição única por data | Testes automatizados e job idempotente |
| **E-mail fora do ar** | Fila `emails_pendentes` na mesma transação; envio assíncrono com retentativa | Reserva confirma mesmo se o SMTP falhar |
| **Sessão segura** | Cookie HttpOnly/Secure/SameSite, Spring Session JDBC, CSRF, BCrypt 12 | Testes de segurança e revisão de código |
| **Dinheiro** | Valores em centavos, sem ponto flutuante | Testes de máscara e cálculo |
| **Deploy** | Imagem única, HTTPS, healthcheck, backup diário | Produção no ar e `/actuator/health` |
| **Equipe pequena** | Escopo pequeno, automação, ADRs, CI | 156 testes de backend e 223 de frontend na v1.0.0 |

Os riscos técnicos remanescentes são de **operação**, não de arquitetura: custo de hospedagem, entrega de e-mail, suporte a picos, backup e monitoramento. A aplicação é pequena o suficiente para uma VPS; se a demanda crescer, o gargalo será o banco e a fila de e-mail, não o frontend. A decisão de não usar JWT, microsserviços ou app nativo reduziu custo e complexidade. A dívida técnica principal é a ausência de observabilidade avançada (métricas, alertas e tracing), que pode esperar a operação real.

## 23. Viabilidade operacional

A operação é **autoatendimento**. O motorista publica, o passageiro reserva, os dois combinam no WhatsApp e o Pix vai direto. A empresa não guarda dinheiro da carona, não faz curadoria de motoristas e não monitora viagens. Isso reduz custo e risco, mas também limita o controle sobre a qualidade. A moderação existe para denúncias e cancelamentos recorrentes; o suporte é por e-mail e comunidade.

| Papel | Responsabilidade | Carga estimada |
|---|---|---|
| **Produto e engenharia** | Corrigir bugs, evoluir, monitorar deploy | 10–15 h/semana |
| **Operação e suporte** | Responder usuários, moderar denúncias, acompanhar métricas | 5–8 h/semana |
| **Marketing e parcerias** | Ativar motoristas, divulgar nos grupos, falar com DCE/CAs | 8–10 h/semana |
| **Financeiro e jurídico** | Contabilidade, impostos, contratos, LGPD | 4–6 h/semana |
| **Diretoria** | Priorizar, decidir, representar | 2–4 h/semana |

A equipe somava **34 a 42 h/semana** no projeto acadêmico, o que é compatível com a operação inicial. O gargalo operacional é a **densidade de motoristas**: sem oferta, o passageiro não volta. A estratégia é ativar primeiro quem já oferece carona, dar ferramenta para reduzir trabalho e medir a taxa de resposta. O segundo gargalo é **suporte**: cancelamentos, remarcações e conflitos podem consumir tempo. O terceiro é **e-mail**: o plano gratuito da Resend tem limite diário; se a base crescer, será preciso plano pago ou outro provedor.

A operação é viável em escala pequena. Para escalar, será preciso **processo**: política de cancelamento, moderação, SLA de suporte, monitoramento de denúncias e um encarregado de dados. Nada disso justifica contratar antes de validar a demanda; o desenho enxuto é uma vantagem no começo, mas vira risco se a comunidade crescer sem suporte.

## 24. Viabilidade financeira inicial

A estrutura de custos é enxuta. O custo fixo mensal é de **R$ 327,53**: servidor (US$ 26/mês, cotado a R$ 5,20), domínio (R$ 40/ano) e contabilidade digital (R$ 189/mês). O investimento inicial é de **R$ 1.794,00**: JUCEMG (R$ 414), certificado e-CNPJ (R$ 180) e consulta jurídica preliminar (R$ 1.200). A contabilidade digital é custo mensal de R$ 189, já incluída nos R$ 327,53. A receita vem da taxa de **10% com mínimo de R$ 2,00**; com vaga média de R$ 35, a receita bruta é R$ 3,50 por reserva. Depois de 5% de devoluções, 0,99% de Pix e 6% de Simples, a receita líquida é **R$ 3,09 por reserva**; com 4 reservas/mês, **R$ 12,37 por passageiro ativo**. O break-even é **27 passageiros ativos/mês**.

| Indicador | Valor |
|---|---:|
| Investimento inicial | R$ 1.794,00 |
| Custo fixo mensal | R$ 327,53 |
| Receita bruta por reserva | R$ 3,50 |
| Receita líquida por reserva | R$ 3,09 |
| Receita líquida por passageiro ativo/mês | R$ 12,37 |
| Break-even | 27 passageiros ativos/mês |
| Margem líquida por reserva | 88,3% |
| Payback no cenário base | Mês 6 |

O risco financeiro é baixo no cenário base, mas as premissas são sensíveis. Se a taxa for rejeitada, a receita cai; se os motoristas não aderirem, o passageiro não volta; se o custo de aquisição subir, o LTV/CAC cai. A simulação não inclui salários de fundadores, o que é adequado para um projeto bootstrap, mas não para uma operação em tempo integral. O investimento inicial também não inclui marketing pago, desenvolvimento de app nativo ou reserva jurídica para disputas. A conclusão é que o projeto é **financeiramente viável em escala pequena**, mas ainda não é um negócio de tempo integral sem receita adicional.

## 25. Formalização empresarial simulada

A formalização é uma **simulação acadêmica**. O empreendimento não existe juridicamente, e os documentos não valem como contrato real. O objetivo é entender o processo, as escolhas e os custos. A estrutura escolhida foi a **sociedade limitada (Ltda)**, com cinco sócios, 20% de quotas cada um e capital social de **R$ 20.000,00**. A justificativa está nas seções 26 e 27; os CNAEs, na seção 28; o fluxo, na seção 29.

| Documento | Conteúdo | Situação |
|---|---|---|
| **Dossiê de formalização** | Estrutura, quadro societário, CNAEs e fluxo REDESIM/JUCEMG | Simulado |
| **Contrato social** | 13 cláusulas: sede, objeto, capital, administração, cessão, saída, PI e foro | Simulado |
| **Acordo de fundadores** | Dedicação, vesting, cliff, good/bad leaver, tag/drag e contas técnicas | Simulado |
| **Pesquisa de CNAEs** | Principal 6319-4/00; secundários 6202-3/00, 6201-5/01 e 6209-1/00 | Simulado |
| **Pesquisa tributária** | Simples Nacional, Anexo III (6%) e alternativa Anexo V (15,5%) | Simulado |

A formalização foi tratada como aprendizado, não como burocracia. O grupo pesquisou por que não seria MEI, EI, SLU ou S.A.; como seria a administração; o que acontece se um sócio sair; e como o código e a marca ficam na empresa. O contrato social e o acordo de fundadores foram separados do dossiê para deixar claro o que é visão geral e o que é cláusula. O resultado é um conjunto coerente, mas que precisaria de advogado e contador para valer na vida real.

## 26. Estrutura empresarial escolhida e justificativa

A **sociedade limitada** foi escolhida por quatro razões. Primeiro, **responsabilidade limitada**: os sócios respondem pelo capital, não pelo patrimônio pessoal, o que protege quem está começando. Segundo, **simplicidade**: o contrato social permite regras de entrada, saída, administração e lucro sem a complexidade de uma S.A. Terceiro, **cinco sócios**: a Ltda acomoda o grupo sem exigir conselho de administração. Quarto, **credibilidade**: a Ltda é familiar a fornecedores, contador e clientes.

| Estrutura | Por que não foi escolhida |
|---|---|
| **MEI** | O CNAE 6319-4/00 não está na lista permitida; o MEI não acomoda cinco sócios |
| **EI** | Responsabilidade ilimitada; não separa patrimônio pessoal do negócio |
| **SLU** | Um único sócio; não acomoda os cinco fundadores |
| **S.A.** | Custo e complexidade de governança desproporcionais ao estágio |
| **Associação** | Não tem finalidade lucrativa; não serve para cobrar taxa |
| **Cooperativa** | Governança e regulação incompatíveis com o modelo |

A Ltda também combina com o modelo de negócio: a empresa cobra uma taxa de serviço, tem receita própria e precisa de CNPJ para contratar hospedagem, e-mail, contador e, no futuro, meio de pagamento. A administração foi atribuída a **Mateus e Maike**, com poderes para representar a sociedade e limites para atos que exigem aprovação dos sócios. O acordo de fundadores complementa com **vesting de 36 meses, cliff de 12**, good/bad leaver, tag along e drag along. A escolha não é definitiva; se o negócio crescer e precisar de investidor, a estrutura pode migrar para uma S.A.

## 27. Quadro societário e capital social simulado

O capital social simulado é de **R$ 20.000,00**, dividido em cinco quotas iguais de **R$ 4.000,00**, 20% para cada sócio. Os dados de RG, CPF, nascimento e endereço são fictícios. A administração é de Mateus e Maike. O acordo de fundadores prevê que as quotas sejam adquiridas ao longo de **36 meses**, com **cliff de 12 meses**: quem sair antes de um ano não leva a parte integral. Se sair depois, leva a parte proporcional ao tempo cumprido; se for demitido por justa causa, perde a parte não vestida.

| Sócio | Quotas | Capital | Administração | Vesting |
|---|---:|---:|---|---|
| Mateus Vitor Ferreira | 20% | R$ 4.000,00 | Sim | 36 meses, cliff 12 |
| Thales Maia Mendonça Negrão | 20% | R$ 4.000,00 | Não | 36 meses, cliff 12 |
| Carlos Eduardo Oliveira Ferreira Santos | 20% | R$ 4.000,00 | Não | 36 meses, cliff 12 |
| Gabriel Luis Moreira Cantanhede | 20% | R$ 4.000,00 | Não | 36 meses, cliff 12 |
| Maike Gabriel Rosa | 20% | R$ 4.000,00 | Sim | 36 meses, cliff 12 |
| **Total** | **100%** | **R$ 20.000,00** | 2 administradores | — |

O capital de R$ 20.000,00 é simbólico, mas cumpre três funções: cobre o investimento inicial, dá lastro para os primeiros meses e estabelece a proporção das quotas. O acordo de fundadores também define **governança das contas técnicas**: repositório, nuvem, domínio e banco ficam em contas da empresa, com 2FA e pelo menos dois administradores. Sem isso, um sócio poderia levar o código ou perder o acesso em uma saída. A cláusula de propriedade intelectual do contrato social reforça que o código, as marcas, os domínios e os bancos pertencem à sociedade, não a cada pessoa.

## 28. Objeto social e CNAEs

O objeto social é a **intermediação de serviços e a disponibilização de informações em plataforma web**, com foco em caronas universitárias. O CNAE principal é **6319-4/00 — Portais, provedores de conteúdo e outros serviços de informação na internet**. Os secundários cobrem desenvolvimento, suporte e licenciamento de software.

| Código | Descrição | Papel |
|---|---|---|
| **6319-4/00** | Portais, provedores de conteúdo e outros serviços de informação na internet | Principal; plataforma e intermediação |
| **6202-3/00** | Desenvolvimento e licenciamento de programas de computador customizáveis | Desenvolvimento do produto |
| **6201-5/01** | Desenvolvimento de programas de computador sob encomenda | Serviços de software |
| **6209-1/00** | Suporte técnico, manutenção e outros serviços em tecnologia da informação | Suporte e manutenção |

A escolha do CNAE principal tem consequência tributária: **6319-4/00 não é permitido ao MEI**, o que afasta essa estrutura. Também influencia o enquadramento no Simples Nacional. O objeto social precisa ser redigido de forma ampla o suficiente para permitir a evolução do produto, mas específico o suficiente para não conflitar com transporte remunerado. A plataforma não presta o transporte; ela organiza a informação e cobra uma taxa de serviço. Essa distinção está nos termos e no contrato, mas precisa de validação jurídica.

## 29. Fluxo pesquisado para abertura da empresa

O fluxo simulado segue o caminho padrão de abertura de uma Ltda no Brasil, com foco em Minas Gerais. Primeiro, a **consulta de viabilidade** no REDESIM verifica nome, endereço e CNAE. Depois, o **contrato social** é registrado na **JUCEMG**. Em seguida, a empresa obtém o **CNPJ** na Receita Federal, faz a **inscrição municipal** (e estadual, se aplicável), obtém o **certificado digital e-CNPJ**, abre a **conta bancária PJ** e solicita o **alvará** de funcionamento. O processo é digital e pode ser feito em alguns dias, se a documentação estiver correta.

| Etapa | O que acontece | Custo estimado |
|---|---|---:|
| 1. Consulta de viabilidade | Nome, endereço e CNAE no REDESIM | Incluído |
| 2. Contrato social | Redação e assinatura dos sócios | Consulta jurídica: R$ 1.200 |
| 3. Registro na JUCEMG | Registro digital da Ltda | R$ 414 |
| 4. CNPJ e inscrições | Receita Federal, municipal e estadual | Incluído |
| 5. Certificado digital | e-CNPJ A1 | R$ 180 |
| 6. Conta bancária | Conta PJ e Pix | Gratuito |
| 7. Alvará e licenças | Prefeitura, bombeiros, sanidade | Variável |
| 8. Contabilidade | Rotina mensal | R$ 189/mês |

O custo inicial simulado é de **R$ 1.794,00**, com **R$ 327,53/mês** de operação. O fluxo tem pontos de atenção: o nome empresarial precisa ser compatível com a marca; o endereço pode ser comercial ou coworking; o CNAE precisa cobrir a atividade real; e o contrato social precisa prever a propriedade intelectual. A pesquisa não substitui contador e advogado, mas mostra que a abertura é acessível para um grupo de cinco estudantes com capital pequeno.

## 30. Marca e propriedade intelectual

A busca no **INPI** foi feita em **06/11/2026**, com base atualizada até 03/11/2026, pelo termo exato **“De volta a minha terra”**. Não foi encontrado registro ou pedido. O próprio INPI alerta que a ausência de resultado não garante o registro: o pedido passa por nova busca e exame técnico. A pesquisa foi feita apenas com o nome exato, sem variações e sem classes; antes do pedido, é preciso repetir com “De Volta à Minha Terra”, “Volta à Minha Terra” e classes de software/serviços.

![Busca no INPI em 06/11/2026, sem resultado para “De volta a minha terra”.](pesquisa-no-inpi.png)

A conclusão é que o nome estava **livre na base do INPI na data da busca**. O próximo passo é registrar a marca depois da abertura do CNPJ, em nome da empresa, e repetir a busca com variações. A marca não é o único ativo: o domínio, o código, a base de cidades e os dados de rotas também precisam de proteção. O contrato social e o acordo de fundadores tratam da titularidade; a marca é o ativo mais visível, mas não o único.

## 31. Titularidade e proteção do software

A **cláusula 11ª do contrato social** define que código-fonte, repositórios, marcas, domínios e bancos de dados pertencem à sociedade, não a cada sócio. O acordo de fundadores completa: repositórios, nuvem, domínio e bancos ficam em contas da empresa, com 2FA e pelo menos dois administradores. A cláusula também prevê **sigilo por 5 anos** e **não concorrência direta por 24 meses** após o desligamento.

No Brasil, o programa de computador é protegido pela **Lei nº 9.609/1998** independentemente de registro. O registro no INPI é opcional e serve como prova de autoria e data. O repositório é público para a avaliação da disciplina, mas **não tem licença aberta**: sem licença, valem todos os direitos reservados; qualquer pessoa pode ler, mas não pode usar, copiar, modificar ou distribuir sem autorização. A licença das dependências não dá licença ao código do projeto. Essa escolha combina com o modelo de negócio, porque o software é o produto da empresa.

| Ativo | Titularidade | Proteção | Próximo passo |
|---|---|---|---|
| **Código-fonte** | Sociedade | Lei 9.609/1998; contrato | Registro no INPI opcional |
| **Marca** | Sociedade | INPI, após registro | Pedido depois do CNPJ |
| **Domínio** | Sociedade | Registro.br | Manter em conta da empresa |
| **Banco de dados** | Sociedade | Contrato e LGPD | Política de acesso e backup |
| **Conteúdo** | Sociedade | Direito autoral | Licença de uso nos termos |

O ponto de atenção é a **saída de sócio**. Sem a cláusula, quem saísse poderia levar o código ou o domínio. Com a cláusula, a empresa mantém os ativos e o sócio recebe o valor das quotas, se houver. O acordo de fundadores reforça a governança das contas e o vesting. A proteção é adequada para o estágio, mas um advogado deve revisar antes de abrir a empresa de verdade.

## 32. Licenças e dependências tecnológicas

O levantamento olhou as **609 entradas dos lockfiles npm** e encontrou licenças permissivas: MIT, Apache-2.0, BSD, ISC e semelhantes. Não apareceu nenhuma licença **copyleft forte** (GPL, AGPL, LGPL). Isso significa que o projeto pode distribuir a imagem Docker sem abrir o código próprio. Três pontos ficaram para conferir: `memorystream`, dependência de desenvolvimento sem licença declarada; Lightning CSS (MPL-2.0) e `caniuse-lite` (CC-BY), usados só no build; e as dependências Gradle do backend, que não têm lockfile e não foram auditadas.

| Grupo | Licenças encontradas | Risco | Ação |
|---|---|---|---|
| Dependências npm de produção | MIT, Apache-2.0, BSD, ISC | Baixo | Manter avisos de licença |
| Dependências npm de build | MPL-2.0, CC-BY | Baixo | Não vão para a imagem final |
| `memorystream` | Sem licença declarada | Médio | Conferir antes de distribuir |
| Gradle backend | Não auditado | Médio | Auditar antes de distribuir fora da imagem |
| Código do projeto | Todos os direitos reservados | — | Não adotar licença aberta |

A conclusão é que as dependências **não impedem o uso atual**. O app é distribuído como serviço, não como biblioteca; a imagem Docker contém o código compilado, e o repositório público permite leitura, não reutilização. Se o projeto quiser distribuir o software fora da imagem, será preciso revisar as licenças e incluir avisos. O `docs/Licenças das dependencias.md` registra o levantamento.

## 33. Inventário de dados e análise inicial de LGPD

O app trata dados pessoais necessários para conectar motorista e passageiro. A análise é acadêmica, não é parecer jurídico. As bases legais são: **execução de contrato** para conta, perfil, viagens, reservas e e-mails; **consentimento** para verificação universitária e pesquisa; **legítimo interesse** para segurança, logs e bloqueio; e **obrigação legal** para registros de acesso por 6 meses (Marco Civil).

| Dado | Finalidade | Base legal | Retenção | Acesso |
|---|---|---|---|---|
| Nome, e-mail, senha | Conta e login | Contrato | Enquanto a conta existir | Titular e sistema |
| WhatsApp, Pix | Contato e pagamento da carona | Contrato | Enquanto a conta existir | Só participantes da reserva |
| Cidade natal/estudo, curso | Rota e selo | Contrato/consentimento | Enquanto a conta existir | Perfil público limitado |
| Viagens e reservas | Organizar caronas | Contrato | Histórico | Participantes |
| E-mails | Notificações | Contrato | Até o envio; conteúdo apagado | Sistema |
| Logs e sessão | Segurança | Legítimo interesse/legal | 6 meses a 1 ano | Equipe técnica |
| Pesquisa | Evidência acadêmica | Consentimento | Até a entrega; anonimizar | Grupo |

Os direitos do titular estão previstos: acesso, correção, exclusão, portabilidade (por canal de contato), informação sobre compartilhamento e revogação do consentimento da verificação. A exclusão de conta anonimiza nome, e-mail, WhatsApp e Pix, encerra sessões e preserva reservas sem identificação. As pendências são: ampliar a anonimização para foto, consumo, cidades e verificação; definir encarregado e contato de privacidade; definir prazos de guarda; confirmar DPA de Resend e Sentry; decidir portabilidade; publicar termos e política em rotas do app; e guardar a **versão** dos termos aceita.

Os riscos principais são: vazamento de WhatsApp/Pix para quem não reservou (mitigado por RN07 e teste de autorização); exposição de rotina e cidade de origem em viagens recorrentes; reserva falsa para colher contato; e anonimização incompleta. A análise recomenda revisar os documentos se o app passar a cobrar a taxa dentro da plataforma, porque isso muda o controlador, os fornecedores e o fluxo de dados.

## 34. Pesquisa tributária e cenários financeiros

O enquadramento simulado é o **Simples Nacional**. O CNAE principal **6319-4/00** não é permitido ao MEI, o que afasta essa opção. O Anexo III tem alíquota inicial de **6%** sobre a receita bruta até R$ 180.000/ano, aplicável mediante Fator R (folha/pró-labore ≥ 28%) ou enquadramento de serviços de tecnologia não privativos. O Anexo V tem **15,5%** e seria aplicável se o Fator R não fosse cumprido. A simulação usa 6%, que é a hipótese mais favorável e precisa ser confirmada com contador.

| Cenário | Ativos no mês 12 | Receita no mês 12 | Resultado no mês 12 | Receita 12 meses | Caixa acumulado | Payback |
|---|---:|---:|---:|---:|---:|---:|
| **Pessimista** | 34 | R$ 476,00 | +R$ 93,65 | R$ 4.751,14 | -R$ 1.055,75 | Não no ano 1 |
| **Base** | 186 | R$ 2.604,00 | +R$ 1.973,36 | R$ 16.286,00 | +R$ 8.662,38 | Mês 6 |
| **Otimista** | 931 | R$ 13.034,00 | +R$ 11.176,55 | R$ 57.545,86 | +R$ 39.083,72 | Mês 2 |

As premissas são: 4 reservas por passageiro ativo/mês, vaga média de R$ 35, taxa de 10% com mínimo de R$ 2,00, 5% de devoluções, 0,99% de Pix e 6% de Simples. O cenário base começa com 40 passageiros e cresce 15% ao mês; o pessimista, 20 e 5%; o otimista, 80 e 25%. A tabela mensal detalhada é a referência; a tabela-resumo de cenários usa arredondamentos diferentes. O risco não é o custo fixo, é a **adoção**. Se a taxa for rejeitada ou se os motoristas não aderirem, o cenário base não se realiza.

## 35. Precificação e modelo de cobrança

A **ADR 0007** definiu a taxa de **10% do valor da vaga, com mínimo de R$ 2,00**. A fórmula é `taxa = max(2,00; 0,10 × valor da vaga)`. Uma vaga de R$ 35 gera R$ 3,50; uma de R$ 50 gera R$ 5,00; uma de R$ 20 gera R$ 2,00. A taxa é cobrada do **passageiro**, separada do valor da carona, e é devolvida se o motorista cancelar ou remover o passageiro. Anunciar, buscar e ver perfis é gratuito.

| Valor da vaga | Taxa (10%) | Taxa efetiva | Quem paga |
|---:|---:|---:|---|
| R$ 20,00 | R$ 2,00 | 10,0% | Passageiro |
| R$ 25,00 | R$ 2,50 | 10,0% | Passageiro |
| R$ 30,00 | R$ 3,00 | 10,0% | Passageiro |
| R$ 35,00 | R$ 3,50 | 10,0% | Passageiro |
| R$ 50,00 | R$ 5,00 | 10,0% | Passageiro |

A lógica é cobrar do lado que tem menos poder de barganha e mais a ganhar com a garantia da vaga. O motorista é o lado escasso; cobrar dele reduziria a oferta. A taxa de 10% é menor que os 15% a 20% do BlaBlaCar e próxima da taxa de conveniência de sites de passagem (R$ 4 a R$ 6). O piso de R$ 2,00 protege a receita em viagens curtas. O valor da carona vai **100% para o motorista** por Pix; a plataforma não retém nem intermedeia a viagem. Se o app passar a processar o pagamento, a estrutura de custos e a análise de LGPD precisam ser refeitas.

## 36. Simulação da primeira operação comercial

A simulação mensal do cenário base começa com **40 passageiros ativos**, **160 reservas** e **R$ 560,00** de receita no mês 1. O crescimento é de 15% ao mês, com 4 reservas por passageiro. O investimento inicial de R$ 1.794 é amortizado no **mês 6**. Ao final de 12 meses, a operação tem **4.652 reservas**, **R$ 16.286,00** de receita bruta, **R$ 10.459,95** de resultado líquido e **R$ 8.662,38** de caixa acumulado.

| Mês | Ativos | Reservas | Receita | Resultado | Caixa acumulado |
|---:|---:|---:|---:|---:|---:|
| 0 | — | — | — | — | -R$ 1.794,00 |
| 1 | 40 | 160 | R$ 560,00 | +R$ 167,28 | -R$ 1.626,72 |
| 3 | 53 | 212 | R$ 742,00 | +R$ 328,10 | -R$ 1.057,11 |
| 6 | 81 | 324 | R$ 1.134,00 | +R$ 674,47 | +R$ 582,82 |
| 9 | 123 | 492 | R$ 1.722,00 | +R$ 1.194,02 | +R$ 3.595,85 |
| 12 | 186 | 744 | R$ 2.604,00 | +R$ 1.973,36 | +R$ 8.662,38 |
| **Total** | — | **4.652** | **R$ 16.286,00** | **+R$ 10.459,95** | **+R$ 8.662,38** |

A simulação considera devoluções, Pix e Simples. Não considera salários, marketing pago, app nativo ou reserva jurídica. O ponto de equilíbrio de **27 passageiros ativos/mês** é baixo, mas o crescimento de 15% ao mês é agressivo para um marketplace sem investimento. O cenário pessimista termina o ano com caixa negativo; o otimista, com caixa alto, mas depende de 931 ativos, o que exigiria operação e suporte muito maiores. A leitura realista é que o cenário base é possível **se a rota piloto funcionar** e se a taxa for aceita.

## 37. Estratégia inicial de entrada no mercado

A estratégia é **densidade geográfica em rede bilateral**: começar por uma rota, garantir motoristas, depois abrir passageiros. A rota piloto é **Lavras–Guapé**, a mais citada nas entrevistas. O objetivo das primeiras quatro semanas é demonstrar tração, confiabilidade e pontualidade antes de abrir novas rotas. A ativação do motorista é o lado crítico: abordagem direta a quem já oferece carona em grupos, oferta de link pronto e lista de passageiros.

| Fase | Foco | Ações | Métrica |
|---|---|---|---|
| **1. Preparação** | Motoristas | Convidar 5–10 motoristas da rota piloto; cadastrar veículo e ponto | Motoristas ativos |
| **2. Piloto** | Passageiros | Divulgar em grupos por cidade, DCE, CAs e repúblicas | Reservas na rota |
| **3. Repetição** | Recorrência | Ativar viagem semanal/quinzenal e vaga cativa | Passageiros recorrentes |
| **4. Expansão** | Novas rotas | Varginha, Três Pontas, Campo Belo, Alfenas, Pouso Alegre, Perdões, BH | Rotas com oferta |
| **5. Escala** | Outros campi | UNIFAL, UFSJ, UNIFEI, UFV | Novos SAMs |

Os canais são orgânicos: grupos de WhatsApp por cidade, DCE, centros acadêmicos, repúblicas, murais e QR Code. O CAC inicial é próximo de zero; o custo é tempo de relacionamento. A parceria com DCE/CAs dá credibilidade e acesso, mas não substitui a oferta. A expansão em espiral evita o erro de abrir muitas rotas sem densidade. A regra é simples: **só abrir uma rota quando houver motorista suficiente para o passageiro não sair frustrado**.

## 38. Métricas

As métricas foram divididas em **produto** e **negócio**. As de produto vêm dos testes e do app; as de negócio vêm da simulação e precisam ser medidas na operação real. O NPS é uma **meta**, não um resultado: os testes com 5 pessoas não têm tamanho para um NPS representativo.

| Métrica | Meta | Como medir | Situação |
|---|---:|---|---|
| Conclusão da reserva sem ajuda | ≥ 80% | Teste moderado e analytics | 5/5 nos testes |
| Tempo até a reserva | ≤ 2 min | Cronômetro/analytics | 4/5 abaixo de 1m41 |
| Erros por sessão | ≤ 1 | Observação | 2 erros em 5 testes |
| Aceitação da taxa | ≥ 50% | Teste com cobrança real | 2/3 declararam |
| CAC | < R$ 2,00 | Custo de mídia / novos usuários | Orgânico; a medir |
| LTV | ~R$ 148,00 | 12 meses × R$ 12,37 | Projeção |
| LTV/CAC | > 50:1 | LTV / CAC | Projeção |
| Churn de reserva | ≤ 5% | Cancelamentos / reservas | A medir |
| Frequência | 4 trechos/mês | Reservas / ativo | Premissa |
| NPS | ≥ 75 | Pesquisa pós-uso | A medir |
| Passageiros ativos | 186 no mês 12 | Banco | Projeção |
| Receita mensal | R$ 2.604 no mês 12 | Financeiro | Projeção |

As métricas de produto devem ser acompanhadas semanalmente no começo: buscas, reservas, cancelamentos, tempo de resposta do motorista e reclamações. As métricas de negócio devem ser acompanhadas mensalmente: CAC, LTV, churn, break-even e caixa. A métrica mais importante no início não é receita, é **retorno do passageiro**: quem reserva uma vez volta? Se não voltar, o problema é oferta ou confiança, não preço.

## 39. Riscos e limitações

O maior risco é **legal**, não técnico. O DER-MG pode interpretar a recorrência como transporte remunerado irregular, e a Lei estadual 23.941/2021 trata da fiscalização. A defesa é o rateio de custos, o pagamento direto e a ausência de lucro; ainda assim, é preciso consulta jurídica antes de escalar. O segundo risco é a **oferta de motoristas**: sem eles, o marketplace não funciona. O terceiro é a **aceitação da taxa**: 1 de 3 passageiros voltaria ao grupo. O quarto é a **privacidade**: rotina e cidade de origem podem expor usuários. O quinto é a **execução**: equipe pequena, prazo curto e pouca experiência jurídica.

| Risco | Probabilidade | Impacto | Mitigação |
|---|---|---|---|
| Fiscalização de transporte | Média | Alto | Consulta jurídica; rateio; sem lucro; termos claros |
| Falta de motoristas | Alta | Alto | Rota piloto; ativação direta; recorrência; link no grupo |
| Rejeição da taxa | Média | Alto | Teste com cobrança real; benefício claro; devolução |
| Vazamento de WhatsApp/Pix | Baixa | Alto | RN07; testes de autorização; logs com IDs |
| Exposição de rotina | Média | Médio | Limitar dados públicos; avaliar ocultar sobrenome |
| Reserva falsa | Média | Médio | Limitar cancelamentos; registrar histórico |
| E-mail não entregue | Média | Baixo | Fila; retentativa; provedor alternativo |
| Dependência de uma pessoa | Alta | Médio | Documentação; ADRs; CI; contas com 2 administradores |
| Projeção financeira otimista | Média | Médio | Cenário pessimista; medir e ajustar |
| Escopo maior que o tempo | Média | Médio | RF15–17 fora; foco no fluxo principal |

As limitações do trabalho são: amostra pequena (6 entrevistas, 26 respostas, 5 testes); concentração em Guapé; apenas 2 motoristas nos testes; um consentimento não registrado; teste com participantes do círculo da equipe; e ausência de teste de retenção em várias semanas. A IA ajudou a organizar, mas pode preencher lacunas; o episódio do Teste 01 mostra por que a conferência humana é obrigatória. O relatório não esconde essas limitações porque elas mudam a leitura dos resultados: o MVP é promissor, não comprovado em escala.

## 40. Privacidade, segurança, acessibilidade e ética

A privacidade foi tratada desde o desenho: **minimização** (só nome, e-mail e senha no cadastro; WhatsApp e Pix quando necessário), **finalidade** (cada dado ligado a um requisito), **transparência** (política e termos no cadastro), **segurança** (HTTPS, BCrypt 12, cookie HttpOnly/Secure/SameSite, CSRF, bloqueio após 5 tentativas, rate limit, logs com IDs) e **direitos** (acesso, correção, exclusão, portabilidade por canal). A exclusão de conta anonimiza os dados e encerra sessões; a retenção de logs segue o Marco Civil.

A **acessibilidade** foi tratada com layout mobile-first a partir de 320 px, alvos de toque de 44 px, contraste, tema claro/escuro, navegação por teclado e testes com axe-core. A meta de Lighthouse mobile ≥ 80 foi adotada como referência. A **ética de pesquisa** incluiu consentimento no início das entrevistas e testes, anonimização das fichas e proibição de fabricar dados. A falha de consentimento no Teste 04 é registrada como limitação e deve ser corrigida no próximo ciclo.

| Dimensão | Medida | Pendência |
|---|---|---|
| **Privacidade** | Minimização, bases legais, direitos, exclusão | DPO, prazos, versão dos termos, DPA |
| **Segurança** | HTTPS, BCrypt, sessão, CSRF, rate limit, logs | Monitoramento e alertas |
| **Acessibilidade** | 320 px, 44 px, contraste, teclado, axe-core | Teste com leitor de tela em produção |
| **Ética** | Consentimento, anonimização, não fabricar dados | Consentimento do Teste 04 |
| **Transparência** | Termos, política, registro de IA | Publicar rotas `/termos` e `/privacidade` |

A conclusão é que o projeto tem uma base de conformidade adequada para um MVP acadêmico, mas **não está pronto para operação comercial**. Antes de cobrar de verdade, precisa de encarregado, contratos com provedores, política de retenção, revisão jurídica e teste de segurança. A privacidade não é um documento no fim; é uma decisão de produto que limita o que o app coleta e mostra.

## 41. Uso de inteligência artificial

A IA foi usada como **apoio**, não como substituta de pesquisa. O registro completo está em `trabalho-pratico/uso-de-ia.md`, com data, ferramenta, finalidade, local, revisão humana e limitações. As ferramentas foram **Claude Code**, **Gemini**, **ChatGPT/Claude** e **OpenCode**. As atividades incluíram estruturar requisitos, propor arquitetura, criar a estrutura do software, organizar o board, redigir documentos, transcrever o questionário, pesquisar concorrentes, montar a simulação financeira, implementar funcionalidades, revisar PRs, preparar slides, roteiro e vídeo, e organizar este relatório.

| Ferramenta | Principais usos | Revisão humana | Limitação |
|---|---|---|---|
| **Claude Code** | Requisitos, arquitetura, código, testes, deploy, LGPD, documentos, pitch | Mateus revisou PRs, CI e produção | Pode criar suposições e preencher lacunas |
| **Gemini** | Simulação financeira, viabilidade, recorrência | Gabriel revisou fórmulas, taxas e regras | Projeções são estimativas |
| **ChatGPT** | Organizar fichas de teste, revisar textos | Thales revisou o documento; grupo corrigiu o Teste 01 | Pode trocar detalhes ao organizar anotações |
| **OpenCode** | Fechar a issue #101, organizar e redigir o relatório final, gerar PDF | Maike revisa antes do envio | Pode preencher lacunas; números precisam de conferência |

A regra do trabalho foi explícita: **não usar IA para fabricar entrevistas, participantes, respostas, depoimentos ou resultados**. A IA organizou o que pessoas reais disseram; não produziu o que elas teriam dito. O episódio do Teste 01 é o exemplo mais claro: a versão original do PDF, organizada com IA a partir de anotações, trazia 100% de aceitação e 1m18; a ficha registrada mostrava 8m02 e retorno ao grupo. A revisão humana corrigiu a versão de 30/11. Esse erro não foi escondido; está no registro e neste relatório.

As limitações percebidas são: a IA pode alucinar números, generalizar a partir de poucos dados, suavizar demais um resultado negativo e sugerir escopo maior do que o prazo. Por isso, cada número foi confrontado com a fonte; cada PR passou por CI; cada documento teve revisão humana. A IA acelerou a produção, mas não substituiu a decisão do grupo. O relatório final foi organizado com apoio do OpenCode e será revisado por Maike antes do envio.

## 42. Próximos passos

O próximo passo mais importante é **jurídico**, não técnico: consultar um advogado sobre a fronteira entre carona solidária e transporte remunerado, especialmente na viagem recorrente, e revisar os termos de uso e a cobrança da taxa. Em paralelo, a operação deve testar a taxa com **cobrança real** em uma rota piloto, porque a intenção declarada não é comportamento. Se a taxa for aceita, o modelo financeiro se sustenta; se não, é preciso calibrar o valor ou mudar a fonte de receita.

| Prioridade | Próximo passo | Por quê |
|---|---|---|
| **1** | Consulta jurídica sobre carona, recorrência e taxa | Maior risco do negócio |
| **2** | Teste com cobrança real na rota Lavras–Guapé | Validar a taxa e o fluxo |
| **3** | Ativar 5–10 motoristas antes de divulgar passageiros | Evitar marketplace vazio |
| **4** | Publicar termos e política em `/termos` e `/privacidade` | Conformidade e transparência |
| **5** | Definir DPO, prazos de retenção e DPA dos provedores | LGPD |
| **6** | Medir retenção, CAC, LTV e churn | Saber se o negócio funciona |
| **7** | Expandir para novas rotas e campi | Crescer com densidade |
| **8** | Avaliar RF15–17 (pedido, avaliação, chat) | Só depois da validação |
| **9** | Registrar a marca no INPI e o software, se necessário | Proteger ativos |
| **10** | Abrir a empresa de verdade | Formalizar a operação |

A release **v1.0.0** já foi publicada e a **v1.1.0** acrescentou veículo e ponto combinável. A issue #7 (e-mails em produção) foi concluída com o envio real pelo Gmail/Workspace; o domínio próprio com Resend e SPF/DKIM fica como melhoria futura. A issue #22 (release) está concluída. O próximo ciclo deve priorizar **clareza da busca**, **densidade de motoristas** e **cobrança real**, não novas funcionalidades.

## 43. Conclusão

O trabalho começou com uma ideia ampla — uma rede segura de caronas universitárias — e terminou com um produto mais específico e mais útil: **a carona certa, na data certa, para voltar para casa**. A pesquisa mostrou que o problema é frequente (81%), que o horário pesa mais que a confiança (42% vs. 19%) e que o grupo de WhatsApp é o concorrente real. O pivô não foi uma derrota; foi o resultado de ouvir os dados.

O MVP está no ar, com fluxo completo, testes automatizados e cinco testes com o público-alvo. O resultado é promissor, mas não conclusivo: 5/5 concluíram, 4/5 em menos de 1m41, 2/3 aceitariam a taxa, e o primeiro teste revelou uma dúvida de interpretação que precisa ser corrigida. A viabilidade financeira é boa em escala pequena, com break-even de 27 passageiros e payback no mês 6, mas depende de adoção e de oferta de motoristas. A formalização simulada, a marca, a LGPD e o registro de IA mostram que o grupo aprendeu o caminho completo, não só a programar.

A resposta final é **sim, o projeto é viável**, com três condições: validar a fronteira legal antes de escalar, testar a taxa com dinheiro real e garantir densidade de motoristas na rota piloto. Se essas condições forem cumpridas, o modelo pode se repetir em outros campi. Se não, o aprendizado continua valendo: o grupo sabe agora como transformar uma dor real em hipótese, testar, medir e decidir.

<div class="page-break"></div>

## 44. Referências

1. BRASIL. **Lei nº 13.709, de 14 de agosto de 2018** — Lei Geral de Proteção de Dados Pessoais (LGPD). Brasília, 2018.
2. BRASIL. **Lei nº 12.965, de 23 de abril de 2014** — Marco Civil da Internet. Brasília, 2014.
3. BRASIL. **Lei nº 9.609, de 19 de fevereiro de 1998** — Proteção da propriedade intelectual de programa de computador. Brasília, 1998.
4. BRASIL. **Lei Complementar nº 123, de 14 de dezembro de 2006** — Simples Nacional. Brasília, 2006.
5. MINAS GERAIS. **Lei nº 23.941, de 2021** — Fiscalização de transporte remunerado de passageiros. Belo Horizonte, 2021.
6. INPI. **Base de dados de marcas**. Busca em 06/11/2026. Disponível em: https://www.gov.br/inpi.
7. IBGE. **Censo Demográfico 2022**. Rio de Janeiro, 2023.
8. UFLA. **Anuário estatístico 2026/1**. Lavras, 2026.
9. DE VOLTA À MINHA TERRA. **Entrega 1 — Problema e oportunidade**. Lavras, 2026. Disponível em: `trabalho-pratico/entrega-01/entrega-01.md`.
10. DE VOLTA À MINHA TERRA. **Entrega 2 — Validação do problema e mercado**. Lavras, 2026. Disponível em: `trabalho-pratico/entrega-02/entrega-02.md`.
11. DE VOLTA À MINHA TERRA. **Entrega 3 — Proposta de valor, BMC e escopo do MVP**. Lavras, 2026. Disponível em: `trabalho-pratico/entrega-03/entrega-03.md`.
12. DE VOLTA À MINHA TERRA. **Entrega 4 — MVP funcional e validação**. Lavras, 2026. Disponível em: `trabalho-pratico/entrega-04/entrega_04_mvp_funcional_e_validacao.md`.
13. DE VOLTA À MINHA TERRA. **Entrega 4 — fichas dos testes**. Lavras, 2026. Disponível em: `trabalho-pratico/entrega-04/testes/`.
14. DE VOLTA À MINHA TERRA. **Análise de viabilidade**. Lavras, 2026. Disponível em: `trabalho-pratico/entrega-05/analise-de-viabilidade.md`.
15. DE VOLTA À MINHA TERRA. **Simulação financeira e comercial**. Lavras, 2026. Disponível em: `trabalho-pratico/entrega-05/simulacao-financeira.md`.
16. DE VOLTA À MINHA TERRA. **Marca e propriedade intelectual**. Lavras, 2026. Disponível em: `trabalho-pratico/entrega-05/marca-e-propriedade-intelectual.md`.
17. DE VOLTA À MINHA TERRA. **Análise inicial de LGPD**. Lavras, 2026. Disponível em: `trabalho-pratico/entrega-05/analise-lgpd.md`.
18. DE VOLTA À MINHA TERRA. **Inventário de dados**. Lavras, 2026. Disponível em: `trabalho-pratico/entrega-05/inventario-de-dados.md`.
19. DE VOLTA À MINHA TERRA. **Política de privacidade simulada**. Lavras, 2026. Disponível em: `trabalho-pratico/entrega-05/politica-de-privacidade.md`.
20. DE VOLTA À MINHA TERRA. **Termos de uso simulados**. Lavras, 2026. Disponível em: `trabalho-pratico/entrega-05/termos-de-uso.md`.
21. DE VOLTA À MINHA TERRA. **Registro das contribuições**. Lavras, 2026. Disponível em: `trabalho-pratico/contribuicoes.md`.
22. DE VOLTA À MINHA TERRA. **Registro do uso de IA**. Lavras, 2026. Disponível em: `trabalho-pratico/uso-de-ia.md`.
23. DE VOLTA À MINHA TERRA. **Documento de requisitos**. Lavras, 2026. Disponível em: `docs/requisitos.md`.
24. DE VOLTA À MINHA TERRA. **Arquitetura**. Lavras, 2026. Disponível em: `docs/arquitetura.md`.
25. DE VOLTA À MINHA TERRA. **ADRs 0001–0007**. Lavras, 2026. Disponível em: `docs/adr/`.
26. DE VOLTA À MINHA TERRA. **Changelog**. Lavras, 2026. Disponível em: `CHANGELOG.md`.
27. DE VOLTA À MINHA TERRA. **Licenças das dependências**. Lavras, 2026. Disponível em: `docs/Licenças das dependencias.md`.
28. DE VOLTA À MINHA TERRA. **Deploy e operação**. Lavras, 2026. Disponível em: `deploy/README.md`.
29. BLABLACAR. **Termos e condições**. Disponível em: https://www.blablacar.com.br.
30. BUSER. **Site e condições**. Disponível em: https://www.buser.com.br.

<div class="page-break"></div>

## 45. Apêndices

### Apêndice A — Registro das contribuições dos integrantes

O registro completo, com issues, PRs, commits e correções do board, está em `trabalho-pratico/contribuicoes.md`. A tabela abaixo resume a contribuição de cada integrante.

| Integrante | Principais contribuições | Pitch |
|---|---|---|
| **Carlos Eduardo Oliveira Ferreira Santos** | Roteiro e recrutamento das entrevistas; 5 das 6 entrevistas; plano de desenvolvimento e validação do MVP | Problema, público-alvo e demonstração como passageira |
| **Gabriel Luis Moreira Cantanhede** | Concorrentes; proposta de valor e BMC; análise de viabilidade; simulação financeira; viagem recorrente e vaga cativa | Gancho, evidências, modelo de negócio e viabilidade |
| **Maike Gabriel Rosa** | Documento da E2 e decisão; PBMC; documento da E3; relatório final; e-mails e ponto de encontro no app | Proposta de valor, mercado, primeiros clientes e próximos passos |
| **Mateus Vitor Ferreira** | Formalização do grupo; E1; escopo do MVP; maior parte do software e da infraestrutura; LGPD; slides, roteiro e vídeo | Capa, MVP, demonstração como motorista e viabilidade técnica |
| **Thales Maia Mendonça Negrão** | Síntese das entrevistas e personas; wireframes; marca e propriedade intelectual; formalização simulada; verificação universitária | O que aprendemos, validação, formalização e marca |

### Apêndice B — Mapa de evidências

| Evidência | Onde está | Seções do relatório |
|---|---|---|
| Entrevistas e questionário | `trabalho-pratico/entrega-02/` | 6, 7, 8 |
| Fichas dos testes | `trabalho-pratico/entrega-04/testes/` | 19, 20 |
| Documento da E4 revisado | `trabalho-pratico/entrega-04/entrega_04_mvp_funcional_e_validacao.md` | 19, 20 |
| Análise de viabilidade | `trabalho-pratico/entrega-05/analise-de-viabilidade.md` | 21–24 |
| Simulação financeira | `trabalho-pratico/entrega-05/simulacao-financeira.md` e `.xlsx` | 24, 34–38 |
| Formalização | `trabalho-pratico/entrega-05/dossie-de-formalizacao.pdf` e contratos | 25–29 |
| Marca e PI | `trabalho-pratico/entrega-05/marca-e-propriedade-intelectual.md` | 30–32 |
| LGPD | `trabalho-pratico/entrega-05/analise-lgpd.md` e inventário | 33, 40 |
| Registro de IA | `trabalho-pratico/uso-de-ia.md` | 41 |
| Contribuições | `trabalho-pratico/contribuicoes.md` | 45 |

### Apêndice C — Checklist do pacote final

| Item do enunciado | Situação |
|---|---|
| Relatório final em PDF | Este documento |
| Análise de viabilidade | Entregue |
| Dossiê de formalização | Entregue |
| Contrato social | Entregue |
| Acordo de fundadores | Entregue |
| Pesquisa de CNAEs | Entregue no dossiê |
| Marca e propriedade intelectual | Entregue |
| Inventário de dados e privacidade | Entregue |
| Simulação financeira | Entregue |
| Slides | Entregue |
| Link do vídeo | youtu.be/rRDeVXUiVns (não listado, 10:27) |
| Registro de contribuições | Entregue |
