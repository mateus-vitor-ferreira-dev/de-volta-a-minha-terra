<div align="center">

# 🏡 De volta à minha terra

### Caronas entre a cidade onde você estuda e a cidade onde você nasceu.

Plataforma web de caronas intermunicipais para **estudantes universitários**. O motorista anuncia uma viagem **única ou recorrente** ("toda sexta às 17h, de Lavras para Perdões") com vagas e o valor da divisão de custos; o passageiro reserva na hora, vê o valor, copia a chave Pix e chama o motorista no WhatsApp.

<p>
  <img src="https://img.shields.io/badge/status-em_desenvolvimento-F59E0B?style=for-the-badge" alt="Em desenvolvimento"/>
  <img src="https://img.shields.io/badge/UFLA-Empreendedorismo_em_SI-004B87?style=for-the-badge" alt="UFLA — Empreendedorismo em Sistemas de Informação"/>
  <img src="https://img.shields.io/badge/entrega_final-01%2F12%2F2026-1F3864?style=for-the-badge" alt="Entrega final em 01/12/2026"/>
  <a href="docs/requisitos.pdf"><img src="https://img.shields.io/badge/requisitos-PDF-1F3864?style=for-the-badge" alt="Requisitos em PDF"/></a>
  <a href="docs/arquitetura.pdf"><img src="https://img.shields.io/badge/arquitetura-PDF-1F3864?style=for-the-badge" alt="Arquitetura em PDF"/></a>
</p>

<p>
  <a href="https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/actions/workflows/ci.yml"><img src="https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/actions/workflows/ci.yml/badge.svg?branch=develop" alt="CI"/></a>
  <img src="https://img.shields.io/badge/Kotlin-2.3-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin 2.3"/>
  <img src="https://img.shields.io/badge/Spring_Boot-4.1-6DB33F?style=flat-square&logo=springboot&logoColor=white" alt="Spring Boot 4.1"/>
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white" alt="Java 21"/>
  <img src="https://img.shields.io/badge/Vue-3.5-4FC08D?style=flat-square&logo=vuedotjs&logoColor=white" alt="Vue 3.5"/>
  <img src="https://img.shields.io/badge/TypeScript-6-3178C6?style=flat-square&logo=typescript&logoColor=white" alt="TypeScript 6"/>
  <img src="https://img.shields.io/badge/Tailwind-4-06B6D4?style=flat-square&logo=tailwindcss&logoColor=white" alt="Tailwind CSS 4"/>
  <img src="https://img.shields.io/badge/PostgreSQL-17-4169E1?style=flat-square&logo=postgresql&logoColor=white" alt="PostgreSQL 17"/>
</p>

<p>
  <a href="https://elgditmwh6ckrzqhgxqu5xne.49.12.249.23.sslip.io"><img src="https://img.shields.io/badge/no_ar-abrir_o_app-0B6E3F?style=for-the-badge" alt="Abrir o app em produção"/></a>
</p>

<sub>🌐 <strong>No ar:</strong> <a href="https://elgditmwh6ckrzqhgxqu5xne.49.12.249.23.sslip.io">elgditmwh6ckrzqhgxqu5xne.49.12.249.23.sslip.io</a> (abre no Wi-Fi da UFLA; é a URL dos testes) · <a href="https://devolta.digitalcodexa.com">devolta.digitalcodexa.com</a> (fora da UFLA)</sub>

<sub>🎯 <strong>13</strong> requisitos no MVP &nbsp;•&nbsp; ✅ <strong>17</strong> funcionais &nbsp;•&nbsp; ⚙️ <strong>8</strong> não funcionais &nbsp;•&nbsp; 📐 <strong>7</strong> regras de negócio &nbsp;•&nbsp; 🗓️ <strong>9</strong> semanas &nbsp;•&nbsp; 📦 <strong>1</strong> repositório, 2 projetos</sub>

</div>

---

## 📑 Sumário

