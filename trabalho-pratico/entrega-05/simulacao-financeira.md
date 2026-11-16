---
projeto: De volta à minha terra
tipo: entrega 5 — simulação financeira e comercial
data: 08/11/2026
autor: Gabriel Luis Moreira Cantanhede (@gabrlcant)
tarefa: "#50"
---

# Simulação Financeira e Comercial

> **Artefato oficial da Entrega 5 (item 18 do pacote final)**, correspondendo às **seções 24 e 34 a 38 do relatório final**, conforme as diretrizes do enunciado da disciplina (Empreendedorismo em Sistemas de Informação — UFLA, 2026).
>
> A planilha completa com fórmulas dinâmicas, premissas editáveis e comparativo de cenários encontra-se em [`simulacao-financeira.xlsx`](simulacao-financeira.xlsx) (gerada pelo script [`fontes/montar-simulacao.py`](fontes/montar-simulacao.py)).

---

## 1. Viabilidade Financeira Inicial (Seção 24 do Relatório)

A proposta de sustentabilidade econômica do projeto **De volta à minha terra** baseia-se em uma estrutura de custos operacionais extremamente enxuta (*bootstrap* acadêmico/tecnológico) combinada a um modelo de receita unitária transparente e não abusivo.

### Síntese da Viabilidade
1. **Estrutura de Custos Fixos Leve:** O custo fixo mensal da operação situa-se em torno de **R$ 327,53 por mês**, composto por servidor em nuvem (Hetzner Cloud VPS / AWS EC2 t4g.small a US$ 26/mês, cotado a R$ 5,20), anuidade de domínio próprio Registro.br (R$ 40/ano ou R$ 3,33/mês) e serviços de contabilidade digital especializada (R$ 189,00/mês para empresa de serviços no Simples Nacional sem funcionários).
2. **Modelo de Receita Baseado em Valor Efetivo:** Adotou-se a decisão formal da [**ADR 0007**](../../docs/adr/0007-taxa-de-reserva-de-10-por-cento.md), que estabelece a cobrança de **10% do valor da vaga reservada, com piso mínimo de R$ 2,00 por vaga**. Com um valor médio de vaga de R$ 35,00 apurado nas pesquisas no Sul de Minas, a receita bruta média por reserva é de **R$ 3,50**.
3. **Ponto de Equilíbrio (Break-even Point) Acelerado:** Após deduzir a taxa de devoluções por cancelamento (5%), tarifa de intermediação Pix (0,99%) e imposto do Simples Nacional (6,00%), a receita líquida média por reserva é de **R$ 3,09** (ou **R$ 12,37 por passageiro ativo ao mês**, considerando 4 reservas/mês em frequência quinzenal de ida e volta). Com isso, são necessários apenas **27 passageiros ativos por mês** para cobrir integralmente todos os custos fixos mensais da empresa.
4. **Baixa Necessidade de Capital Inicial:** O investimento inicial para abertura jurídica, certificado digital e assessoria preliminar totaliza **R$ 1.794,00**, viabilizando o projeto sem dependência de aportes externos ou endividamento.

---

## 2. Pesquisa Tributária e Cenários Financeiros (Seção 34 do Relatório)

### 2.1. Enquadramento Jurídico e Tributário

Para a formalização simulada do empreendimento, pesquisou-se o enquadramento fiscal adequado junto à legislação federal e resoluções do Comitê Gestor do Simples Nacional (CGSN):

