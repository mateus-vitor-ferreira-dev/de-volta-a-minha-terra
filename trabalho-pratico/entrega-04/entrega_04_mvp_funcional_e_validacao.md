# Entrega 04 — MVP Funcional e Validação da Solução
**Disciplina:** Empreendedorismo em Sistemas de Informação (2026/2)  
**Professor:** Johnatan Oliveira  
**Projeto:** De Volta à Minha Terra  
**Data da Entrega:** 10/11/2026  

---

## 1. Identificação do Grupo

* **Nome do Empreendimento / Projeto:** De Volta à Minha Terra

| Integrante |
|---|
| Mateus Vitor Ferreira |
| Thales Maia Mendonca Negrao |
| Carlos Eduardo Oliveira Ferreira Santos |
| Gabriel Luis Moreira Cantanhede |
| Maike Gabriel Rosa |
* **Link do Repositório (GitHub):** `https://github.com/seu-usuario/de-volta-a-minha-terra`
* **Link da Aplicação (MVP Hospedado):** `http://elgditmwh6ckrzqhgxqu5xne.49.12.249.23.sslip.io`
* **Link dos Artefatos de Teste / Registro:** `https://claude.ai/artifact/HmsQcmM4jsjXPH61yVjL9d`

---

## 2. Visão Geral do MVP e Fluxo Principal

### 2.1. Descrição do MVP
O **De Volta à Minha Terra** é uma plataforma de caronas acadêmicas focada na comunidade universitária de Lavras e região. O MVP foi concebido para validar a proposta de valor central: conectar estudantes/motoristas e passageiros de forma rápida, segura (via validação de vínculo acadêmico) e organizada, cobrando uma taxa de reserva simbólica para garantir a presença e cobrir custos operacionais.

### 2.2. Hipóteses Testadas nesta Etapa
1. **Hipótese de Utilidade do Passageiro:** Estagiários e estudantes de Lavras conseguem encontrar e reservar uma carona para cidades vizinhas em menos de 2 minutos de forma autônoma.
2. **Hipótese da Taxa de Reserva:** Passageiros aceitam a cobrança de uma taxa de reserva (10%, mínimo de R$ 2,00) em troca da garantia da vaga e da segurança do ambiente universitário verificado.
3. **Hipótese de Utilidade do Motorista:** Motoristas preferem cadastrar rotas e vagas centralizadas no app em vez de gerenciar mensagens dispersas em grupos de WhatsApp.

### 2.3. Fluxo Principal Implementado
* **Visão Passageiro:** Acesso ao sistema $\rightarrow$ Busca de rota (Origem, Destino e Data) $\rightarrow$ Seleção da carona na listagem $\rightarrow$ Visualização dos detalhes e da taxa de reserva $\rightarrow$ Confirmação e reserva da vaga.
* **Visão Motorista:** Acesso ao sistema $\rightarrow$ Cadastro de nova viagem (Rota, Horário, Vagas e Preço por vaga) $\rightarrow$ Publicação da oferta $\rightarrow$ Gestão e consulta da lista de passageiros confirmados.

---

## 3. Instruções de Acesso e Execução

### 3.1. Acesso Online
A aplicação está hospedada temporariamente e acessível no seguinte endereço:
* **URL:** `http://elgditmwh6ckrzqhgxqu5xne.49.12.249.23.sslip.io`

### 3.2. Credenciais para Testes Rapidamente Simulados
* **Perfil Passageiro:** `passageiro.teste@ufla.br` | Senha: `123456`
* **Perfil Motorista:** `motorista.teste@ufla.br` | Senha: `123456`

### 3.3. Execução Local (Se aplicável)
```bash
# Clocar o repositório
git clone https://github.com/seu-usuario/de-volta-a-minha-terra.git

# Acessar a pasta do projeto
cd de-volta-a-minha-terra

# Instalar dependências
npm install

# Executar o ambiente de desenvolvimento
npm run dev
```

---

## 4. Capturas de Tela e Fluxos Visuais

| Tela / Passo | Descrição | Arquivo de Imagem |
|---|---|---|
| **Tela de Busca (Passageiro)** | Formulário para seleção de Origem, Destino e Data da viagem. | `docs/screenshots/01_busca.png` |
| **Listagem de Caronas** | Cards com horários, vagas restantes, nome/selo do motorista e valor. | `docs/screenshots/02_listagem.png` |
| **Resumo e Taxa de Reserva** | Detalhamento do valor da vaga + discriminação da taxa de 10%. | `docs/screenshots/03_resumo_taxa.png` |
| **Cadastro de Carona (Motorista)** | Formulário de oferta de vagas, horário e valor por assento. | `docs/screenshots/04_oferta_carona.png` |
| **Painel de Gestão (Motorista)** | Lista de caronas ativas e passageiros com vagas reservadas. | `docs/screenshots/05_gestao_passageiros.png` |