- [💡 O que é](#-o-que-é)
- [🎓 Trabalho prático](#-trabalho-prático) ← **situação atual e próximas entregas**
- [🚗 Como funciona](#-como-funciona)
- [✨ Destaques de engenharia](#-destaques-de-engenharia)
- [📋 Requisitos](#-requisitos) ← **o que já está pronto e o que falta**
- [🏛️ Arquitetura](#️-arquitetura)
- [🧭 Onde mexer](#-onde-mexer) ← **peguei uma tarefa: em qual pasta eu mexo?**
- [📂 Estrutura de pastas](#-estrutura-de-pastas)
- [🔄 Ciclo de vida de uma viagem](#-ciclo-de-vida-de-uma-viagem)
- [🛠️ Stack](#️-stack)
- [🚀 Rodando localmente](#-rodando-localmente)
- [🧪 Testes](#-testes)
  - [Cronograma de testes do MVP](docs/cronograma-testes-mvp.md)
- [📏 Convenções de código](#-convenções-de-código)
- [🌳 Fluxo de Git](#-fluxo-de-git)
- [🗓️ Cronograma](#️-cronograma)
- [👥 Equipe](#-equipe)

> [!NOTE]
> **Este README é a porta de entrada do projeto**, desenvolvido como trabalho prático de *Empreendedorismo em Sistemas de Informação* (UFLA, 2026/2). **O que o grupo precisa entregar, e quando, está em [`trabalho-pratico/`](trabalho-pratico/).** A especificação completa está em dois documentos: o **[documento de requisitos](docs/requisitos.md)** ([PDF](docs/requisitos.pdf)), com os critérios de aceitação de cada requisito e os padrões do projeto, e a **[arquitetura](docs/arquitetura.md)** ([PDF](docs/arquitetura.pdf)), com stack, modelo de dados, API e roadmap. As decisões que mudaram algo importante ficam em **[docs/adr/](docs/adr/)**. As tarefas estão no **[board do projeto][board]**.

---

## 💡 O que é

Sexta-feira, 15h, grupo "Caronas UFLA ⇄ região" com 600 pessoas: *"alguém indo pra Perdões hoje?"*. A mensagem some embaixo de outras vinte. Quem tem carro e faz o mesmo caminho **toda semana** anuncia de novo toda semana. Ninguém sabe quanto é justo cobrar, a vaga é combinada no privado, o Pix é pedido de um em um, e o motorista leva um desconhecido sem saber se ele estuda mesmo na mesma faculdade.

O **De volta à minha terra** organiza isso em torno de três ideias:

- **A rota de quem estuda fora é sempre a mesma.** O usuário cadastra a cidade natal e a cidade onde estuda, e a página inicial já abre nas viagens desse par, nos dois sentidos. O motorista anuncia uma vez uma viagem **recorrente**, e a plataforma publica as próximas quatro semanas sozinha.
- **Confiança vem da faculdade.** Quem confirma um e-mail institucional ganha o selo *Estudante UFLA · Engenharia de Computação*, e a busca pode mostrar só caronas com gente da mesma faculdade.
- **Preço transparente, dinheiro fora do app.** Uma calculadora sugere o valor justo a partir de distância, consumo e pedágios. A plataforma mostra o valor e a chave Pix; **o pagamento acontece direto entre as pessoas**, sem intermediação financeira.

O MVP valida uma hipótese: **viagens recorrentes com preço transparente, entre pessoas da mesma faculdade, resolvem a volta para casa melhor do que os grupos de WhatsApp de hoje.** A entrega é em **01/12/2026**.

```mermaid
flowchart LR
  E["👩‍🎓 Estudante no celular"] -->|"HTTPS"| C["Coolify (Traefik)<br/>HTTPS automático"]
  C --> A["Imagem Docker única<br/>Spring Boot serve a SPA Vue 3 e a API /api"]
  A --> DB[("PostgreSQL 17")]
  A -->|"SMTP"| R["Resend<br/>e-mails"]
  J["⏰ Agendador<br/>Scheduled + ShedLock"] --> A

  style A fill:#7F52FF,stroke:#4c2fa6,color:#fff
  style C fill:#4FC08D,stroke:#2f7d57,color:#fff
  style DB fill:#4169E1,stroke:#1a2f7a,color:#fff
```

---

## 🎓 Trabalho prático

O projeto é o trabalho prático de **Empreendedorismo em Sistemas de Informação** (UFLA, 2026/2). A disciplina avalia o caminho inteiro — **problema → evidências → proposta de valor → modelo de negócio → MVP → validação → pitch** —, e não só o software: um MVP pequeno e fundamentado em entrevistas reais vale mais que muitas funcionalidades. O [guia do trabalho](trabalho-pratico/README.md) resume o [enunciado](trabalho-pratico/enunciado.pdf) e liga cada exigência a uma tarefa do board.

| Marco | Data | Tema | Situação |
|---|---|---|:-:|
| **E1** | 29/09 | Problema e oportunidade — [PDF](trabalho-pratico/entrega-01/entrega-01.pdf) | ✅ entregue |
| **E2** | 13/10 | Validação do problema e mercado — [PDF](trabalho-pratico/entrega-02/entrega-02.pdf) | ✅ entregue |
| **E3** | 27/10 | Proposta de valor, Business Model Canvas e escopo do MVP — [PDF](trabalho-pratico/entrega-03/entrega-03.pdf) | ✅ entregue |
| **E4** | 10/11 | MVP funcional, publicado e testado com ≥ 5 pessoas do público-alvo — [PDF entregue](<trabalho-pratico/entrega-04/Entrega 04 — MVP Funcional e Validação da Solução.pdf>) · [revisado em 30/11](<trabalho-pratico/entrega-04/Entrega 04 — MVP Funcional e Validação da Solução (revisada em 30-11).pdf>) | ✅ entregue |
| **E5** | 01/12 | Relatório final, formalização simulada, viabilidade, vídeo e pitch — [documentos](trabalho-pratico/entrega-05/README.md) · [vídeo do pitch](https://youtu.be/rRDeVXUiVns) | 🔄 em andamento |

**Situação atual (29/09):** estrutura do software pronta (API, front, CI e deploy em preparação); Entrega 1 escrita, com evidências secundárias; entrevistas da Entrega 2 começam na semana 2. **Aplicação online:** ainda não publicada — o deploy é a tarefa [#3] da semana 1.

> [!WARNING]
> **O maior risco do projeto é legal, não técnico.** O DER-MG trata carona entre desconhecidos como transporte clandestino, e decisões judiciais usaram "rotas repetidas" e "atividade habitual" como critério — exatamente o que a viagem recorrente faz. Isso é hipótese H5 da [Entrega 1](trabalho-pratico/entrega-01/entrega-01.md) e será investigado nas entrevistas antes de a recorrência entrar no produto.

---

## 🚗 Como funciona

| | Regra |
|---|---|
| 🚘 **Viagem única** | O motorista informa origem, destino, data, hora, vagas e se há divisão de custos |
| 🔁 **Viagem recorrente** | Um dia da semana e um horário fixos. A plataforma mantém **4 semanas publicadas à frente**, e cada semana tem as próprias vagas |
| 🧮 **Divisão justa** | Valor sugerido = `(distância ÷ consumo × preço do combustível + pedágios) ÷ (vagas + 1)`. Cobrar acima disso gera um aviso: carona divide custo, não dá lucro (RN02) |
| 🔎 **Busca** | Por origem, destino e data, com o filtro **"só motoristas da minha faculdade"** |
| ✅ **Reserva** | Confirmada **na hora**, sem aprovação do motorista. O motorista pode remover um passageiro se precisar (RN06) |
| 💸 **Pagamento** | Depois da reserva aparecem o valor total, a chave Pix com botão de copiar e o WhatsApp do motorista. **Nada passa pela plataforma** (RN01) |
| 🔒 **Privacidade** | WhatsApp e Pix só aparecem para quem tem reserva confirmada na mesma viagem (RN07) |
| 🎓 **Selo universitário** | Opcional. Quem não tem e-mail institucional usa tudo normalmente, só sem o selo (RN03) |
| 📬 **Avisos** | E-mail na nova reserva, na confirmação e em qualquer cancelamento, em até 5 minutos |

---

## ✨ Destaques de engenharia

> [!NOTE]
> O MVP está em construção. Estas são as decisões já tomadas, que guiam cada PR; as que já estão no código dizem onde.

**A última vaga não é vendida duas vezes.** As vagas livres nunca são gravadas: são calculadas (`vagas_total − soma das reservas confirmadas`). Reservar acontece numa transação que trava a linha da viagem com `SELECT ... FOR UPDATE`. Duas pessoas disputando a última vaga ficam em fila: a segunda lê o total já atualizado e recebe `409 SEM_VAGAS`. Um contador gravado dessincroniza na primeira falha; uma soma não. **Um teste de concorrência com Postgres real (Testcontainers) prova isso** (RF07, RN05).

**Viagem recorrente vira linhas comuns de viagem.** Em vez de a busca, a reserva e o cancelamento terem que entender "regras de recorrência", a regra semanal (`viagens_recorrentes`) **gera** as ocorrências em `viagens`, e todo o resto do sistema trata única e recorrente do mesmo jeito. O job diário pode rodar quantas vezes for preciso: a restrição única `(viagem_recorrente_id, partida_em)` impede ocorrência duplicada, e o ShedLock impede que duas instâncias rodem o job ao mesmo tempo (RF04, RN04).

**Sessão no banco, não JWT.** Front e API ficam na **mesma origem**: o próprio Spring Boot serve o build do Vue, sem proxy de terceiros ([ADR 0005](docs/adr/0005-imagem-unica-sem-vercel.md)). Com isso, a sessão é um cookie `HttpOnly; Secure; SameSite=Lax` guardado no Postgres (Spring Session JDBC), e o JavaScript da página nunca enxerga credencial nenhuma. Logout, bloqueio após 5 senhas erradas e exclusão de conta **encerram a sessão na hora**, sem refresh token para rotacionar nem lista de tokens revogados ([ADR 0002](docs/adr/0002-sessao-em-vez-de-jwt.md), RNF02).

**Uma API JSON responde 401, não redireciona.** Requisição sem sessão recebe `401` puro: sem página de login e sem guardar a requisição na sessão. Já está em [`SegurancaConfig.kt`](backend/src/main/kotlin/br/com/devoltaaminhaterra/compartilhado/config/SegurancaConfig.kt), com teste.

**E-mail não derruba a reserva.** Mandar e-mail dentro da transação acopla a falha do SMTP à regra de negócio. Os e-mails entram na tabela `emails_pendentes` na mesma transação que os gerou, e um enviador agendado os despacha com novas tentativas. A reserva confirma mesmo se o provedor de e-mail estiver fora do ar (RF13).

**Dinheiro é inteiro.** Todo valor trafega e é gravado em **centavos** (`preco_centavos`, `precoCentavos`): `0.1 + 0.2` em ponto flutuante não é `0.3`, e isso vira um centavo de diferença entre o que a tela mostra e o Pix que a pessoa faz. O formatador do front recusa valor que não seja inteiro: [`moeda.ts`](frontend/src/lib/utils/moeda.ts), com teste.

**O código fala a língua do negócio.** Tabelas, classes e variáveis usam o **glossário do domínio**, em português sem acento: `Viagem`/`viagens`, `ViagemRecorrente`, `Reserva`, `precoCentavos`, `partidaEm`. Motorista e passageiro são **papéis** do mesmo usuário (`motorista_id`, `passageiro_id`), não tabelas. Termo novo entra no glossário antes de entrar no código (seção 11.2 dos requisitos).

**O esquema do banco é das migrations, nunca do Hibernate.** `ddl-auto=validate`: se uma entidade não bater com o banco, a aplicação nem sobe. Migrations do Flyway com nome explícito (`V011__criar_tabela_viagens.sql`), uma mudança por arquivo, e **migration aplicada nunca é editada**.

**Dados pessoais não vão para o log.** Logs registram IDs, nunca e-mail, telefone ou chave Pix. Excluir a conta anonimiza nome, e-mail, WhatsApp e Pix e mantém as reservas antigas como histórico, sem dado pessoal (RNF01, LGPD).

---

## 📋 Requisitos

Os critérios de aceitação de cada requisito estão no [documento de requisitos](docs/requisitos.md) (seção 6). Aqui ficam a lista e **o andamento de cada um**.

| Status | Significado |
|---|---|
| ✅ | Pronto: critérios de aceite conferidos na `develop` |
| 🟡 | Começado: parte já está na `develop` |
| ⬜ | Ainda não começado |

**Andamento:** 0 de 13 requisitos prontos. O **fluxo principal da Entrega 4** (RF01, RF02, RF03, RF05, RF06, RF07 e RF08) fica pronto até a semana 4; os demais entram depois da E4, na ordem que a validação confirmar. A semana 1 está em andamento: cadastro e login ([#2]), deploy ([#3]) e cidades do IBGE ([#4]).

> [!TIP]
> **Terminou um requisito? Atualize o status aqui, no mesmo PR**, e cite o PR na coluna *Issue / PR*.

### Regras de negócio

<details>
<summary><strong>RN01 – RN07</strong></summary>

| Código | Regra |
|---|---|
| RN01 | O pagamento é feito direto entre motorista e passageiro, fora da plataforma, pela chave Pix do motorista |
| RN02 | A carona apenas divide custos, sem lucro para o motorista, para não caracterizar transporte remunerado irregular |
| RN03 | O selo universitário é concedido só a quem confirma um e-mail de domínio institucional. A verificação é opcional e não restringe o uso |
| RN04 | Toda viagem tem origem, destino e data/hora. Viagens recorrentes se repetem semanalmente e mantêm 4 ocorrências publicadas à frente |
| RN05 | Um passageiro não pode reservar mais vagas do que as disponíveis |
| RN06 | Reservas são confirmadas automaticamente. O motorista pode remover um passageiro, o que libera a vaga e notifica o passageiro |
| RN07 | WhatsApp e chave Pix de um usuário só ficam visíveis para quem tem reserva confirmada na mesma viagem |

</details>

### Requisitos funcionais

**Prior.:** MUST = entra no MVP · SHOULD = próxima versão · COULD = futuro.

<details open>
<summary><strong>RF01 – RF17</strong></summary>

| Código | Descrição | Prior. | Semana | Status | Issue / PR |
|---|---|:-:|:-:|:-:|---|
| RF01 | Cadastro e login | MUST | 1 | ⬜ | [#2] |
| RF02 | Perfil com WhatsApp, chave Pix e consumo do carro | MUST | 2 | ⬜ | [#5] |
| RF03 | Anunciar viagem única | MUST | 2 | ⬜ | [#8] |
| RF04 | Anunciar viagem recorrente | MUST | 7 | ✅ | [#15] |
| RF05 | Buscar viagens, com filtro "só da minha faculdade" | MUST | 3 | ⬜ | [#10] |
| RF06 | Detalhes da viagem | MUST | 3 | ⬜ | [#11] |
| RF07 | Reservar vaga com confirmação automática | MUST | 4 | ⬜ | [#13] |
| RF08 | Valor, chave Pix e WhatsApp após a reserva | MUST | 4 | ⬜ | [#14] |
| RF09 | Verificação universitária e selo no perfil | MUST | 7 | ⬜ | [#6] |
| RF10 | Minha rota na página inicial | MUST | 8 | ⬜ | [#18] |
| RF11 | Calculadora de divisão justa | MUST | 8 | ⬜ | [#9] |
| RF12 | Minhas viagens e reservas, com cancelamento | MUST | 8 | ⬜ | [#16] |
| RF13 | Notificações por e-mail | MUST | 8 | ⬜ | [#17] |
| RF14 | Vaga cativa em viagem recorrente | SHOULD | — | ✅ | [#23] |
| RF15 | Pedido de carona | SHOULD | — | ⬜ | [#24] |
| RF16 | Avaliação de usuários | COULD | — | ⬜ | [#25] |
| RF17 | Chat interno | COULD | — | ⬜ | [#26] |

</details>

### Requisitos não funcionais

| Código | Categoria | Requisito | Meta | Status |
|---|---|---|---|:-:|
| RNF01 | Conformidade | LGPD: termos, dados pessoais protegidos, exclusão de conta | Contato visível só para participantes; exclusão no perfil ([#19]) | ⬜ |
| RNF02 | Segurança | Autenticação segura e tráfego criptografado | 100% HTTPS · senha com BCrypt · bloqueio após 5 tentativas | ⬜ |
| RNF03 | Usabilidade | Responsivo e mobile-first | Lighthouse mobile ≥ 80 · sem rolagem lateral a partir de 320px ([#20]) | ⬜ |
| RNF04 | Usabilidade | Fluxo principal intuitivo | 90% de sucesso sem ajuda com 5 usuários ([#21]) | ⬜ |
| RNF05 | Desempenho | Operações críticas rápidas | p95 < 500 ms em busca, anúncio e reserva | ⬜ |
| RNF06 | Disponibilidade | Disponível na maior parte do tempo | Uptime ≥ 99% ao mês | ⬜ |
| RNF07 | Escalabilidade | Crescer sem degradar (SHOULD) | 500 usuários simultâneos mantendo o RNF05 | ⬜ |
| RNF08 | Manutenibilidade | Fácil de entender e evoluir (SHOULD) | Cobertura ≥ 70% no backend | ⬜ |

---

## 🏛️ Arquitetura

Uma **API Kotlin + Spring Boot**, uma **SPA Vue 3** e um **PostgreSQL**, num único repositório. Sem microsserviços, fila externa ou cache distribuído: nada disso é exigido pelos requisitos do MVP, e cada peça a mais custaria semanas que o prazo não tem. O detalhamento completo, com o SQL das tabelas principais, está na [arquitetura](docs/arquitetura.md).

### A API, em resumo

Tudo sob `/api`, JSON em camelCase, valores em centavos e datas em UTC. Erros num formato único: `{ "codigo": "SEM_VAGAS", "mensagem": "Não há vagas suficientes" }`.

| Recurso | Rotas | Requisitos |
|---|---|---|
| Conta e sessão | `POST /api/usuarios` · `POST /api/sessoes` · `DELETE /api/sessoes/atual` · `GET/PATCH/DELETE /api/usuarios/eu` | RF01, RF02, RNF01 |
| Verificação universitária | `POST /api/verificacoes-universitarias` · `POST .../confirmacao` | RF09 |
| Viagens | `POST /api/viagens` · `GET /api/viagens` · `GET /api/viagens/{id}` · `POST /api/viagens/{id}/cancelamento` | RF03, RF05, RF06, RF12 |
| Viagens recorrentes e vagas cativas | `POST /api/viagens-recorrentes` · `POST /api/viagens-recorrentes/{id}/encerramento` · `POST /api/viagens-recorrentes/{id}/vagas-cativas` · `POST /api/viagens-recorrentes/vagas-cativas/{id}/cancelamento` | RF04, RF14 |
| Reservas | `POST /api/viagens/{id}/reservas` · `GET /api/reservas/{id}` · `POST /api/reservas/{id}/cancelamento` · `DELETE /api/viagens/{id}/reservas/{reservaId}` | RF07, RF08, RF12 |
| Apoio | `GET /api/cidades?busca=` · `GET /api/divisao-de-custos` · `GET /api/minha-rota/viagens` · `GET /api/usuarios/eu/viagens` · `GET /api/usuarios/eu/reservas` | RF10, RF11, RF12 |

### Dados

| Tabela | Papel |
|---|---|
| `cidades` | Os 5.570 municípios do IBGE ([ADR 0003](docs/adr/0003-cidades-do-ibge-em-migration.md)) |
| `usuarios` | Conta, perfil, WhatsApp, chave Pix, cidade natal e cidade de estudo |
| `dominios_institucionais` · `verificacoes_universitarias` | Domínios aceitos (`ufla.br`) e as verificações feitas |
| `viagens_recorrentes` | A regra semanal: dia, horário, vagas, preço |
| `vagas_cativas` | Vaga fixa de passageiro em viagem recorrente, alocada automaticamente nas ocorrências |
| `viagens` | Viagem única ou ocorrência gerada pela regra semanal |
| `reservas` | Vagas de um passageiro numa viagem: `CONFIRMADA`, `CANCELADA` ou `REMOVIDA` |
| `emails_pendentes` | Saída de e-mails com novas tentativas |

> [!IMPORTANT]
> **Três regras que valem em todo o código:** dinheiro em **centavos inteiros**, datas gravadas em **UTC** (a conversão para o horário de Brasília acontece num lugar só) e WhatsApp/Pix **nunca** saem em rota pública.

---

## 🧭 Onde mexer

> **Esta seção responde uma pergunta só: *"peguei uma tarefa, em qual pasta eu mexo?"*.** A explicação de cada pasta vem logo depois, em [📂 Estrutura de pastas](#-estrutura-de-pastas).

### O projeto em cinco pastas

| Pasta | O que é | Pense nela como |
|---|---|---|
| 📁 **`backend/`** | A API em Kotlin: regras, banco, segurança, e-mails, agendador | **O cartório.** Decide se há vaga, quem vê o Pix de quem e quanto é justo cobrar |
| 📁 **`frontend/`** | As telas em Vue: o que o estudante vê no celular | **O balcão.** Mostra o que o cartório decidiu e leva os pedidos até ele |
| 📁 **`docs/`** | Requisitos, arquitetura, decisões (ADRs) e marca | **O contrato.** O que foi combinado, e por quê |
| 📁 **`rotas-api/`** | Uma pasta por assunto da API, com as rotas documentadas e a coleção do Insomnia/Postman | **O cardápio.** O que dá para pedir à API e como pedir |
| 📁 **`trabalho-pratico/`** | O que a disciplina pede: guia, enunciado, entregas e a pesquisa com pessoas reais | **O caderno da disciplina.** Não tem código; é onde fica a nota |

Na dúvida entre backend e frontend, pergunte: **"isso é uma regra?"** Se for, é backend. O front pode calcular para mostrar (a calculadora de divisão, por exemplo), mas **o servidor sempre recalcula e decide**.

### Quero fazer… vou para…

| Quero… | Vou para | Tarefas no board |
|---|---|---|
| Atualizar a lista de cidades do IBGE ou de faculdades do e-MEC | `backend/scripts/` (gera a migration de carga; veja os ADRs 0003 e 0004) | [#4] |
| Criar ou mudar uma tabela | `backend/src/main/resources/db/migration/` (migration **nova**, nunca editar uma aplicada) | [#4], [#2] |
| Cadastro, login, sessão, bloqueio | `backend/.../usuario/`, `backend/.../sessao/`, `backend/.../compartilhado/config/` e `frontend/src/features/autenticacao/` | [#2] |
| Perfil, WhatsApp, Pix, exclusão de conta | `backend/.../usuario/` e `frontend/src/features/perfil/` | [#5], [#19] |
| Verificação universitária e selo | `backend/.../verificacao/` e `frontend/src/features/verificacao/` | [#6] |
| Anunciar, buscar, detalhar viagem, calculadora | `backend/.../viagem/` e `frontend/src/features/viagens/` | [#8], [#9], [#10], [#11] |
| Viagem recorrente e o job das 4 semanas | `backend/.../viagem/` (gerador de ocorrências) | [#15] |
| Reservar, cancelar, remover passageiro | `backend/.../reserva/` e `frontend/src/features/reservas/` | [#13], [#14], [#16] |
| Minha rota (página inicial) | `backend/.../rota/` e `frontend/src/features/minha-rota/` | [#18] |
| E-mails | `backend/.../compartilhado/` (saída de e-mails) e `backend/src/main/resources/templates/email/` | [#7], [#17] |
| Testar uma rota no Insomnia ou no Postman, ou documentar uma rota nova | `rotas-api/`, uma pasta por assunto (autenticação, cidades, faculdades), cada uma com a documentação e a coleção para importar | toda tarefa com rota |
| Chamar a API a partir de uma tela | `frontend/src/lib/api.ts` (já cuida do CSRF e dos erros) | — |
| Formatar dinheiro, telefone, data | `frontend/src/lib/utils/` | — |
| Um componente usado por **mais de uma** tela | `frontend/src/components/ui/` | — |
| Escrever teste do backend | `backend/src/test/kotlin/...`, **no mesmo pacote** da classe testada | toda tarefa |
| Escrever teste do frontend | Ao lado do arquivo testado, terminando em `.test.ts` | toda tarefa |
| Deploy, CI, variáveis | `Dockerfile`, `deploy/`, `.github/workflows/ci.yml` | [#3] |
| Registrar uma decisão de arquitetura | `docs/adr/NNNN-titulo.md` | — |
| Registrar um bug ou uma ideia | Não é pasta: é uma **issue nova**, com o modelo certo, no [board][board] | — |

`backend/...` = `backend/src/main/kotlin/br/com/devoltaaminhaterra/`.

### O que ninguém edita à mão

| Pasta ou arquivo | Por quê |
|---|---|
| `backend/build/`, `backend/.gradle/`, `frontend/node_modules/`, `frontend/dist/` | Gerados pelo Gradle e pelo npm, nem vão para o GitHub. Na dúvida, apague: voltam no próximo build |
| `frontend/package-lock.json` | O npm atualiza sozinho. Vai no commit, mas não se edita |
| `backend/gradlew`, `backend/gradlew.bat`, `backend/gradle/wrapper/` | O Gradle Wrapper. Só se usa, nunca se mexe |
| Migrations já aplicadas | Corrigir uma migration aplicada faz os ambientes divergirem. Crie uma nova |
| Arquivos `.gitkeep` | Só existem para a pasta vazia aparecer no GitHub. Apague quando a pasta ganhar o primeiro arquivo |

---

## 📂 Estrutura de pastas

```text
de-volta-a-minha-terra/
├── backend/                                API KOTLIN + SPRING BOOT (Gradle)
│   ├── build.gradle.kts                    dependências, ktlint, toolchain Java 21
│   └── src/
│       ├── main/kotlin/br/com/devoltaaminhaterra/
│       │   ├── BackendApplication.kt       ponto de entrada
│       │   ├── compartilhado/config/       segurança, sessão, CSRF, relógio
│       │   ├── compartilhado/erro/         formato único de erro da API
│       │   ├── usuario/                    cadastro, perfil, exclusão de conta
│       │   ├── sessao/                     login, logout, bloqueio por tentativas
│       │   ├── verificacao/                e-mail institucional e selo
│       │   ├── cidade/                     busca de cidades do IBGE
│       │   ├── faculdade/                  faculdades por cidade (e-MEC)
│       │   ├── viagem/                     única, recorrente, busca, detalhes, divisão
│       │   ├── reserva/                    reservar, contato, cancelar, remover
│       │   └── rota/                       Minha rota
│       ├── main/resources/
│       │   ├── application.yml             configuração por variáveis de ambiente
│       │   ├── db/migration/               V001__…sql (Flyway)
│       │   └── templates/email/            modelos HTML dos e-mails
│       └── test/kotlin/...                 espelha os pacotes de main
├── frontend/                               SPA VUE 3 + VITE + TYPESCRIPT
│   ├── vite.config.ts                      proxy /api → API local na porta 8080
│   └── src/
│       ├── main.ts · App.vue               entrada e raiz
│       ├── router/index.ts                 rotas das telas
│       ├── lib/api.ts                      cliente HTTP (CSRF + erros)
│       ├── lib/utils/                      moeda (centavos), telefone, data
│       ├── components/ui/                  componentes genéricos
│       └── features/                       UMA PASTA POR FUNCIONALIDADE
│           ├── autenticacao/ · perfil/ · verificacao/
│           ├── viagens/ · reservas/
│           └── minha-rota/paginas/PaginaInicial.vue
├── docs/                                   SOBRE O SOFTWARE
│   ├── requisitos.md · arquitetura.md      produto e software (md + PDF)
│   ├── adr/                                decisões de arquitetura
│   └── marca/                              logo em SVG
├── rotas-api/                              UMA PASTA POR ASSUNTO: rotas + coleção do Insomnia/Postman
├── trabalho-pratico/                       SOBRE A DISCIPLINA
│   ├── README.md                           o que o grupo precisa entregar, e quando
│   ├── enunciado.pdf · uso-de-ia.md        o trabalho e o registro do uso de IA
│   ├── entrega-01/ … entrega-05/           uma pasta por entrega: PDF enviado, texto e fontes/
│   └── pesquisa/                           entrevistas e questionário (E2)
├── deploy/                                 PRODUÇÃO: guia do Coolify, script de deploy (coolify/), planos B na AWS e na Oracle, compose e .env.example
├── .github/                                CI, modelo de PR e modelos de issue
├── Dockerfile                              imagem única: build do Vue dentro do jar do Spring Boot
└── docker-compose.yml                      Postgres local na porta 5434
```

**Por funcionalidade, não por camada.** Tudo sobre reservas mora em `reserva/` no back e em `features/reservas/` no front: entidade, repositório, serviço, controller, DTOs, telas e testes. Mexer em reservas não obriga a abrir cinco pastas diferentes, e cada pacote pode ser lido sozinho.

---

## 🔄 Ciclo de vida de uma viagem

```mermaid
stateDiagram-v2
  [*] --> PUBLICADA: motorista anuncia (RF03)<br/>ou o job gera (RF04)
  PUBLICADA --> CANCELADA: motorista cancela<br/>(RF12)
  PUBLICADA --> CONCLUIDA: a data de partida<br/>passou
  note left of PUBLICADA
    Reservas feitas (RF07) e
    canceladas (RF12) não
    mudam o estado da viagem
  end note
  CANCELADA --> [*]
  CONCLUIDA --> [*]
```

Quando o motorista cancela, todas as reservas daquela viagem caem e os passageiros recebem e-mail. Uma **reserva** nasce `CONFIRMADA` (RN06) e termina `CANCELADA` (pelo passageiro) ou `REMOVIDA` (pelo motorista); nos dois casos a vaga volta a ficar livre na hora, porque as vagas livres são calculadas, não gravadas.

---

## 🛠️ Stack

<table>
  <tbody>
    <tr>
      <td rowspan="3"><strong>Backend</strong></td>
      <td><img src="https://img.shields.io/badge/Kotlin_2.3-7F52FF?style=flat-square&logo=kotlin&logoColor=white"/> <img src="https://img.shields.io/badge/Java_21-ED8B00?style=flat-square&logo=openjdk&logoColor=white"/> <img src="https://img.shields.io/badge/Spring_Boot_4.1-6DB33F?style=flat-square&logo=springboot&logoColor=white"/>: Web MVC, Validation, Actuator</td>
    </tr>
    <tr>
      <td><img src="https://img.shields.io/badge/Spring_Security-6DB33F?style=flat-square&logo=springsecurity&logoColor=white"/> <img src="https://img.shields.io/badge/Spring_Session_JDBC-6DB33F?style=flat-square&logo=spring&logoColor=white"/>: sessão em cookie httpOnly guardada no banco, CSRF</td>
    </tr>
    <tr>
      <td><img src="https://img.shields.io/badge/Gradle_Kotlin_DSL-02303A?style=flat-square&logo=gradle&logoColor=white"/> via <strong>Gradle Wrapper</strong> (<code>./gradlew</code>): ninguém precisa instalar o Gradle</td>
    </tr>
    <tr>
      <td><strong>Dados</strong></td>
      <td><img src="https://img.shields.io/badge/PostgreSQL_17-4169E1?style=flat-square&logo=postgresql&logoColor=white"/> <img src="https://img.shields.io/badge/Spring_Data_JPA-6DB33F?style=flat-square&logo=hibernate&logoColor=white"/> <img src="https://img.shields.io/badge/Flyway-CC0200?style=flat-square&logo=flyway&logoColor=white"/>: migrations em SQL, <code>ddl-auto=validate</code></td>
    </tr>
    <tr>
      <td rowspan="2"><strong>Frontend</strong></td>
      <td><img src="https://img.shields.io/badge/Vue_3.5-4FC08D?style=flat-square&logo=vuedotjs&logoColor=white"/> <img src="https://img.shields.io/badge/TypeScript_6-3178C6?style=flat-square&logo=typescript&logoColor=white"/> <img src="https://img.shields.io/badge/Vue_Router_5-4FC08D?style=flat-square&logo=vuedotjs&logoColor=white"/> <img src="https://img.shields.io/badge/Pinia_4-FFD859?style=flat-square&logo=pinia&logoColor=black"/>: SPA com <code>&lt;script setup lang="ts"&gt;</code></td>
    </tr>
    <tr>
      <td><img src="https://img.shields.io/badge/Vite_8-646CFF?style=flat-square&logo=vite&logoColor=white"/> <img src="https://img.shields.io/badge/Tailwind_CSS_4-06B6D4?style=flat-square&logo=tailwindcss&logoColor=white"/>: recarga instantânea e layout mobile-first</td>
    </tr>
    <tr>
      <td><strong>Integrações</strong></td>
      <td><img src="https://img.shields.io/badge/Resend-000000?style=flat-square&logo=resend&logoColor=white"/> e-mail transacional · <img src="https://img.shields.io/badge/IBGE-localidades-00A859?style=flat-square"/> cidades · <img src="https://img.shields.io/badge/ShedLock-555555?style=flat-square"/> trava do agendador</td>
    </tr>
    <tr>
      <td><strong>Qualidade</strong></td>
      <td><img src="https://img.shields.io/badge/JUnit_5-25A162?style=flat-square&logo=junit5&logoColor=white"/> <img src="https://img.shields.io/badge/Testcontainers-291A3F?style=flat-square&logo=docker&logoColor=white"/> <img src="https://img.shields.io/badge/ktlint-7F52FF?style=flat-square&logo=kotlin&logoColor=white"/> <img src="https://img.shields.io/badge/Vitest_4-6E9F18?style=flat-square&logo=vitest&logoColor=white"/> <img src="https://img.shields.io/badge/ESLint-4B32C3?style=flat-square&logo=eslint&logoColor=white"/> <img src="https://img.shields.io/badge/Oxlint-2E3440?style=flat-square"/> <img src="https://img.shields.io/badge/Prettier-F7B93E?style=flat-square&logo=prettier&logoColor=black"/></td>
    </tr>
    <tr>
      <td><strong>Deploy</strong></td>
      <td><img src="https://img.shields.io/badge/Docker-2496ED?style=flat-square&logo=docker&logoColor=white"/> imagem única (front + API) · <img src="https://img.shields.io/badge/Coolify-6B16ED?style=flat-square&logo=coolify&logoColor=white"/> <img src="https://img.shields.io/badge/Hetzner-D50C2D?style=flat-square&logo=hetzner&logoColor=white"/> produção · <img src="https://img.shields.io/badge/GitHub_Actions-2088FF?style=flat-square&logo=githubactions&logoColor=white"/> CI em todo PR e deploy depois dos testes</td>
    </tr>
  </tbody>
</table>

### Por que Spring Boot, e não algo mais leve

O MVP precisa, em 9 semanas, de **autenticação com sessão e CSRF, confirmação de e-mail, envio de e-mail com novas tentativas, um job agendado sem execução dupla e migrations**. No Spring, cada um desses é uma dependência e uma configuração; num framework mínimo, cada um vira uma semana de código próprio e mais uma coisa para errar. Kotlin entra pela concisão (data classes nos DTOs, null safety no lugar de `Optional`) e porque roda na JVM, que já é familiar. O porquê completo e o que foi descartado estão no [ADR 0001](docs/adr/0001-escolha-da-stack.md).

---

## 🚀 Rodando localmente

> [!NOTE]
> **O que já dá para ver:** a página inicial em `http://localhost:5173` e o health check da API. As funcionalidades chegam semana a semana, a partir do cadastro e login ([#2]).

### 1. Pré-requisitos

| Requisito | Versão | Como conferir |
|---|---|---|
| **JDK** | 21 | `java -version` |
| **Node.js** | 24 LTS (ou 22.18+, ver [problemas comuns](#6-problemas-comuns)) | `node -v` |
| **Docker** | com Docker Compose | `docker compose version` |
| **Git** | recente | `git --version` |

**Não precisa instalar o Gradle**: o `backend/` traz o **Gradle Wrapper** (`./gradlew`), que baixa a versão certa na primeira execução.

### 2. Clonar e subir o banco

```bash
git clone https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra.git
cd de-volta-a-minha-terra
docker compose up -d --wait        # Postgres 17 em localhost:5434
```

### 3. Variáveis de ambiente

Nada é obrigatório em desenvolvimento: o `application.yml` já aponta para o banco do `docker compose`. Para usar outro banco, veja `backend/.env.example` e exporte as variáveis:

```bash
# ── Banco ──────────────────────────────────────────────────────────────
# Padrão: o Postgres do docker compose. Em produção, vêm do deploy/.env.
DATABASE_URL=jdbc:postgresql://localhost:5434/devolta
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=devolta
```

### 4. Desenvolvendo: dois terminais

```bash
# Terminal 1 · API em http://localhost:8080
cd backend && ./gradlew bootRun

# Terminal 2 · front em http://localhost:5173 (abra este no navegador)
cd frontend && npm install && npm run dev
```

O front chama sempre `/api/...`: no desenvolvimento, o Vite repassa para a API na porta 8080; em produção, front e API saem do mesmo servidor. **Nunca escreva a URL da API no código do front.**

### 5. Como saber que subiu

```bash
curl http://localhost:8080/actuator/health
# {"groups":["liveness","readiness"],"status":"UP"}

curl -i http://localhost:5173/api/viagens
# HTTP/1.1 401  ← esperado: passou pelo proxy do Vite e a API exigiu login
```

### 6. Problemas comuns

| Sintoma | Causa | Solução |
|---|---|---|
| `Bind for 0.0.0.0:5434 failed: port is already allocated` | Outro container usa a 5434 | `docker ps` para achar e parar; ou troque a porta no `docker-compose.yml` **e** no `application.yml` |
| `Connection to localhost:5434 refused` ao subir a API | O banco não está rodando | `docker compose up -d --wait` |
| `password authentication failed for user "postgres"` | A API achou **outro** Postgres (de outro projeto) | Confira se `DATABASE_URL` aponta para a porta **5434** |
| `npm error Cannot read properties of null (reading 'edgesOut')` | Bug do npm 10 (Node 22) ao resolver as dependências deste projeto | Use o Node 24, ou instale com `npx npm@11 install` |
| Testes do backend falham com `Could not find a valid Docker environment` | O Testcontainers precisa do Docker para subir o Postgres dos testes | Inicie o Docker e rode de novo |
| `Unsupported class file major version` · erro de toolchain | Java diferente do 21 | `java -version`; aponte o `JAVA_HOME` para um JDK 21 |
| `401` em toda rota da API | Esperado até o login existir ([#2]): só o health check é público | — |
| A primeira execução do `./gradlew` demora | O wrapper está baixando o Gradle e as dependências | Só na primeira vez |

### 7. Comandos

| Onde | Comando | O que faz |
|---|---|---|
| raiz | `docker compose up -d --wait` · `docker compose down` | Sobe · para o Postgres local |
| `backend/` | `./gradlew bootRun` | Sobe a API na porta 8080 |
| `backend/` | `./gradlew build` | ktlint + compilação + testes (com Postgres real via Testcontainers) |
| `backend/` | `./gradlew ktlintFormat` | Corrige a formatação do Kotlin |
| `frontend/` | `npm run dev` | Front em desenvolvimento, com recarga instantânea |
| `frontend/` | `npx vitest run` | Testes do front |
| `frontend/` | `npm run lint:check` · `npm run format:check` · `npm run type-check` | Exatamente o que o CI roda |
| `frontend/` | `npm run lint` · `npm run format` | Corrigem lint e formatação |
| `frontend/` | `npm run build` | Checagem de tipos + build de produção em `dist/` |
| raiz | `docker build -t devolta .` | Imagem única de produção (front + API) |

### 8. Publicando

Uma imagem Docker só leva o front e a API ([ADR 0005](docs/adr/0005-imagem-unica-sem-vercel.md)): o Spring Boot serve o build do Vue, então não há proxy nem plataforma específica.

**Produção roda no Coolify, num VPS da Hetzner** ([ADR 0006](docs/adr/0006-producao-no-coolify-da-hetzner.md)). Ninguém publica à mão: todo push na `main` com o CI verde dispara o job `deploy`, que pede o deploy ao Coolify, espera o desfecho e confere que produção responde com o commit do push:

```bash
curl https://SEU-DOMINIO/actuator/health   # {"status":"UP"}
curl https://SEU-DOMINIO/actuator/info     # {"commit":"<sha no ar>"}
```

A configuração do painel, as variáveis e a migração dos dados estão em [`deploy/README.md`](deploy/README.md). Fora do Coolify, a mesma imagem sobe em qualquer servidor com Docker pelo [`deploy/compose.yml`](deploy/compose.yml) (app + Postgres + Caddy), como nos planos B da [AWS](deploy/aws.md) e da [Oracle](deploy/oracle.md).

---

## 🧪 Testes

A maior parte do esforço fica nos **testes de integração do backend contra um PostgreSQL real** (Testcontainers), porque as regras que mais podem errar dependem do banco: a trava da última vaga, a geração idempotente das recorrentes, as restrições únicas. No front, testes das funções com regra de apresentação e dos componentes com lógica. **O teste entra no mesmo PR da regra, não no fim.**

**O CI roda tudo sozinho em todo PR** ([GitHub Actions](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/actions/workflows/ci.yml)): ktlint, testes e build do backend; Oxlint, ESLint, Prettier, tipos, testes e build do frontend. **Sem os dois verdes, o merge fica bloqueado.** Os jobs rodam no runner próprio, numa máquina da equipe, quando a variável `RUNNER=self-hosted` está definida no repositório; sem ela, nas máquinas do GitHub.

O roteiro, o cronograma e as métricas para validar o fluxo principal com usuários estão no [cronograma de testes do MVP](docs/cronograma-testes-mvp.md).

**Já existem:**

| Teste | O que garante |
|---|---|
| `BackendApplicationTests` | A aplicação sobe com Postgres 17 real, Flyway e JPA em `validate` |
| `SegurancaConfigTest` | O health check é público · rota protegida sem sessão devolve `401` sem redirecionar |
| `moeda.test.ts` 🖥️ | Centavos viram reais no formato brasileiro · valor que não é inteiro é recusado |

**Previstos:**

| Alvo | O que vai ser testado |
|---|---|
| **Reserva** | Reservar N vagas · reservar mais do que há · **duas reservas simultâneas da última vaga** (só uma passa) |
| **Recorrência** | O job gera 4 semanas · rodar duas vezes não duplica · conversão correta do horário de Brasília · cancelar uma ocorrência não afeta as outras |
| **Autorização** | Cada rota de dono e de participante nega acesso a quem não é · WhatsApp e Pix nunca aparecem em rota pública |
| **Sessão** | Bloqueio após 5 senhas erradas · logout encerra a sessão · excluir a conta encerra todas as sessões |
| **Divisão de custos** | Fórmula com e sem pedágio · aviso quando o valor passa do custo |
| **E-mails** | E-mail entra na saída na mesma transação · falha do SMTP gera nova tentativa · nenhum log com o endereço |
| **Telas** 🖥️ | Formulários validam antes de enviar · erros da API viram mensagem legível · layout sem rolagem lateral em 320px |

---

## 📏 Convenções de código

As convenções completas, com exemplos, estão na **seção 11 do [documento de requisitos](docs/requisitos.md)**. O resumo:

| Regra | Detalhe |
|---|---|
| 🇧🇷 **Domínio em português** | Termos do negócio em português sem acento, conforme o glossário: `viagem`, `reserva`, `precoCentavos`. Termos técnicos consagrados ficam em inglês (`id`, `props`, `handler`) |
| 🔤 **Nomes** | `camelCase` para variáveis e funções (funções começam com verbo: `criarViagem()`) · `PascalCase` para tipos e componentes · `UPPER_SNAKE_CASE` para constantes · booleanos com `esta`/`tem`/`pode` |
| 📄 **Arquivos** | Kotlin: arquivo com o nome da classe (`ViagemService.kt`), pacotes por funcionalidade · Vue: componentes em `PascalCase.vue`, composables `useViagens.ts`, demais em kebab-case |
| 🗄️ **Banco** | Tabelas no plural em snake_case · FK `<entidade>_id` · índices `idx_…` · únicos `uq_…` · `criado_em`/`atualizado_em` em toda tabela |
| 🧬 **Migrations** | `V001__criar_tabela_cidades.sql`: verbo + objeto, uma mudança por arquivo, **nunca editar uma aplicada** |
| 💰 **Dinheiro** | Sempre inteiro em centavos. Nada de `Double` ou `number` fracionado para valor monetário |
| 🛡️ **Tipos** | TypeScript sem `any`; Kotlin sem `!!` fora de teste |
| 🔐 **Dados pessoais** | Nunca em log, URL ou mensagem de erro |

---

## 🌳 Fluxo de Git

### Os ramos

| Ramo | Papel | Regra |
|---|---|---|
| `main` | Releases estáveis | **Protegida.** Só recebe PR vindo da `develop`, com tag `vX.Y.Z` |
| `develop` | Integração (ramo padrão) | **Protegida.** Todo trabalho parte daqui e volta por PR com o CI verde |
| `feature/<req>-<descricao>` | Funcionalidade nova | A partir da `develop`: `feature/rf07-reservar-vaga-com-confirmacao-automatica` |
| `fix/<descricao>` | Correção | A partir da `develop`: `fix/reserva-duplicada` |

### Commits

`tipo(escopo): descrição`, no infinitivo, em minúsculas, sem ponto final e com o requisito quando houver. Tipos: `feat`, `fix`, `refactor`, `style`, `docs`, `test`, `chore`.

```text
feat(viagem): anunciar viagem única (RF03)
fix(reserva): impedir reserva da última vaga em dobro (RF07)
```

### 🚫 Nunca faça

- ❌ **Commit ou push direto na `main` ou na `develop`.** O GitHub recusa de qualquer jeito (`GH013: Repository rule violations found`).
- ❌ **`git push --force`** na `main` ou na `develop`. No próprio ramo, só `--force-with-lease`.
- ❌ **Commitar `.env`, senha, token ou chave.** Segredo que entrou no Git é segredo público.
- ❌ **Editar uma migration que já foi aplicada.**
- ❌ **Mesclar com o CI vermelho.**
- ❌ **Misturar refatoração e funcionalidade no mesmo PR.**

### 📋 Colinha: uma tarefa do board, do começo ao fim

```bash
git switch develop && git pull                              # 1. atualiza a develop
git switch -c feature/rf03-anunciar-viagem-unica            # 2. ramo da issue
git add . && git commit -m "feat(viagem): anunciar viagem única (RF03)"
git push -u origin feature/rf03-anunciar-viagem-unica       # 3. envia
gh pr create --base develop --body "Closes #8"              # 4. PR → 👀 Em revisão
# 5. CI verde + revisão do diff → "Squash and merge" → 🧪 Em teste no celular
git switch develop && git pull                              # 6. volta e atualiza
```

---

## 🗓️ Cronograma

Semanas de 7 dias, iguais às do [board][board]. O software anda junto com a pesquisa: o fluxo principal fica pronto a tempo de ser **testado com usuários antes da Entrega 4**.

| Semana | Período | Software | Negócio e pesquisa | Marco |
|---|---|---|---|---|
| 🔄 1 | 29/09 – 05/10 | Estrutura ✅, deploy, cidades do IBGE, cadastro e login | Entrega 1, grupo formalizado | **E1 · 29/09** |
| ⬜ 2 | 06/10 – 12/10 | Perfil, anunciar viagem | Roteiro, **10 entrevistas**, concorrentes | |
| ⬜ 3 | 13/10 – 19/10 | Busca e detalhes | Síntese, personas, decisão, revisão dos requisitos | **E2 · 13/10** |
| ⬜ 4 | 20/10 – 26/10 | Reserva e contato após a reserva | Proposta de valor, BMC, PBMC, wireframes, escopo do MVP | **E3 · 27/10** |
| ⬜ 5 | 27/10 – 02/11 | Acabamento mobile, Lighthouse | Plano de testes do MVP | |
| ⬜ 6 | 03/11 – 09/11 | Correções dos testes | **Testes do MVP com ≥ 5 pessoas**, documento da E4 | **E4 · 10/11** |
| ⬜ 7 | 10/11 – 16/11 | Viagem recorrente, verificação universitária, e-mails | Viabilidade, formalização simulada, marca | |
| ⬜ 8 | 17/11 – 23/11 | Cancelamento, notificações, calculadora, Minha rota, LGPD | LGPD, simulação financeira | |
| ⬜ 9 | 24/11 – 01/12 | Release `v1.0.0` | Relatório final, slides e vídeo | **E5 · 01/12** |

**Se o prazo apertar**, a ordem de corte já está decidida: primeiro sai a Minha rota (RF10); depois a calculadora vira um valor digitado com o aviso de lucro (RF11). A viagem recorrente (RF04) depende do resultado das entrevistas sobre o risco legal.

**Depois do trabalho:** vaga cativa em viagem recorrente (RF14), pedido de carona (RF15), avaliações (RF16), chat interno (RF17) e notificações push.

---|---|---|---|
| 🔄 1 | 29/09 – 05/10 | Estrutura do projeto ✅, deploy, cidades do IBGE, cadastro e login | Login funcionando em produção |
| ⬜ 2 | 06/10 – 12/10 | Perfil, saída de e-mails, verificação universitária | E-mail institucional confirmado em produção |
| ⬜ 3 | 13/10 – 19/10 | Anunciar viagem única, calculadora de divisão | Viagem anunciada com valor sugerido |
| ⬜ 4 | 20/10 – 26/10 | Busca com filtro por faculdade, detalhes | **Revisão de escopo** |
| ⬜ 5 | 27/10 – 02/11 | Reserva com trava da última vaga, valor + Pix + WhatsApp | Primeira reserva ponta a ponta |
| ⬜ 6 | 03/11 – 09/11 | Viagem recorrente + job das 4 semanas | "Toda sexta 17h" gerando ocorrências sozinha |
| ⬜ 7 | 10/11 – 16/11 | Minhas viagens e reservas, cancelamento, e-mails dos eventos | Cancelamento avisa a outra parte em < 5 min |
| ⬜ 8 | 17/11 – 23/11 | Minha rota, LGPD e exclusão de conta, Lighthouse ≥ 80 | Checklist de não funcionais verde |
| ⬜ 9 | 24/11 – 01/12 | Teste de usabilidade com 5 estudantes, correções, `v1.0.0` | **Entrega do MVP** |

**Se o prazo apertar**, a ordem de corte já está decidida: primeiro sai a Minha rota (RF10); depois a calculadora vira um valor digitado com o aviso de lucro (RF11).

**Depois do MVP:** vaga cativa em viagem recorrente (RF14), pedido de carona (RF15), avaliações (RF16), chat interno (RF17) e notificações push.

---

## 👥 Equipe

> [!TIP]
> **As tarefas estão no [board do projeto][board]**, por semana, por entrega e por integrante. Todo trabalho começa como uma issue, vira um ramo ou um documento e só fecha com a evidência registrada. A divisão abaixo é o ponto de partida combinado. **Carlos e Gabriel fazem as 10 entrevistas** da Entrega 2 (5 cada; o ideal é 5 com quem dá carona e 5 com quem vai), e cada integrante faz **1 teste do MVP** da Entrega 4.

| Integrante | GitHub | Frente principal |
|---|---|---|
| Mateus Vitor Ferreira | [@mateus-vitor-ferreira-dev](https://github.com/mateus-vitor-ferreira-dev) | 💻 Software (API, front, deploy) · escopo do MVP · LGPD |
| Thales Maia Mendonca Negrao | [@Thalesbjp](https://github.com/Thalesbjp) | 🔎 Síntese das entrevistas e personas · wireframes · marca e propriedade intelectual · formalização simulada |
| Carlos Eduardo Oliveira Ferreira Santos | [@carlosofs](https://github.com/carlosofs) | 🎙️ Entrevistas (5) · roteiro e recrutamento · planos de desenvolvimento e validação |
| Gabriel Luis Moreira Cantanhede | [@gabrlcant](https://github.com/gabrlcant) | 🎙️ Entrevistas (5) · 📊 proposta de valor e Business Model Canvas · viabilidade e simulação financeira |
| Maike Gabriel Rosa | [@oMaike](https://github.com/oMaike) | 📝 Concorrentes · documentos das entregas 2 e 3 · Personal BMC · relatório final |

---

<div align="center">
<sub><strong>De volta à minha terra</strong> · Empreendedorismo em Sistemas de Informação · UFLA · 2026 · Mateus, Thales, Carlos, Gabriel e Maike · <a href="docs/requisitos.md">requisitos</a> · <a href="docs/arquitetura.md">arquitetura</a> · <a href="https://github.com/users/mateus-vitor-ferreira-dev/projects/6">board</a></sub>
</div>

[board]: https://github.com/users/mateus-vitor-ferreira-dev/projects/6
[#2]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/2
[#3]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/3
[#4]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/4
[#5]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/5
[#6]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/6
[#7]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/7
[#8]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/8
[#9]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/9
[#10]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/10
[#11]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/11
[#13]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/13
[#14]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/14
[#15]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/15
[#16]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/16
[#17]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/17
[#18]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/18
[#19]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/19
[#20]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/20
[#21]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/21
[#23]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/23
[#24]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/24
[#25]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/25
[#26]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/26
