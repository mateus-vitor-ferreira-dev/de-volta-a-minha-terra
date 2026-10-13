---
projeto: De volta à minha terra
tipo: guia do trabalho prático
data: 29/09/2026
---

# Trabalho prático — o que precisamos fazer

**Disciplina:** Empreendedorismo em Sistemas de Informação — Prof. Johnatan Oliveira — UFLA, 2026/2

**Período:** 29/09/2026 a 01/12/2026 · **Enunciado completo:** [`enunciado.pdf`](enunciado.pdf)

Este guia resume o enunciado e liga cada exigência a uma tarefa do [board][board]. Na dúvida, **o enunciado vale mais que este resumo**.

## 1. A ideia central

> O objetivo não é simplesmente "criar um aplicativo". O grupo deverá identificar um problema real, investigar o mercado, conversar com potenciais usuários ou clientes, formular hipóteses, propor um modelo de negócio e desenvolver um MVP de software que permita testar a principal proposta de valor. — enunciado, capa

O caminho que precisa aparecer no trabalho:

**Problema → Cliente → Evidências → Oportunidade → Proposta de valor → Modelo de negócio → MVP → Validação → Viabilidade → Pitch**

## 2. Onde está a nota

Cada uma das cinco entregas vale **20%**. Na avaliação geral, os critérios pesam assim (enunciado, seção 21):

| Critério | Peso | O que isso significa para nós |
|---|:-:|---|
| Validação com usuários | **15** | Entrevistas reais, com gente do público-alvo, bem registradas e analisadas |
| Problema e oportunidade | 10 | Problema específico, sustentado por evidências (Entrega 1) |
| Pesquisa de mercado e concorrentes | 10 | Nunca dizer que não há concorrente; BlaBlaCar, Buser, ônibus e grupos de WhatsApp existem |
| Aprendizado e uso das evidências | 10 | Mudar de ideia quando os dados mandarem, e registrar por quê |
| Proposta de valor e modelo de negócio | 10 | Coerência entre problema, cliente, valor e receita |
| Definição do produto e MVP | 10 | MVP **pequeno** e ligado à hipótese principal |
| Software e demonstração | 10 | O fluxo principal funcionando de ponta a ponta |
| Documentação, organização e rastreabilidade | 10 | Board, issues, commits e documentos mostrando quem fez o quê e quando |
| Pitch e comunicação | 10 | Vídeo objetivo, baseado em evidências, com o software em uso |
| Validação do MVP | 5 | Testes com usuários de verdade, não com os integrantes |

**A conclusão mais importante:** o software vale 15 de 100. Um MVP menor, bem fundamentado em entrevistas, vale mais que um sistema grande sem evidência de que resolve um problema real (enunciado, seção 1).

## 3. Calendário

| Marco | Data | Tema | Pasta | Tarefas |
|---|---|---|---|---|
| **E1** | **29/09** | Problema e oportunidade | [`entregas/entrega-01/`](entregas/entrega-01/entrega-01.pdf) | [milestone E1][e1] |
| **E2** | **13/10** | Validação do problema e mercado | [`entregas/entrega-02/`](entregas/entrega-02/entrega-02.pdf) | [milestone E2][e2] |
| **E3** | **27/10** | Proposta de valor, modelo de negócio e MVP | `entregas/entrega-03/` | [milestone E3][e3] |
| **E4** | **10/11** | MVP funcional e validação | `entregas/entrega-04/` | [milestone E4][e4] |
| **E5** | **01/12** | Entrega final e pitch | `entregas/entrega-05/`, com o relatório final e o pitch | [milestone E5][e5] |

O board usa **semanas de 7 dias** (Semana 1 = 29/09 a 05/10) e tem o campo **Entrega** para filtrar por marco.

## 4. As entregas, uma a uma

### E1 — Problema e oportunidade (29/09)

**Pergunta:** existe um problema relevante que justifique investigar uma oportunidade de negócio?

