---
projeto: De volta à minha terra
tipo: entrega 5 — análise de viabilidade (mercadológica, técnica, operacional e financeira)
data: 26/11/2026
autor: Gabriel Luis Moreira Cantanhede (@gabrlcant)
tarefa: "#46"
---

# Análise de Viabilidade: Mercadológica, Técnica, Operacional e Financeira

> **Artefato oficial da Entrega 5 (item 11 do pacote final obrigatório)**, correspondendo às **seções 21, 22, 23 e 24 do relatório final**, conforme as diretrizes do enunciado da disciplina (Empreendedorismo em Sistemas de Informação — UFLA, 2026/2, seções 18.2 e 19).
>
> Este documento consolida as evidências empíricas da validação do problema ([Entrega 2](../entrega-02/entrega-02.md)), o modelo de negócios ([Entrega 3](../entrega-03/entrega-03.md)), os resultados dos testes com usuários do MVP ([Entrega 4](../entrega-04/entrega_04_mvp_funcional_e_validacao.md)), a arquitetura em produção ([`docs/arquitetura.md`](../../docs/arquitetura.md)) e a modelagem econômico-financeira ([`simulacao-financeira.md`](simulacao-financeira.md) e [`simulacao-financeira.xlsx`](simulacao-financeira.xlsx)).

---

## 1. Viabilidade Mercadológica (Seção 21 do Relatório)

A viabilidade mercadológica avalia a existência de demanda real, a dimensão do público-alvo acessível, o posicionamento frente às alternativas existentes e a propensão de adoção e pagamento pelos usuários.

### 1.1. Tamanho do Público e Dimensionamento de Mercado (TAM, SAM, SOM)

O mercado de deslocamento estudantil intermunicipal possui escala nacional, mas o empreendimento adota uma estratégia de entrada hiperlocal focada na **Universidade Federal de Lavras (UFLA)**:

| Nível | Escopo | Dimensionamento Estimado | Base e Fonte |
|---|---|---|---|
| **TAM** *(Total Addressable Market)* | Universitários no Brasil que estudam fora do município de origem | **~1,5 milhão** de estudantes (entre 3,8 milhões de brasileiros que estudam fora do município de residência) | IBGE (Censo 2022) e levantamento Brain Inteligência Estratégica (2026), detalhados na [Entrega 1, seção 5.1](../entrega-01/entrega-01.md) |
| **SAM** *(Serviceable Available Market)* | Estudantes de graduação da UFLA oriundos de outras cidades em raio de até **300 km** de Lavras, com retorno frequente | **~4.000 estudantes** (~7.700 alunos de fora de Lavras, dos quais 77% residem em raio $\le 300\text{ km}$ e 54% viajam ao menos 2x/mês) | UFLA (10.430 alunos na graduação em 2026/1; ~74% de fora de Lavras) cruzado com a pesquisa da [Entrega 2, seção 4.2](../entrega-02/entrega-02.md) |
| **SOM** *(Serviceable Obtainable Market — Ano 1)* | Parcela do público da UFLA capturada nos primeiros 12 meses de operação comercial nas rotas do Sul e Centro-Oeste de Minas | **186 passageiros ativos/mês** no Cenário Base (4,7% do SAM), podendo atingir **931 passageiros ativos/mês** no Cenário Otimista (23,3% do SAM) | Projeção de crescimento mensal da [`simulacao-financeira.md`](simulacao-financeira.md) (40 passageiros no Mês 1 com crescimento de 15% a.m.) |

* **Potencial de Expansão Regional:** O modelo validado na UFLA é replicável campus a campus em universidades federais e estaduais do interior de Minas Gerais com o mesmo perfil pendular (UNIFAL em Alfenas, UFSJ em São João del-Rei, UNIFEI em Itajubá e UFV em Viçosa), multiplicando o mercado endereçável sem necessidade de refazer o software.

### 1.2. Validação da Demanda e Posicionamento Competitivo

A pesquisa de campo da Entrega 2 (32 interações reais: 6 entrevistas semiestruturadas e 26 respostas válidas do público-alvo) comprovou que **81% dos estudantes enfrentaram dificuldades na última viagem para casa** e que **69% viajaram de carona**.