| Critério | Definição / Enquadramento | Fundamentação Legal |
|---|---|---|
| **CNAE Principal** | **6319-4/00** — Portais, provedores de conteúdo e outros serviços de informação na internet | Intermediação de serviços e exibição de informações em plataforma web. |
| **Microempreendedor Individual (MEI)** | **Inaplicável (Vedado)** | O CNAE 6319-4/00 não consta na lista de ocupações permitidas ao MEI (Resolução CGSN nº 140/2018). |
| **Regime Tributário Recomendado** | **Simples Nacional — Anexo III (6,00%)** | Lei Complementar nº 123/2006. Alíquota inicial de 6% sobre a receita bruta até R$ 180.000,00/ano, aplicável mediante Fator R (folha de salários/pró-labore $\ge 28\%$) ou enquadramento de serviços de tecnologia não privativos. |
| **Regime Tributário Alternativo** | **Simples Nacional — Anexo V (15,50%)** | Aplicável caso a atividade seja submetida ao Fator R e a empresa não registre folha de pagamento/pró-labore suficiente no período. |

### 2.2. Comparativo dos Três Cenários Financeiros (Ano 1)

Projetou-se o comportamento financeiro para 12 meses na comunidade universitária da UFLA, considerando uma base potencial estimada de **4.000 estudantes** que residem fora de Lavras (em raio de até 300 km) e retornam para casa nos fins de semana:

| Métrica | Cenário Pessimista | Cenário Base | Cenário Otimista |
|---|:---:|:---:|:---:|
| **Passageiros Ativos no Mês 1** | 20 | 40 | 80 |
| **Taxa de Crescimento Mensal** | 5,0% | 15,0% | 25,0% |
| **Passageiros Ativos no Mês 12** | 34 | 186 | 931 |
| **Fatia do Público UFLA no Mês 12** | 0,9% | 4,7% | 23,3% |
| **Reservas Totais no Mês 12** | 136 | 744 | 3.724 |
| **Receita Bruta no Mês 12** | R$ 476,00 | R$ 2.604,00 | R$ 13.034,00 |
| **Custos Fixos Mensais** | -R$ 327,53 | -R$ 327,53 | -R$ 327,53 |
| **Resultado Líquido no Mês 12** | **+R$ 93,65** | **+R$ 1.970,91** | **+R$ 11.176,55** |
| **Receita Bruta Total em 12 Meses** | R$ 4.751,14 | R$ 14.869,63 | R$ 57.545,86 |
| **Resultado Acumulado (12 Meses)** | -R$ 1.055,75 | **+R$ 4.757,09** | **+R$ 39.083,72** |
| **Primeiro Mês de Empate Operacional** | Mês 7 | **Mês 1** | **Mês 1** |
| **Amortização do Investimento Inicial** | Não amortiza no Ano 1 | **Mês 5** | **Mês 2** |

---

## 3. Precificação e Modelo de Cobrança (Seção 35 do Relatório)

### 3.1. A Decisão da ADR 0007
A definição do preço da plataforma evoluiu da taxa fixa de R$ 2,00 (proposta na E3) para o modelo percentual com piso aprovado na [**ADR 0007**](../../docs/adr/0007-taxa-de-reserva-de-10-por-cento.md):
* **Fórmula:** $\text{Taxa} = \max(\text{R\$ } 2{,}00;\; 10\% \times \text{Valor da Vaga})$
* **Justificativa econômica:** Viagens de estudantes no Sul de Minas variam entre R$ 20,00 e R$ 60,00. Uma taxa fixa de R$ 2,00 sub-remunerava trechos mais longos e não cobria variações de custos de gateway. Com 10%, viagens de R$ 35,00 geram R$ 3,50, e viagens de R$ 50,00 geram R$ 5,00. Ao mesmo tempo, o piso de R$ 2,00 assegura rentabilidade mínima em caronas de baixo custo ou sem rateio de combustível.
* **Competitividade:** A taxa de 10% permanece muito atrativa quando comparada às grandes plataformas de carona rodoviária (como BlaBlaCar, cujas taxas cobradas de passageiros variam entre 15% e 20%).