| O que entregar | Tarefa | Responsável |
|---|---|---|
| Grupo formalizado e professor com acesso ao repositório e ao board | [#28](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/28) | Mateus |
| Documento: 3 problemas considerados, problema escolhido, público preliminar, evidências secundárias, soluções atuais, hipóteses e plano para a E2 | [#29](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/29) | Mateus |

Checklist do enunciado: seção 25. **Não precisa** de telas, logotipo ou solução detalhada nesta etapa.

### E2 — Validação do problema e mercado (13/10)

**Pergunta:** as pessoas que imaginamos realmente têm esse problema e o consideram relevante?

| O que entregar | Tarefa | Responsável |
|---|---|---|
| Roteiro de entrevista (sem perguntas indutivas) e recrutamento | [#30](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/30) | Carlos |
| **≥ 8 interações reais, sendo ≥ 5 entrevistas semiestruturadas** — 10 entrevistas, 5 do Carlos e 5 do Gabriel; o ideal é 5 com quem dá carona e 5 com quem vai | [#33](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/33) · [#34](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/34) | Carlos e Gabriel |
| Análise de **≥ 5 concorrentes** (solução, público, funcionalidades, acesso, receita, preço, pontos fortes, limitações, oportunidade) | [#37](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/37) | Maike |
| Síntese: padrões, hipóteses confirmadas/enfraquecidas/rejeitadas, personas, problema e público revisados | [#36](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/36) | Thales |
| Documento com os 18 itens da seção 15.5 e a **decisão**: prosseguir, prosseguir com ajustes, pivotar ou abandonar | [#38](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/38) | Maike |
| Revisão dos requisitos e do escopo com as evidências | [#12](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/12) | Todos |

**Não vale como validação:** opinião dos integrantes, respostas geradas por IA, entrevistas fictícias, gente fora do público-alvo, perguntas indutivas, "você usaria meu aplicativo?" e questionário sem análise.

### E3 — Proposta de valor, modelo de negócio e MVP (27/10)

**Pergunta:** que valor podemos criar para esse público e qual é a menor solução de software necessária para testar essa proposta?

| O que entregar | Tarefa | Responsável |
|---|---|---|
| Proposta de valor e **Business Model Canvas** (9 blocos) | [#39](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/39) | Gabriel |
| **Personal Business Model Canvas** da equipe | [#40](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/40) | Maike |
| Visão do produto, jornada principal, priorização (MoSCoW) e **escopo do MVP** com hipótese e critério de sucesso | [#41](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/41) | Mateus |
| **Wireframes** do fluxo principal | [#42](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/42) | Thales |
| Planejamento técnico mínimo, plano de desenvolvimento e **plano de validação do MVP** | [#43](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/43) | Carlos |
| Documento com os 10 artefatos da seção 16.9 | [#44](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/44) | Maike |

Boa parte já existe: o [documento de requisitos](../docs/requisitos.md) (priorização MoSCoW, escopo, critérios de aceite) e a [arquitetura](../docs/arquitetura.md) (planejamento técnico). A E3 precisa **reescrevê-los à luz das entrevistas**, não só copiá-los.

### E4 — MVP funcional e validação (10/11)

**Pergunta:** quando usuários representativos usam o MVP, eles percebem o valor que imaginamos?

O **fluxo principal** que precisa funcionar de ponta a ponta, publicado na internet:

**Motorista anuncia a viagem → passageiro encontra por rota e data → vê os detalhes → reserva a vaga → recebe o valor, a chave Pix e o WhatsApp do motorista**

| O que entregar | Tarefa | Semana |
|---|---|:-:|
| Deploy, cidades do IBGE, cadastro e login | [#3](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/3) · [#4](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/4) · [#2](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/2) | 1 |
| Perfil (WhatsApp, Pix) e anunciar viagem | [#5](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/5) · [#8](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/8) | 2 |
| Busca com filtro por faculdade e detalhes | [#10](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/10) · [#11](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/11) | 3 |
| Reserva e contato após a reserva | [#13](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/13) · [#14](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/14) | 4 |
| Acabamento mobile e Lighthouse | [#20](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/20) | 5 |
| **Testes com ≥ 5 pessoas do público-alvo** (1 por integrante) | [#21](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/21) | 6 |
| Documento: links, instruções, fluxo com capturas, evidências dos testes, problemas e mudanças | [#45](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/45) | 6 |

Não é obrigatório nesta entrega: sistema completo, arquitetura de produção, design perfeito ou funções secundárias (enunciado, 17.5). Por isso viagem recorrente, verificação universitária, calculadora, cancelamento e e-mails ficam **depois** da E4, na ordem de prioridade que a E2 e a E3 confirmarem.

### E5 — Entrega final e pitch (01/12)

| O que entregar | Tarefa | Responsável |
|---|---|---|
| Viabilidade mercadológica, técnica, operacional e financeira | [#46](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/46) | Gabriel |
| Formalização simulada: estrutura, quadro societário, CNAEs, fluxo de abertura, **contrato social** e **acordo de fundadores** | [#47](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/47) | Thales |
| Marca (INPI), titularidade do software e licenças | [#48](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/48) | Thales |
| Inventário de dados e documentos de privacidade (LGPD) | [#49](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/49) | Mateus |
| Simulação financeira e comercial: tributos, preço, primeira operação, entrada no mercado | [#50](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/50) | Gabriel |
| **Relatório final em PDF**: 10 a 25 páginas, 45 seções na ordem da seção 19 | [#51](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/51) | Maike |
| **Slides e vídeo de 10 a 15 min no YouTube**, com todos aparecendo e o software em uso | [#52](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/52) | Todos |
| Software: recorrência, verificação universitária, e-mails, cancelamento, calculadora, LGPD e release | [#6](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/6) · [#7](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/7) · [#9](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/9) · [#15](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/15) · [#16](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/16) · [#17](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/17) · [#18](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/18) · [#19](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/19) · [#22](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/22) | — |

O pacote final tem 21 itens (enunciado, seção 18.2). O relatório final e o registro das contribuições dos integrantes fecham o trabalho.

## 5. Regras que não podem ser quebradas

| Regra | Consequência | Como garantimos |
|---|---|---|
| Fabricar entrevistas, testes, dados ou evidências — **inclusive com IA** | **Nota zero** | Toda evidência vem de uma pessoa real e fica registrada em [`pesquisa/`](pesquisa/) |
| Plágio ou cópia substancial | **Nota zero** | Toda fonte é citada com link |
| Integrante sem participação comprovada | Nota individual reduzida | Cada integrante tem um teste do MVP e artefatos com o próprio nome no board; Carlos e Gabriel, também as entrevistas |
| Software sem relação com o problema validado | Penalização nos critérios centrais | Toda funcionalidade do MVP cita a hipótese que testa |
| Entrega fora do prazo | Desconto | Milestones do board com as datas das entregas |
| Link inacessível | Item tratado como não entregue | Repositório e vídeo acessíveis ao professor antes de cada envio |

**Ética com participantes (seção 22):** explicar a finalidade acadêmica, coletar só o necessário, preservar a identidade (`Participante 1`, não o nome), não compartilhar gravações sem autorização e guardar as evidências com cuidado.

**Uso de IA (seção 23):** é permitido para brainstorming, revisão, código, protótipos e documentação, e **deve ser declarado**. O registro fica em [`uso-de-ia.md`](uso-de-ia.md) e vira a seção "Uso de Inteligência Artificial" do relatório final.

## 6. Como o repositório está organizado

```text
trabalho-pratico/            TUDO O QUE É DA DISCIPLINA
├── README.md                este guia
├── enunciado.pdf            o trabalho
├── uso-de-ia.md             registro do uso de IA
├── entregas/
│   └── entrega-01/ …        só o PDF de cada entrega, exatamente como foi enviado
├── documentos/
│   └── entrega-01/ …        fontes dos PDFs: markdown, scripts de análise, gráficos e imagens
└── pesquisa/                evidências com pessoas reais (anonimizadas)
    ├── entrevistas/         fichas participante-NN.md (E2)
    │   └── kit/             roteiro, folha de entrevista, formulário de recrutamento, modelo da ficha
    ├── testes-mvp/          testes do MVP com usuários (E4)
    └── prototipo/           wireframes (E3)
docs/                        o software: requisitos, arquitetura, ADRs e marca
rotas-api/                   as rotas da API por assunto, com as coleções do Insomnia/Postman
backend/ · frontend/         o código (o "src/" do enunciado)
```

**Cada entrega tem duas pastas:** `entregas/entrega-NN/` guarda **só o PDF** exatamente como foi enviado, e `documentos/entrega-NN/` guarda o que gera esse PDF (markdown, análises, gráficos). Os checklists do enunciado estão nas seções 25 (E1), 26 (E2), 27 (E3) e 28 (E4); o pitch segue o Anexo D.

O enunciado pede `src/` na raiz "ou similar": aqui o código fica em `backend/` e `frontend/`, como explicado no [README](../README.md).

[board]: https://github.com/users/mateus-vitor-ferreira-dev/projects/6
[e1]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/milestone/2
[e2]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/milestone/3
[e3]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/milestone/4
[e4]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/milestone/5
[e5]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/milestone/6