A análise competitiva ([Entrega 2, seção 17](../entrega-02/entrega-02.md)) evidencia uma lacuna clara que nenhuma alternativa atual atende simultaneamente:

| Alternativa / Concorrente | Participação na Pesquisa (E2) | Principal Limitação para o Público UFLA | Como o *De volta à minha terra* Supera |
|---|:---:|---|---|
| **Grupos de WhatsApp e Facebook** | **35%** | Mensagens se perdem no fluxo; sem filtro por rota ou data; sem controle de vagas em tempo real; exige chamar motoristas um a um | Busca estruturada por rota e data (com datas próximas $\pm 2\text{ dias}$), reserva imediata com trava de vaga e link compartilhável no próprio grupo |
| **BlaBlaCar** | **27%** | Rede genérica com baixa densidade de horários em rotas pequenas (6 de 7 usuários reclamaram de horário; P03 não acha carona para Cambuquira); taxas de 15% a 20% | Concentração de demanda nas rotas da UFLA; taxa reduzida de **10% (mínimo R$ 2,00)**; filtro "Só da minha faculdade" e exibição de curso/cidade natal |
| **Ônibus Regular** *(Saritur, Gardenia, etc.)* | **19%** | Preço elevado (R$ 55 a R$ 158) e ausência de linha direta para cidades pequenas (ex.: Guapé exige baldeação e 4h25 de viagem) | Gasto médio de divisão de custos entre R$ 25 e R$ 50 por trecho, viagem direta e ponto de encontro combinado |
| **Buser** | *Incluso em apps* | Atende apenas grandes eixos (BH, Varginha, SP) com poucos horários e embarque distante (Posto Trevão); não atende cidades menores | Capilaridade total nos 5.570 municípios do IBGE, incluindo rotas curtas e cidades pequenas do Sul de Minas |
| **Apps Universitários** *(Caronaê, WePool)* | **0%** *(inativos)* | Focados em carona urbana diária até o campus e descontinuados por falta de modelo de receita sustentável | Foco em viagens intermunicipais de fim de semana/quinzenais e sustentabilidade financeira desde a concepção ([ADR 0007](../../docs/adr/0007-taxa-de-reserva-de-10-por-cento.md)) |

### 1.3. Evidências de Adoção e Disposição a Pagar

A viabilidade de adoção foi comprovada nos testes presenciais de usabilidade do MVP ([Entrega 4, seções 6 a 8](../entrega-04/entrega_04_mvp_funcional_e_validacao.md)) com 5 representantes reais do público-alvo (3 passageiros e 2 motoristas):

1. **Conclusão Autônoma:** **5 de 5 participantes** concluíram a tarefa principal sem auxílio do facilitador. Quatro terminaram em menos de 2 minutos (1m15, 1m40, 1m02 e 0m50); a primeira passageira levou **8m02**, por uma dúvida de interpretação entre a cidade dela e Guapé. O tempo não é, portanto, uniformemente abaixo da meta: a clareza da busca é o próximo ajuste.
2. **Aceitação da Taxa de Reserva (2 de 3 passageiros):** Dois dos três passageiros testados prosseguiram e confirmaram a reserva ao visualizar a taxa de **10% (R$ 2,50 a R$ 3,50)**. O terceiro disse que voltaria ao grupo porque prefere não gastar. Os relatos de quem aceitou destacaram a garantia da vaga e a familiaridade com taxas de conveniência de R$ 4,00 a R$ 6,00.
3. **Alinhamento com o Canal Atual:** Em vez de exigir que o estudante abandone os grupos de WhatsApp, o botão **"Compartilhar no WhatsApp"** (RF18) transforma cada anúncio em um cartão com link direto para a reserva, utilizando os grupos existentes como motor de aquisição viral com Custo de Aquisição de Clientes (**CAC**) próximo de zero.

---

## 2. Viabilidade Técnica (Seção 22 do Relatório)

A viabilidade técnica encontra-se integralmente demonstrada na prática: o software não é apenas um protótipo conceitual, mas uma aplicação funcional em produção, lançada na versão estável **`v1.0.0`** ([`CHANGELOG.md`](../../CHANGELOG.md)), com todas as funcionalidades do fluxo principal e complementares implementadas, testadas e implantadas.