### 3.2. Fluxo e Proteção Regulatória (RN01)
* **Sem Intermediação da Viagem:** O valor combinado da carona vai **100% direto do passageiro para o motorista** via chave Pix informada na reserva. A plataforma **não retém** e **não intermedia** o dinheiro da viagem, preservando a natureza de carona solidária e rateio de custos entre estudantes (sem configurar transporte remunerado de passageiros).
* **Taxa de Intermediação Separada:** A taxa da plataforma é liquidada em cobrança apartada no momento da confirmação da vaga, via intermediador financeiro homologado (taxa de 0,99% no Pix PJ).
* **Política de Reembolso Automático:** Se o motorista cancelar a viagem ou excluir o passageiro, a taxa é integralmente devolvida ao passageiro, minimizando atritos e garantindo confiança na plataforma.
* **Gratuidades Mantidas:** Cadastro, busca de caronas, visualização de rotas/perfis e publicação de viagens são totalmente gratuitos.

---

## 4. Simulação da Primeira Operação Comercial (Seção 36 do Relatório)

A tabela a seguir reflete a projeção mensal detalhada do **Cenário Base** ao longo dos 12 meses da primeira operação no campus da UFLA em Lavras:

| Mês | Passageiros Ativos | Reservas (4x/mês) | Receita Bruta (R$) | Devoluções & Pix (R$) | Impostos Simples (6%) | Custos Fixos (R$) | Resultado Líquido do Mês (R$) | Saldo Acumulado (R$) | Empatou os Custos Fixos? |
|:---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| **0** | — | — | — | — | — | — | — | **-R$ 1.794,00** | *(Abertura + Jurídico)* |
| **1** | 40 | 160 | R$ 560,00 | -R$ 33,26 | -R$ 31,92 | -R$ 327,53 | **+R$ 167,28** | -R$ 1.626,72 | **Sim** |
| **2** | 46 | 184 | R$ 644,00 | -R$ 38,25 | -R$ 36,71 | -R$ 327,53 | **+R$ 241,51** | -R$ 1.385,21 | **Sim** |
| **3** | 53 | 212 | R$ 742,00 | -R$ 44,07 | -R$ 42,29 | -R$ 327,53 | **+R$ 328,10** | -R$ 1.057,11 | **Sim** |
| **4** | 61 | 244 | R$ 854,00 | -R$ 50,73 | -R$ 48,68 | -R$ 327,53 | **+R$ 427,06** | -R$ 630,05 | **Sim** |
| **5** | 70 | 280 | R$ 980,00 | -R$ 58,21 | -R$ 55,86 | -R$ 327,53 | **+R$ 538,40** | **-R$ 91,65** | **Sim** |
| **6** | 81 | 324 | R$ 1.134,00 | -R$ 67,36 | -R$ 64,64 | -R$ 327,53 | **+R$ 674,47** | **+R$ 582,82** | **Sim (Payback)** |
| **7** | 93 | 372 | R$ 1.302,00 | -R$ 77,34 | -R$ 74,21 | -R$ 327,53 | **+R$ 822,91** | +R$ 1.405,73 | **Sim** |
| **8** | 107 | 428 | R$ 1.498,00 | -R$ 88,98 | -R$ 85,39 | -R$ 327,53 | **+R$ 996,10** | +R$ 2.401,83 | **Sim** |
| **9** | 123 | 492 | R$ 1.722,00 | -R$ 102,29 | -R$ 98,15 | -R$ 327,53 | **+R$ 1.194,02** | +R$ 3.595,85 | **Sim** |
| **10** | 141 | 564 | R$ 1.974,00 | -R$ 117,26 | -R$ 112,52 | -R$ 327,53 | **+R$ 1.416,69** | +R$ 5.012,54 | **Sim** |
| **11** | 162 | 648 | R$ 2.268,00 | -R$ 134,72 | -R$ 129,28 | -R$ 327,53 | **+R$ 1.676,48** | +R$ 6.689,02 | **Sim** |
| **12** | 186 | 744 | R$ 2.604,00 | -R$ 154,68 | -R$ 148,43 | -R$ 327,53 | **+R$ 1.973,36** | **+R$ 8.662,38** | **Sim** |
| **Total** | — | **4.652** | **R$ 16.286,00** | **-R$ 967,39** | **-R$ 928,30** | **-R$ 3.930,36** | **+R$ 10.459,95** | **+R$ 8.662,38** | — |