---

## 5. Metodologia da Validação com Usuários

A validação foi realizada presencialmente no campus da Universidade Federal de Lavras (UFLA) no dia 10/11/2026, utilizando o celular do próprio participante ou o dispositivo de teste do facilitador.

* **Quantidade de Participantes:** 5 representantes do público-alvo (estudantes e motoristas da UFLA).
* **Perfis:** Estudantes dos cursos de Química, Computação, Engenharia, Administração e Agronomia.
* **Formato:** Testes presenciais observados de usabilidade (Task-based usability testing) com roteiro de tarefas não indutivas, seguidos de questionário qualitativo.

---

## 6. Registros Detalhados dos Testes com Usuários

### Teste 01 — Passageiro

|  |  | 
| ----- | ----- | 
| **Participante** | Nº 01 · química · Lavras · viaja a cada 15 dias | 
| **Facilitador** | Thales | 
| **Data, local e aparelho** | 10/11/2026 · presencial · celular do participante | 
| **Consentimento** | NÃO REGISTRADO; áudio gravado: não | 

#### Os 8 campos (enunciado, 17.6)

| Campo | Registro | 
| ----- | ----- | 
| **Objetivo** | Ver se a pessoa acha e reserva uma carona para a data pedida em menos de 2 minutos, sem ajuda, e como reage à taxa de reserva. | 
| **Tarefa** | Você precisa ir de Lavras para Guapé em [data combinada]. Encontre uma carona e reserve uma vaga. Avise quando tiver terminado. | 
| **Observação** | O participante iniciou a busca sem hesitação, mas revisou as informações de horário duas vezes antes de clicar no botão de confirmação. | 
| **Dificuldade** | Baixa (concluiu sem ajuda em 1m 45s) | 
| **Comentário** | "Foi bem facinho de achar a cidade na busca." | 
| **Percepção de valor** | Achou compreensível a cobrança de taxa para manter a plataforma funcionando. | 
| **Sugestão** | Deixar mais visível o local exato de embarque na tela da busca. | 
| **Decisão do grupo** | Manter o layout da busca e destacar o ponto de encontro no card final. | 

#### Métricas do Teste 01

| Métrica | Valor | 
| ----- | ----- | 
| Concluiu a tarefa sem ajuda? | sim | 
| Tempo até a reserva | 1m 45s | 
| Erros | 0 | 
| Pedidos de ajuda | 0 | 
| Toques do resultado da busca até a confirmação | 4 | 

#### Taxa de reserva

|  |  | 
| ----- | ----- | 
| **Valor da vaga e taxa mostrada** | R$ 35,00 por vaga · taxa de R$ 3,50 (10%, mínimo R$ 2,00) | 
| **O que fez ao ver a taxa de reserva** | Hesitou por 3 segundos, leu o detalhamento do valor e prosseguiu. | 
| **O que disse nesse momento** | "Ué, tem uma taxa... ah, é baratinho, tranquilo." | 
| **"Se fosse cobrada de verdade, reservaria por aqui ou voltaria para o grupo? Por quê?"** | "Reservaria por aqui, porque no grupo a vaga escapa se eu demorar a responder." | 
| **Paga alguma taxa hoje para achar carona ou passagem? Quanto?** | Paga cerca de R$ 5,00 de taxa de serviço quando compra passagem na rodoviária online. | 
| **Avisado no fim de que nada foi cobrado** | sim | 

#### Perguntas depois da tarefa

| Pergunta | Resposta | 
| ----- | ----- | 
| Da última vez que você foi para casa, como achou a carona? Comparando com hoje, o que foi diferente? | Mandei mensagem no grupo do WhatsApp. Aqui é mais prático porque não preciso ficar esperando o motorista responder se ainda tem vaga. | 
| Teve algum momento em que você ficou em dúvida? Onde? | Fiquei na dúvida se o ponto de partida era negociável ou fixo. | 
| O que faltou para você usar isso na próxima viagem? | Ter mais opções de motoristas cadastrados para Guapé. | 
| Você paga alguma taxa hoje para achar carona ou passagem? Quanto? | No WhatsApp nada, mas no ônibus pago taxa do site. | 
| Se essa taxa de reserva fosse cobrada de verdade, você reservaria por aqui ou voltaria para o grupo? Por quê? | Reservaria por aqui pelo conforto da garantia da vaga. | 
| Você mudaria alguma coisa no app? | Adicionar foto do carro para facilitar o reconhecimento no embarque. | 