### 2.1. Arquitetura e Stack Tecnológica Consolidada

Conforme documentado em [`docs/arquitetura.md`](../../docs/arquitetura.md) e nas ADRs 0001 a 0007, a arquitetura foi projetada como um **monólito modular enxuto em imagem Docker única**, evitando complexidades desnecessárias (como microsserviços ou filas externas) e garantindo alta manutenibilidade:

* **Frontend (SPA Mobile-First):** Desenvolvido em **Vue 3.5 + Vite 8 + TypeScript 6 + Pinia 4 + Tailwind CSS 4**. A interface foi construída e validada para telas a partir de **320px de largura**, com suporte a tema claro e escuro, alvos de toque mínimos de 44px e pontuação de acessibilidade/performance no Lighthouse Mobile $\ge 80$ (RNF03).
* **Backend (API RESTful):** Desenvolvido em **Kotlin 2.3 + Spring Boot 4.1 (Java 21)** com Spring Data JPA (Hibernate) e validações Bean Validation. Todo cálculo monetário utiliza inteiros em centavos (`Int` / `number`), eliminando erros de ponto flutuante.
* **Banco de Dados e Migrações:** **PostgreSQL 17** gerenciado por **20 migrations versionadas do Flyway** (`V001` a `V020`), incluindo base oficial dos 5.570 municípios do IBGE com busca textual por trigramas (`pg_trgm`) e base de instituições de ensino superior do e-MEC.
* **Autenticação e Segurança:** **Spring Security + Spring Session JDBC** com cookies `HttpOnly; Secure; SameSite=Lax`, proteção CSRF (`X-XSRF-TOKEN`), hash de senhas com **BCrypt (custo 12)**, bloqueio automático de conta por 15 minutos após 5 tentativas falhas (RNF02) e limitação de taxa (*rate limiting*) por IP com **Bucket4j**.

### 2.2. Soluções Técnicas para Regras Críticas do Negócio

O MVP resolveu os principais desafios técnicos identificados no planejamento:

1. **Prevenção de Overbooking em Concorrência (RF07 / RN05):** A disputa simultânea pela última vaga de uma viagem é protegida por bloqueio pessimista no banco de dados (`SELECT ... FOR UPDATE` na linha da viagem dentro da transação), validada por teste automatizado de concorrência com múltiplas threads contra PostgreSQL real via Testcontainers.
2. **Viagens Recorrentes e Vaga Cativa (RF04 / RF14):** Regras de recorrência semanal ou quinzenal geram ocorrências comuns na tabela `viagens` para as próximas 4 semanas, mantendo a busca e a reserva uniformes. Um agendador diário (`@Scheduled` no fuso `America/Sao_Paulo` com trava distribuída via **ShedLock**) mantém a janela de 4 semanas sem duplicatas graças à restrição única `(viagem_recorrente_id, partida_em)` e aloca automaticamente as reservas de passageiros com vaga cativa.
3. **Fila Assíncrona de E-mails e Verificação Universitária (RF09 / RF13):** Os avisos de reserva, cancelamento e confirmação de e-mail institucional são gravados na tabela `emails_pendentes` dentro da transação e despachados em background via SMTP da **Resend** (com domínio verificado por SPF/DKIM), desacoplando a latência de rede da resposta ao usuário e apagando dados sensíveis após o envio.
4. **Calculadora de Divisão de Custos (RF11 / RN02):** Calcula distância estimada entre municípios, consumo de combustível e pedágios, sugerindo o teto por passageiro para preservar o caráter de rateio de custos sem fins lucrativos para o motorista.

### 2.3. Qualidade, CI/CD e Infraestrutura em Produção