*Nota: O investimento inicial de R$ 1.794,00 é completamente amortizado no **mês 6**, e a empresa encerra o primeiro ano com **R$ 8.662,38** de fluxo acumulado positivo em caixa.*

---

## 5. Estratégia Inicial de Entrada no Mercado (Seção 37 do Relatório)

A estratégia de go-to-market adota o princípio de **densidade geográfica em redes bilaterais**:

1. **Rota Piloto (Lavras ⇄ Guapé):** Concentração de esforços nas primeiras 4 semanas na rota em que a equipe possui motoristas e passageiros regulares. O objetivo é demonstrar tração, confiabilidade e pontualidade antes de abrir novas rotas.
2. **Ativação dos Motoristas (Lado Crítico):** O maior gargalo apurado na pesquisa da E2 é a escassez de motoristas. A estratégia prevê abordagem direta com universitários que já oferecem caronas em grupos de WhatsApp, oferecendo a facilidade de organizar reservas sem mensagens repetitivas e com link compartilhável gerado na própria plataforma.
3. **Canais Estudantis e Parcerias Orgânicas:**
   * Divulgação em grupos de calouros e veteranos por cidades de origem;
   * Parcerias institucionais com Diretório Central dos Estudantes (DCE), Centros Acadêmicos (CAs) e Repúblicas universitárias;
   * Murais nos centros de convivência e departamentos acadêmicos com QR Code direto para o aplicativo.
4. **Expansão em Espiral no Sul e Centro-Oeste Mineiro:** Após a rota piloto, expansão para cidades polos vizinhas (Varginha, Três Pontas, Campo Belo, Alfenas, Pouso Alegre, Perdões e Belo Horizonte).

---

## 6. Métricas e Indicadores de Tração (Seção 38 do Relatório)

| Métrica | Meta / Indicador | Observação / Como é medido |
|---|:---:|---|
| **Custo de Aquisição de Clientes (CAC)** | **< R$ 2,00** | Inicialmente zero (boca a boca orgânico em repúblicas e grupos de WhatsApp). |
| **Lifetime Value (LTV)** | **~R$ 148,00** | Baseado em permanência média de 12 meses do aluno com 4 viagens/mês líquidas ($\text{R\$ } 12{,}37 \times 12$). |
| **Razão LTV / CAC** | **> 50 : 1** | Altamente eficiente decorrente da aquisição comunitária orgânica. |
| **Taxa de Cancelamento (Churn de Reserva)** | **$\le 5{,}0\%$** | Monitoramento de desistências de motoristas e passageiros no sistema. |
| **Frequência Média de Viagem** | **4 trechos/mês** | Ida e volta quinzenal confirmada por 38% dos participantes da pesquisa da E2. |
| **Net Promoter Score (NPS) Simulado** | **$\ge 75$** | Aferido nos testes com usuários do público-alvo (Entrega 4, issue #21). |

---

## 7. Conclusão e Próximos Passos

A modelagem financeira da **Issue #50** comprova a sustentabilidade do modelo de negócios do projeto **De volta à minha terra**:
* O modelo de 10% com mínimo de R$ 2,00 viabiliza a operação mesmo com número modesto de participantes (27 passageiros ativos);
* O risco financeiro para os fundadores é reduzido, com custos fixos mínimos suportáveis com o próprio fluxo de caixa operacional;
* Como próximos passos para a execução real após a disciplina, recomenda-se:
  1. Consulta jurídica formal sobre os termos de uso de carona solidária e intermediação de cobrança de taxa de serviço;
  2. Abertura formal da sociedade limitada e credenciamento de conta jurídica digital com API Pix homologada;
  3. Acompanhamento dos resultados do teste da taxa de reserva da Entrega 4 para eventual calibragem do percentual.