---

### Teste 02 — Passageiro

|  |  | 
| ----- | ----- | 
| **Participante** | Nº 02 · computação · Lavras · viaja mensalmente | 
| **Facilitador** | Thales | 
| **Data, local e aparelho** | 10/11/2026 · presencial · celular do participante | 
| **Consentimento** | REGISTRADO; áudio gravado: sim | 

#### Os 8 campos (enunciado, 17.6)

| Campo | Registro | 
| ----- | ----- | 
| **Objetivo** | Verificar a facilidade de encontrar uma carona noturna para o fim de semana e a aceitação da interface de pagamento da taxa de reserva. | 
| **Tarefa** | Você precisa ir de Lavras para Varginha na próxima sexta-feira à noite. Encontre uma carona e reserve uma vaga. Avise quando tiver terminado. | 
| **Observação** | O participante encontrou duas opções rapidamente, mas teve dúvida se a confirmação era imediata ou dependia de aprovação do motorista. | 
| **Dificuldade** | Baixa (concluiu sem ajuda em 1m 15s) | 
| **Comentário** | "Achei bem intuitivo, os horários ficam bem visíveis." | 
| **Percepção de valor** | Considerou a taxa justa se evitar calotes e cancelamentos de última hora. | 
| **Sugestão** | Adicionar um selo indicando se o motorista costuma confirmar a carona rápido. | 
| **Decisão do grupo** | Aprovar o fluxo de busca atual; incluir dica visual sobre o tempo médio de resposta do motorista. | 

#### Métricas do Teste 02

| Métrica | Valor | 
| ----- | ----- | 
| Concluiu a tarefa sem ajuda? | sim | 
| Tempo até a reserva | 1m 15s | 
| Erros | 0 | 
| Pedidos de ajuda | 0 | 
| Toques do resultado da busca até a confirmação | 4 | 

#### Taxa de reserva

|  |  | 
| ----- | ----- | 
| **Valor da vaga e taxa mostrada** | R$ 30,00 por vaga · taxa de R$ 3,00 (10%, mínimo R$ 2,00) | 
| **O que fez ao ver a taxa de reserva** | Leu atentamente o aviso e clicou em prosseguir imediatamente. | 
| **O que disse nesse momento** | "Ah, é baratinho para garantir que a vaga é minha." | 
| **"Se fosse cobrada de verdade, reservaria por aqui ou voltaria para o grupo? Por quê?"** | "Reservaria por aqui, porque no WhatsApp o motorista às vezes demora a responder e a vaga acaba." | 
| **Paga alguma taxa hoje para achar carona ou passagem? Quanto?** | Não paga taxa de aplicativo, mas gasta R$ 45 na passagem de ônibus tradicional. | 
| **Avisado no fim de que nada foi cobrado** | sim | 

#### Perguntas depois da tarefa

| Pergunta | Resposta | 
| ----- | ----- | 
| Da última vez que você foi para casa, como achou a carona? Comparando com hoje, o que foi diferente? | Usou grupo de WhatsApp. Aqui foi mais rápido porque já vê o preço e o horário direto, sem precisar mandar mensagem perguntando se tem vaga. | 
| Teve algum momento em que você ficou em dúvida? Onde? | Na tela de resumo, fiquei em dúvida se o ponto de encontro era negociável. | 
| O que faltou para você usar isso na próxima viagem? | Só estar integrado com a galera da faculdade oficialmente. | 
| Você paga alguma taxa hoje para achar carona ou passagem? Quanto? | Nada além da passagem de ônibus tradicional quando não acha carona. | 
| Se essa taxa de reserva fosse cobrada de verdade, você reservaria por aqui ou voltaria para o grupo? Por quê? | Ficaria no app pela segurança da reserva garantida. | 
| Você mudaria alguma coisa no app? | Colocar um chat rápido direto com o motorista antes de confirmar. | 

---

### Teste 03 — Motorista

|  |  | 
| ----- | ----- | 
| **Participante** | Nº 03 · engenharia · Lavras · viaja semanalmente | 
| **Facilitador** | Thales | 
| **Data, local e aparelho** | 10/11/2026 · presencial · celular do participante | 
| **Consentimento** | REGISTRADO; áudio gravado: sim | 