* **Pipeline de CI/CD Automatizado:** O GitHub Actions ([`.github/workflows/ci.yml`](../../.github/workflows/ci.yml)) executa a cada Pull Request a formatação e lint (`ktlint`, `ESLint`, `Oxlint`, `Prettier`), checagem de tipos (`vue-tsc`), testes unitários e de acessibilidade no frontend (`Vitest` + `axe-core`) e testes de integração no backend (`JUnit 5` + `MockMvc` + `Testcontainers`).
* **Hospedagem e Deploy Contínuo:** A aplicação roda em produção no **Coolify em VPS da Hetzner** ([ADR 0006](../../docs/adr/0006-producao-no-coolify-da-hetzner.md)), acessível tanto pelo domínio `https://devolta.digitalcodexa.com` quanto por `https://elgditmwh6ckrzqhgxqu5xne.49.12.249.23.sslip.io` (compatível com o firewall da rede Wi-Fi da UFLA), com HTTPS automático via Traefik/Let's Encrypt, healthcheck em `/actuator/health`, verificação automática do commit implantado (`/actuator/info`) e backup diário automatizado do banco PostgreSQL.

---

## 3. Viabilidade Operacional (Seção 23 do Relatório)

A viabilidade operacional demonstra como o empreendimento funciona no dia a dia com uma equipe enxuta de 5 fundadores-estudantes, mantendo baixa carga manual, conformidade legal e escalabilidade nos processos de suporte, moderação e ativação de rotas.

### 3.1. Modelo de Operação Enxuta e Autoatendimento

O sistema foi desenhado para operar em regime de **autoatendimento (*self-service*) ponta a ponta**:

* **Fluxo Automatizado:** Cadastro, verificação de vínculo universitário por token de e-mail institucional, publicação de viagens únicas ou recorrentes, reserva imediata com trava de vagas, cancelamentos e notificações por e-mail ocorrem sem intervenção humana da equipe.
* **Desacoplamento Financeiro da Carona (RN01):** O valor do rateio da viagem é transferido **100% diretamente do passageiro para o motorista** via chave Pix exibida após a reserva confirmada. A plataforma **não custodia nem repassa** valores de motoristas, eliminando conciliação bancária de repasses, retenção de fundos (*split* complexo) e risco regulatório de caracterização como empresa de transporte.
* **Disponibilidade da Equipe:** Conforme levantado no *Personal Business Model Canvas* ([Entrega 3, seção 4](../entrega-03/entrega-03.md)), os 5 integrantes dispõem conjuntamente de **34 a 42 horas semanais**, capacidade amplamente superior à necessária para operar e evoluir a plataforma no campus da UFLA.

### 3.2. Divisão de Papéis Operacionais entre os Fundadores

| Frente Operacional | Responsáveis Principais | Atividades de Rotina | Esforço Estimado |
|---|---|---|:---:|
| **Ativação de Rotas e Aquisição Comunitária** | Gabriel, Carlos e Thales | Abordagem direta de motoristas nos grupos de WhatsApp das rotas do Sul de Minas (iniciando por Lavras ⇄ Guapé e Lavras ⇄ Campo Belo), divulgação em repúblicas, CAs e DCE | 4 a 6 h/semana |
| **Infraestrutura, Deploy e Monitoramento** | Mateus e Maike | Acompanhamento de saúde do servidor no Coolify (`/actuator/health`), logs de erro no Sentry, verificação dos backups diários do PostgreSQL e entregas do SMTP (Resend) | 2 a 3 h/semana |
| **Suporte ao Usuário, Moderação e LGPD** | Todos (escala rotativa) | Atendimento de dúvidas pelo canal de suporte, análise de relatos de conduta/cancelamentos abusivos e atendimento a requisições de titulares de dados (LGPD) | 2 a 3 h/semana |

### 3.3. Processos de Suporte, Moderação e Conformidade

1. **Moderação e Prevenção de Abusos:**
   * **Exibição Restrita de Contatos (RN07):** O WhatsApp e a chave Pix do motorista só são revelados ao passageiro que possui reserva ativa confirmada (e vice-versa), prevenindo coleta indevida de dados em páginas públicas.
   * **Gestão de Passageiros pelo Motorista (RF12 / RN06):** Caso um passageiro apresente comportamento inadequado ou não confirme o combinado, o motorista pode removê-lo da viagem com um toque; o sistema bloqueia nova reserva daquele usuário na mesma viagem e notifica as partes.
   * **Rastreabilidade de Cancelamentos:** Todos os cancelamentos de viagens e reservas ficam registrados no banco com status e data/hora (`atualizado_em`), permitindo identificar padrões de abuso (ex.: reservas falsas repetidas para colher contatos) e suspender contas infratoras.
   * **Reembolso Transparente:** Na operação comercial com cobrança da taxa de reserva ([ADR 0007](../../docs/adr/0007-taxa-de-reserva-de-10-por-cento.md)), se o motorista cancelar a viagem ou remover o passageiro, a taxa da plataforma é integralmente devolvida de forma automática via API Pix.
