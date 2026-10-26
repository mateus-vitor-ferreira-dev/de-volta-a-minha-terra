---
projeto: De volta à minha terra
tipo: entrega 5 — inventário de dados pessoais
data: 05/10/2026
---

# Inventário de dados pessoais

Este inventário responde, para cada dado pessoal, **o quê, por quê, com que base legal, onde fica, por quanto tempo e quem acessa**. Ele cobre dois tratamentos diferentes: o **aplicativo** (seção 1) e a **pesquisa acadêmica** com estudantes (seção 2).

**Legenda da coluna Situação:** ✅ já existe no código (migrations em `backend/src/main/resources/db/migration`) · 🗓️ planejado em [`docs/requisitos.md`](../../docs/requisitos.md) e [`docs/arquitetura.md`](../../docs/arquitetura.md), ainda sem código.

**Bases legais (LGPD, art. 7º):** **contrato** (V, execução de contrato com o titular, ou seja, os termos de uso) · **legítimo interesse** (IX) · **obrigação legal** (II) · **consentimento** (I).

> [!NOTE]
> Os prazos de guarda marcados como *proposta* ainda não foram decididos pelo grupo nem implementados. Eles estão na lista de [pendências](analise-lgpd.md#6-pendências).

## 1. Aplicativo

### 1.1 Conta e perfil (`usuarios`)

| Dado | Coluna | Finalidade | Base legal | Quem vê | Situação |
|---|---|---|---|---|---|
| Nome | `nome` | Identificar a pessoa nas viagens e reservas | Contrato | Todos os usuários, nos detalhes da viagem (RF06) e na lista de passageiros (RF08) | ✅ |
| E-mail | `email` | Login, recuperação de acesso e avisos de reserva (RF13) | Contrato | Só o próprio titular | ✅ |
| Senha | `senha_hash` | Autenticação. Guarda-se **só o hash BCrypt** (custo 12), nunca a senha | Contrato | Ninguém: nem a equipe consegue ler | ✅ |
| WhatsApp | `whatsapp` | Contato entre motorista e passageiro, que combinam a viagem fora do app | Contrato | **Só quem tem reserva confirmada na mesma viagem** (RN07, RF08) | ✅ coluna · 🗓️ tela (RF02) |
| Foto | `foto_url` | Reconhecer a pessoa no embarque | Contrato | Todos os usuários (RF06) | ✅ coluna · 🗓️ tela (RF02) |
| Chave Pix | `chave_pix` | O passageiro paga a divisão de custos direto ao motorista (RN01) | Contrato | **Só passageiros com reserva confirmada** naquela viagem (RN07, RF08) | ✅ coluna · 🗓️ tela (RF02) |
| Consumo do carro (km/l) | `consumo_km_por_litro` | Sugerir o valor justo por passageiro (RF11) | Contrato | Só o próprio motorista | ✅ coluna · 🗓️ tela (RF02) |
| Cidade natal e cidade de estudo | `cidade_natal_id`, `cidade_estudo_id` | Mostrar as próximas viagens da rota na página inicial (RF10) | Contrato | Só o próprio titular | ✅ coluna · 🗓️ tela (RF10) |
| Tentativas de login e bloqueio | `tentativas_login_falhas`, `bloqueado_ate` | Bloquear a conta por 15 minutos após 5 senhas erradas (RNF02) | Legítimo interesse (segurança) | Ninguém além do sistema | ✅ |
| Aceite dos termos | `termos_aceitos_em` | Provar quando o titular aceitou os termos e a política | Contrato | Equipe, se precisar comprovar | ✅ |
| Datas da conta | `criado_em`, `atualizado_em`, `removido_em` | Controle da conta e da exclusão | Contrato | Equipe | ✅ |

**Onde fica:** PostgreSQL de produção, no provedor de hospedagem da API (a definir, ver [pendências](analise-lgpd.md#6-pendências)).
**Por quanto tempo:** enquanto a conta existir. Na exclusão da conta (RNF01, [#19](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/19)), nome, e-mail, WhatsApp e chave Pix são anonimizados e as sessões são apagadas. A linha continua existindo para manter o histórico das reservas, sem dados que identifiquem a pessoa.

### 1.2 Sessão de login (`spring_session`, `spring_session_attributes`)

| Dado | Finalidade | Base legal | Prazo | Situação |
|---|---|---|---|---|
| ID da sessão (cookie `HttpOnly`) e ID numérico do usuário logado (a sessão não guarda e-mail nem nome) | Manter o login (ADR 0002) | Contrato | Expira após 7 dias sem uso. Logout e exclusão de conta apagam na hora | ✅ |
| Cookie `XSRF-TOKEN` | Proteção contra CSRF | Legítimo interesse (segurança) | Duração da sessão do navegador | ✅ |

O app **não usa cookies de publicidade nem de análise de terceiros**.

### 1.2.1 Guardado só no aparelho (`localStorage`)

| Dado | Finalidade | Base legal | Prazo | Situação |
|---|---|---|---|---|
| As últimas 3 rotas buscadas (origem e destino, sem data) | Repetir a busca com um toque | Legítimo interesse (usabilidade) | Até a pessoa tocar em "Limpar" na busca ou limpar os dados do navegador. Nunca vai para o servidor | ✅ |

### 1.3 Verificação universitária (`verificacoes_universitarias`) · 🗓️ RF09

| Dado | Finalidade | Base legal | Quem vê | Prazo |
|---|---|---|---|---|
| E-mail institucional | Confirmar o vínculo com a faculdade e conceder o selo (RN03) | **Consentimento**: a verificação é opcional | Só o titular. Os outros veem apenas o selo | Até o titular remover a verificação ou excluir a conta |
| Faculdade e curso | Exibir o selo "Estudante <Faculdade> · <Curso>" e o filtro "só da minha faculdade" (RF05) | Consentimento | Todos os usuários (selo) | Idem |
| Token de confirmação | Validar o link enviado por e-mail | Consentimento | Ninguém | *Proposta:* apagar após a confirmação ou após 24 h |

### 1.4 Viagens e reservas (`viagens_recorrentes`, `viagens`, `reservas`) · 🗓️ RF03, RF04, RF07, RF12

| Dado | Finalidade | Base legal | Quem vê | Prazo |
|---|---|---|---|---|
| Motorista, origem, destino, data e hora, ponto de encontro, vagas e valor por passageiro | Anunciar e buscar caronas; o ponto de encontro diz ao passageiro onde embarcar | Contrato | Público (busca, RF05; o ponto de encontro, nos detalhes, RF06) | *Proposta:* manter enquanto a conta existir, para o histórico ("Minhas viagens", RF12) |
| Passageiro, vagas reservadas e situação da reserva | Reservar e cancelar | Contrato | O passageiro e o motorista daquela viagem | Idem |

Juntos, origem, destino e horários recorrentes revelam **a rotina e a cidade de origem** de uma pessoa. Por isso a análise trata esse conjunto como risco ([análise, seção 5](analise-lgpd.md#5-riscos)). O **ponto de encontro** é texto livre e público: se o motorista digitar o endereço de casa, ele fica exposto a quem abre o link. A tela pede um lugar público (portaria, posto) e avisa que o link é público.

### 1.5 E-mails (`emails_pendentes`) · 🗓️ RF13

| Dado | Finalidade | Base legal | Prazo |
|---|---|---|---|
| Destinatário e conteúdo do e-mail (o de reserva confirmada leva valor, chave Pix e WhatsApp do motorista) | Avisar nova reserva, confirmação e cancelamento | Contrato | O e-mail **sai da tabela assim que é enviado**. O que falhou ou foi descartado (mais de 24 h na fila) é apagado em 7 dias. Excluir a conta apaga na hora os e-mails ainda na fila para a pessoa. O erro guardado é só o tipo, nunca a mensagem do servidor, que costuma repetir o endereço |

### 1.6 Registros técnicos

| Dado | Onde | Finalidade | Base legal | Situação |
|---|---|---|---|---|
| Endereço IP e data e hora dos acessos | Logs do servidor e do provedor de hospedagem | Segurança e limite de requisições por IP (Bucket4j, arquitetura, seção 7) | Legítimo interesse. O Marco Civil da Internet (Lei 12.965/2014, art. 15) exige que provedores de aplicação guardem registros de acesso por 6 meses | 🗓️ |
| Erros da aplicação | Sentry (plano gratuito) | Corrigir falhas | Legítimo interesse | 🗓️ |

Regra da arquitetura (seção 7): **logs registram apenas IDs**, nunca e-mail, telefone ou chave Pix.

### 1.7 Dados que **não** são pessoais

`cidades` (municípios do IBGE) e `faculdades`/`faculdades_cidades` (cadastro público do e-MEC) são dados públicos de referência.

### 1.8 Com quem os dados são compartilhados

| Destinatário | O que recebe | Por quê | Situação |
|---|---|---|---|
| Outros usuários | Nome, foto e selo. WhatsApp e Pix **só** depois de uma reserva confirmada | É a própria função do app (RF06, RF08) | ✅ regra definida · 🗓️ telas |
| Provedor de hospedagem (API e banco) | Todos os dados do banco, como operador | Hospedar o sistema | Provedor em definição ([#3](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/3)) |
| Resend (e-mail) | E-mail do destinatário e conteúdo da mensagem | Enviar notificações (RF13) | 🗓️ ([#7](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/7)) |
| Sentry | Dados técnicos dos erros | Monitorar falhas | 🗓️ |
| WhatsApp e bancos (Pix) | Nada é enviado pela plataforma. O app mostra o link `wa.me` e a chave, e os próprios usuários seguem dali | Contato e pagamento fora do app (RN01) | — |

Resend e Sentry são empresas com servidores fora do Brasil, então há **transferência internacional** (LGPD, art. 33). Ver [análise, seção 1](analise-lgpd.md#1-bases-legais).

## 2. Pesquisa acadêmica (entrevistas e testes)

| Dado | Onde | Finalidade | Base legal | Quem acessa | Prazo |
|---|---|---|---|---|---|
| Primeiro nome e WhatsApp de quem topou a entrevista | Formulário e planilha do Google ([`kit/formulario-recrutamento.gs`](../pesquisa/entrevistas/kit/formulario-recrutamento.gs)). **Nunca** no repositório | Marcar a conversa | Consentimento (o formulário diz para que serve) | Integrantes adicionados à planilha | Apagar a coluna do WhatsApp quando as entrevistas acabarem, como o formulário promete |
| Ficha da entrevista (curso, região de origem, frequência de viagem, relato) | `trabalho-pratico/pesquisa/entrevistas/participante-NN.md` | Evidência da validação do problema (E2) | Consentimento, colhido no início da entrevista ([`kit/roteiro.md`](../pesquisa/entrevistas/kit/roteiro.md)) | Repositório, que o professor acessa | Até o fim da disciplina. Participantes identificados só por número |
| Áudio da entrevista, se a pessoa autorizar | Aparelho de quem entrevistou. **Nunca** no repositório ([roteiro](../pesquisa/entrevistas/kit/roteiro.md)) | Não perder o relato ao preencher a ficha | Consentimento, pedido antes de gravar | Só quem entrevistou | *Proposta:* apagar depois que a ficha for preenchida |
| Resultados dos testes do MVP | `trabalho-pratico/entrega-04/testes/` | Evidência da validação do MVP (E4) | Consentimento | Idem | Idem |

Isso segue a seção 22 do enunciado: não coletar dados desnecessários, preservar a identidade e guardar as evidências com responsabilidade.