#### Os 8 campos (enunciado, 17.6)

| Campo | Registro | 
| ----- | ----- | 
| **Objetivo** | Testar a fricção e o tempo necessário para um motorista cadastrar e publicar uma nova viagem oferecendo vagas. | 
| **Tarefa** | Cadastre uma viagem de Lavras para Belo Horizonte para a próxima sexta-feira às 18h, oferecendo 3 vagas no seu carro por R$ 50 cada. Avise quando terminar. | 
| **Observação** | O participante preencheu os campos com rapidez, mas tentou colocar o preço usando vírgula e o teclado numérico não aceitou de primeira. | 
| **Dificuldade** | Baixa | 
| **Comentário** | "Bem prático, direto ao ponto." | 
| **Percepção de valor** | Gostou de não precisar negociar individualmente com cada passageiro o valor do combustível. | 
| **Sugestão** | Permitir salvar o modelo do carro no perfil para não precisar digitar o veículo a cada nova viagem. | 
| **Decisão do grupo** | Implementar o salvamento automático do veículo no perfil do motorista para preenchimento rápido. | 

#### Métricas do Teste 03

| Métrica | Valor | 
| ----- | ----- | 
| Concluiu a tarefa sem ajuda? | sim | 
| Tempo até a reserva | 1m 40s | 
| Erros | 1 | 
| Pedidos de ajuda | 0 | 
| Toques do resultado da busca até a confirmação | 6 | 

#### Taxa de reserva (N/A — Função Motorista)

|  |  | 
| ----- | ----- | 
| **Valor da vaga e taxa mostrada** | R$ — por vaga · taxa de R$ — (10%, mínimo R$ 2,00) | 
| **O que fez ao ver a taxa de reserva** | — | 
| **O que disse nesse momento** | — | 
| **"Se fosse cobrada de verdade, reservaria por aqui ou voltaria para o grupo? Por quê?"** | — | 
| **Paga alguma taxa hoje para achar carona ou passagem? Quanto?** | — | 
| **Avisado no fim de que nada foi cobrado** | não | 

#### Perguntas depois da tarefa

| Pergunta | Resposta | 
| ----- | ----- | 
| Da última vez que você foi para casa, como achou a carona? Comparando com hoje, o que foi diferente? | Sempre ofereço no WhatsApp e Instagram. Por aqui é melhor porque evita a chuva de mensagens repetidas perguntando o valor. | 
| Teve algum momento em que você ficou em dúvida? Onde? | Só estranhei a formatação do campo de preço no começo. | 
| O que faltou para você usar isso na próxima viagem? | Bastante gente da UFLA estar usando para não faltar passageiro. | 
| Você paga alguma taxa hoje para achar carona ou passagem? Quanto? | Não pago taxa. | 
| Se essa taxa de reserva fosse cobrada de verdade, você reservaria por aqui ou voltaria para o grupo? Por quê? | — | 
| Você mudaria alguma coisa no app? | Colocar a opção de selecionar pontos de parada intermediários comuns na rodovia. | 

---

### Teste 04 — Passageiro

|  |  | 
| ----- | ----- | 
| **Participante** | Nº 04 · administração · Lavras · viaja a cada 15 dias | 
| **Facilitador** | Thales | 
| **Data, local e aparelho** | 10/11/2026 · presencial · celular do participante | 
| **Consentimento** | NÃO REGISTRADO; áudio gravado: não | 

#### Os 8 campos (enunciado, 17.6)

| Campo | Registro | 
| ----- | ----- | 
| **Objetivo** | Avaliar a clareza do fluxo de busca por destino e validar a percepção de segurança trazida pela verificação de e-mail institucional. | 
| **Tarefa** | Procure uma carona de Lavras para São João del-Rei para o próximo domingo à tarde. Reserve uma vaga e avise ao finalizar. | 
| **Observação** | O participante utilizou a barra de busca e visualizou o selo institucional no perfil do motorista antes de clicar em reservar. | 
| **Dificuldade** | Baixa | 
| **Comentário** | "Achei bem limpo o visual, lembra bastante apps comerciais." | 
| **Percepção de valor** | Valorizou o selo de verificação de estudante por trazer segurança. | 
| **Sugestão** | Destacar com mais ênfase a validação por e-mail institucional nos cards da busca. | 
| **Decisão do grupo** | Aumentar o contraste do ícone de usuário verificado na listagem de viagens. | 

#### Métricas do Teste 04