2. **Operação de Privacidade e LGPD:**
   * O titular exerce seus direitos de visualização, correção de perfil e **exclusão de conta** (`DELETE /api/usuarios/eu`) diretamente na interface do aplicativo. A exclusão cancela viagens/reservas futuras, encerra todas as sessões ativas e anonimiza imediatamente nome, e-mail, WhatsApp e chave Pix ([`analise-lgpd.md`](analise-lgpd.md)).

### 3.4. Gargalos Operacionais e Planos de Contingência

* **Limite de Envio de E-mails:** O plano gratuito da Resend suporta 100 e-mails/dia (3.000/mês). Como cada reserva gera até 2 e-mails, a operação gratuita suporta cerca de **40 a 45 reservas/dia** (~1.200 reservas/mês, volume superior ao Mês 12 do Cenário Base). Ao atingir esse patamar, a receita operacional já cobre com folga a migração para o plano pago da Resend.
* **Massa Crítica de Motoristas por Rota:** Para evitar que passageiros busquem rotas vazias, a operação não abre divulgação pulverizada: a entrada ocorre **rota por rota** (começando pela rota piloto Lavras ⇄ Guapé), garantindo pelo menos 2 a 3 motoristas recorrentes cadastrados antes de divulgar a rota aos passageiros.

---

## 4. Viabilidade Financeira Inicial (Seção 24 do Relatório)