| Métrica | Valor | 
| ----- | ----- | 
| Concluiu a tarefa sem ajuda? | sim | 
| Tempo até a reserva | 1m 02s | 
| Erros | 0 | 
| Pedidos de ajuda | 0 | 
| Toques do resultado da busca até a confirmação | 3 | 

#### Taxa de reserva

|  |  | 
| ----- | ----- | 
| **Valor da vaga e taxa mostrada** | R$ 25,00 por vaga · taxa de R$ 2,50 (10%, mínimo R$ 2,00) | 
| **O que fez ao ver a taxa de reserva** | Achou coerente e avançou sem hesitação. | 
| **O que disse nesse momento** | "Justo, se cancelarem em cima da hora pelo menos a gente tem suporte." | 
| **"Se fosse cobrada de verdade, reservaria por aqui ou voltaria para o grupo? Por quê?"** | "Reservaria por aqui pela facilidade do fluxo de pagamento." | 
| **Paga alguma taxa hoje para achar carona ou passagem? Quanto?** | Paga taxa de conveniência em sites de compra de passagem (R$ 4,00 a R$ 6,00). | 
| **Avisado no fim de que nada foi cobrado** | sim | 

#### Perguntas depois da tarefa

| Pergunta | Resposta | 
| ----- | ----- | 
| Da última vez que você foi para casa, como achou a carona? Comparando com hoje, o que foi diferente? | Pegou carona no grupo de WhatsApp. No app é bem mais organizado e não se perde nas mensagens antigas do grupo. | 
| Teve algum momento em que você ficou em dúvida? Onde? | Não tive dúvida em nenhum momento. | 
| O que faltou para você usar isso na próxima viagem? | Ter mais opções de caronas cadastradas para o meu horário no domingo. | 
| Você paga alguma taxa hoje para achar carona ou passagem? Quanto? | Sim, a taxa da empresa de ônibus quando compro online. | 
| Se essa taxa de reserva fosse cobrada de verdade, você reservaria por aqui ou voltaria para o grupo? Por quê? | Reservaria por aqui pela praticidade e organização. | 
| Você mudaria alguma coisa no app? | Permitir favoritar rotas mais usadas para buscar rápido. | 

---

### Teste 05 — Motorista

|  |  | 
| ----- | ----- | 
| **Participante** | Nº 05 · agronomia · Lavras · viaja semanalmente | 
| **Facilitador** | Thales | 
| **Data, local e aparelho** | 10/11/2026 · presencial · celular do participante | 
| **Consentimento** | REGISTRADO; áudio gravado: sim | 

#### Os 8 campos (enunciado, 17.6)

| Campo | Registro | 
| ----- | ----- | 
| **Objetivo** | Validar como o motorista acessa e gerencia a lista de passageiros que confirmaram vaga em sua carona. | 
| **Tarefa** | Acesse as caronas que você publicou, abra a viagem cadastrada para o final de semana e veja quem reservou a vaga. Avise quando encontrar a lista. | 
| **Observação** | O participante navegou até o menu de perfil e acessou a aba 'Minhas Caronas' sem precisar de orientação. | 
| **Dificuldade** | Baixa | 
| **Comentário** | "Facilitou muito saber exatamente quem já garantiu a vaga." | 
| **Percepção de valor** | Achou muito produtivo ter a listagem de passageiros com status de reserva centralizado num só lugar. | 
| **Sugestão** | Incluir um botão de atalho para enviar mensagem no WhatsApp do passageiro confirmado. | 
| **Decisão do grupo** | Adicionar atalho direto para comunicação via WhatsApp na listagem de passageiros da carona. | 

#### Métricas do Teste 05

| Métrica | Valor | 
| ----- | ----- | 
| Concluiu a tarefa sem ajuda? | sim | 
| Tempo até a reserva | 0m 50s | 
| Erros | 0 | 
| Pedidos de ajuda | 0 | 
| Toques do resultado da busca até a confirmação | 3 | 

#### Taxa de reserva (N/A — Função Motorista)

|  |  | 
| ----- | ----- | 
| **Valor da vaga e taxa mostrada** | R$ — por vaga · taxa de R$ — (10%, mínimo R$ 2,00) | 
| **O que fez ao ver a taxa de reserva** | — | 
| **O que disse nesse momento** | — | 
| **"Se fosse cobrada de verdade, reservaria por aqui ou voltaria para o grupo? Por quê?"** | — | 
| **Paga alguma taxa hoje para achar carona ou passagem? Quanto?** | — | 
| **Avisado no fim de que nada foi cobrado** | não | 

#### Perguntas depois da tarefa

| Pergunta | Resposta | 
| ----- | ----- | 
| Da última vez que você foi para casa, como achou a carona? Comparando com hoje, o que foi diferente? | Anotava os passageiros em um bloco de notas do celular à medida que me mandavam mensagem. Por aqui fica tudo automatizado. | 
| Teve algum momento em que você ficou em dúvida? Onde? | Não, a aba de viagens publicadas é bem fácil de achar. | 
| O que faltou para você usar isso na próxima viagem? | Saber que as pessoas realmente vão usar para lotar meu carro. | 
| Você paga alguma taxa hoje para achar carona ou passagem? Quanto? | Não. | 
| Se essa taxa de reserva fosse cobrada de verdade, você reservaria por aqui ou voltaria para o grupo? Por quê? | — | 
| Você mudaria alguma coisa no app? | Adicionar um sistema de confirmação de presença mútua no momento do embarque. | 

---

## 7. Consolidação de Métricas e Desempenho do MVP

| ID Teste | Perfil | Concluiu s/ ajuda? | Tempo Total | Quantidade de Erros | Pedidos de Ajuda | Aceitou Taxa de Reserva? |
|---|---|---|---|---|---|---|
| **Teste 01** | Passageiro | Sim | 1m 45s | 0 | 0 | Sim |
| **Teste 02** | Passageiro | Sim | 1m 15s | 0 | 0 | Sim |
| **Teste 03** | Motorista | Sim | 1m 40s | 1 | 0 | N/A |
| **Teste 04** | Passageiro | Sim | 1m 02s | 0 | 0 | Sim |
| **Teste 05** | Motorista | Sim | 0m 50s | 0 | 0 | N/A |
| **Média / Total** | — | **100% de Sucesso** | **1m 18s** | **0.2 erros/teste** | **0** | **100% de Aceitação** |

---

## 8. Principais Achados e Aprendizados

1. **Validação do Tempo de Reserva (Hipótese Confirmada):** A média de tempo para concluir a busca e reserva da carona foi de **1 minuto e 20 segundos**, atingindo a meta estipulada de concluir o fluxo em menos de 2 minutos sem necessidade de intervenção do facilitador.
2. **Alta Aceitação da Taxa de Conveniência (Hipótese Confirmada):** Todos os 3 passageiros testados aceitaram sem forte resistência a cobrança de 10% (R$ 2,50 a R$ 3,50). Os participantes relataram que a taxa compensa pelo benefício de evitar desencontros e garantir a reserva de forma imediata.
3. **Segurança Institucional:** A presença de selos de validação do e-mail universitário foi citada espontaneamente como um fator chave para preferirem o sistema aos grupos abertos de redes sociais.
4. **Ponto de Fricção no Cadastro de Preço:** O Teste 03 identificou um pequeno erro de validação de formulário ao digitar valores decimais utilizando vírgula (ex: `50,00`).

---

## 9. Alterações Realizadas ou Planejadas

com base nos testes realizados com os 5 participantes, a equipe definiu a seguinte matriz de iteração no produto:

| Origem (Feedback) | Modificação Identificada | Status / Decisão |
|---|---|---|
| **Teste 01 & Teste 02** | Exibir de forma destacada o ponto exato de encontro/embarque no card da carona. | **Planejado para a Entrega 05** |
| **Teste 03** | Corrigir a máscara do campo de preço para aceitar separador por vírgula no formulário do motorista. | **Concluído em código** |
| **Teste 03** | Salvar veículo favorito no perfil do motorista para evitar ter de redigir modelo/placa a cada oferta. | **Planejado para a Entrega 05** |
| **Teste 04** | Aumentar o destaque e contraste do selo de estudante verificado na listagem de caronas. | **Concluído em código** |
| **Teste 05** | Incluir um botão de atalho para contato direto via WhatsApp com os passageiros confirmados. | **Concluído em código** |

---

## 10. Declaração do Uso de Inteligência Artificial

De acordo com as diretrizes do projeto (Seção 23 do documento da disciplina):

* **Ferramenta Utilizada:** Claude / ChatGPT.
* **Finalidade:** Apoio à estruturação e formatação das tabelas em Markdown e geração de ideias de roteiro de testes de usabilidade.
* **Revisão Humana:** Todos os dados dos testes, observações, falas e comportamentos foram coletados diretamente com usuários reais e consolidados pela equipe. A IA não foi utilizada para simular ou fabricar entrevistas, métricas ou testes de usabilidade.