A viabilidade financeira inicial sintetiza a sustentabilidade econômica do negócio, detalhada integralmente no documento [`simulacao-financeira.md`](simulacao-financeira.md) e na planilha dinâmica [`simulacao-financeira.xlsx`](simulacao-financeira.xlsx) (Issue #50).

### 4.1. Estrutura de Custos, Investimento Inicial e Precificação

O empreendimento combina **baixo investimento inicial**, **custos fixos enxutos** e **margem de contribuição positiva desde a primeira reserva**:

| Componente Financeiro | Valor | Detalhamento e Fundamentação |
|---|---:|---|
| **Investimento Inicial (Mês 0)** | **R$ 1.794,00** | Taxa de abertura JUCEMG digital (R$ 414,00) + Certificado digital e-CNPJ A1 anual (R$ 180,00) + Consulta jurídica preliminar sobre carona solidária e termos (R$ 1.200,00). |
| **Custos Fixos Mensais** | **R$ 327,53 / mês** | Servidor Cloud VPS dedicato na operação comercial (US$ 26/mês a R$ 5,20 = R$ 135,20) + Domínio `.com.br` Registro.br (R$ 40/ano = R$ 3,33/mês) + Contabilidade digital para Simples Nacional sem funcionários (R$ 189,00/mês). *(Nota: durante a fase acadêmica, o custo de servidor no Coolify compartilhado é R$ 0,00).* |
| **Regime Tributário Simulado** | **6,00% (Simples Nacional)** | CNAE **6319-4/00** (Portais, provedores de conteúdo e outros serviços de informação na internet — vedado ao MEI), enquadrado no **Anexo III do Simples Nacional** (LC 123/2006) para receita bruta até R$ 180 mil/ano. |
| **Modelo de Precificação (ADR 0007)** | **10% da vaga (mín. R$ 2,00)** | $\text{Taxa} = \max(\text{R\$ } 2{,}00;\; 10\% \times \text{Valor da Vaga})$. Para o ticket médio de carona de **R$ 35,00** no Sul de Minas, a receita bruta por reserva é de **R$ 3,50**. |
| **Deduções e Custos Variáveis** | **11,69% da Receita Bruta** | Provisão de devoluções por cancelamento do motorista (5,00% = R$ 0,18) + Tarifa de gateway Pix PJ sobre a receita efetiva (0,99% = R$ 0,03) + Imposto Simples Nacional sobre a receita efetiva (6,00% = R$ 0,20). |
| **Margem Líquida Unitária** | **R$ 3,09 / reserva** | Equivalente a **88,3% de margem de contribuição**, gerando **R$ 12,37 líquidos por passageiro ativo/mês** (considerando 4 reservas mensais em rotina quinzenal de ida e volta). |

### 4.2. Ponto de Equilíbrio (Break-even) e Indicadores de Eficiência

* **Ponto de Equilíbrio Operacional:**
  $$\text{Break-even} = \left\lceil \frac{\text{Custos Fixos Mensais}}{\text{Receita Líquida por Passageiro/Mês}} \right\rceil = \left\lceil \frac{\text{R\$ } 327{,}53}{\text{R\$ } 12{,}37} \right\rceil = \mathbf{27\text{ passageiros ativos/mês}}$$
  Apenas **27 passageiros ativos** (ou **106 reservas confirmadas no mês**, o que representa menos de **0,7% do público-alvo da UFLA**) são suficientes para pagar 100% dos custos fixos mensais de servidor, domínio e contabilidade.
* **Eficiência de Unit Economics (LTV / CAC):** Com aquisição orgânica via links compartilhados nos grupos de WhatsApp ($\text{CAC} < \text{R\$ } 2{,}00$) e *Lifetime Value* estimado em **R$ 148,44** por estudante ao longo de 12 meses ($\text{R\$ } 12{,}37 \times 12$), a relação **LTV/CAC supera 50:1**.

### 4.3. Resumo dos Cenários no Ano 1 (12 Meses)

| Indicador (Ano 1) | Cenário Pessimista (5% a.m.) | Cenário Base (15% a.m.) | Cenário Otimista (25% a.m.) |
|---|:---:|:---:|:---:|
| **Passageiros Ativos (Mês 1 $\rightarrow$ Mês 12)** | $20 \rightarrow 34$ | **$40 \rightarrow 186$** | $80 \rightarrow 931$ |
| **Penetração no Público UFLA no Mês 12** | 0,9% | **4,7%** | 23,3% |
| **Receita Bruta Acumulada (12 Meses)** | R$ 4.751,14 | **R$ 16.286,00** | R$ 57.545,86 |
| **Resultado Operacional no Mês 12** | +R$ 93,65 | **+R$ 1.973,36** | +R$ 11.176,55 |
| **Saldo Acumulado em Caixa (após Capex)** | -R$ 1.055,75 | **+R$ 8.662,38** | +R$ 39.083,72 |
| **Mês de Empate Operacional (Custos Fixos)** | Mês 7 | **Mês 1** | **Mês 1** |
| **Payback do Investimento Inicial (R$ 1.794)** | Após Ano 1 | **Mês 6** | **Mês 2** |

*(Observação: No Cenário Base detalhado na Seção 4 de [`simulacao-financeira.md`](simulacao-financeira.md), com arredondamento inteiro de passageiros mês a mês, a receita bruta totaliza R$ 16.286,00 e o saldo líquido acumulado em caixa após amortizar o investimento inicial de R$ 1.794,00 atinge **+R$ 8.662,38** ao final do 12º mês, com payback completo no **Mês 6**).*

---

## 5. Síntese Geral da Viabilidade

| Dimensão | Parecer | Principais Evidências que Sustentam o Parecer |
|---|:---:|---|
| **Mercadológica** | **Viável** | Dor validada com 81% do público (horário e data); mercado local de ~4.000 estudantes na UFLA; 2 de 3 passageiros aceitaram a taxa de 10% nos testes do MVP; aquisição orgânica integrada aos grupos de WhatsApp. |
| **Técnica** | **Viável** | Release `v1.0.0` em produção com HTTPS, CI/CD automatizado, trava transacional contra overbooking, agendador de recorrência e vagas cativas, fila de e-mails e conformidade com LGPD. |
| **Operacional** | **Viável** | Plataforma 100% self-service; Pix da carona direto ao motorista sem custódia de valores pela empresa; operação e suporte absorvíveis em menos de 10 h/semana pela equipe fundadora. |
| **Financeira** | **Viável** | Custo fixo enxuto (R$ 327,53/mês), margem líquida de R$ 3,09 por reserva (88,3%), ponto de equilíbrio com apenas 27 passageiros ativos/mês, operação superavitária desde o Mês 1 e payback no Mês 6 no Cenário Base. |
