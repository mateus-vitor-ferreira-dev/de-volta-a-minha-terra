---
tipo: arquitetura
projeto: De volta à minha terra
status: planejamento
stack: Kotlin + Spring Boot 4.1 + Vue 3.5 + PostgreSQL
gerado_em: 2026-09-29
data: 2026-09-29
requisitos: "[[02-PROJETOS/de-volta-a-minha-terra/requisitos/requisitos]]"
tags: [projetos, arquitetura]
---

# Arquitetura — De volta à minha terra

## 1. Resumo executivo

**De volta à minha terra** é uma plataforma web de caronas intermunicipais para estudantes universitários que moram longe da cidade natal. O motorista anuncia uma viagem única ou recorrente (ex.: toda sexta às 17h de Lavras para Perdões) com vagas e valor de divisão de custos; o passageiro encontra a viagem, reserva a vaga na hora e paga direto ao motorista via Pix, fora da plataforma.

O MVP valida a hipótese de que **viagens recorrentes com preço transparente, entre pessoas da mesma faculdade, resolvem a volta para casa melhor do que os grupos de WhatsApp de hoje**. O prazo é **01/12/2026** (9 semanas) e o escopo são os 13 RFs MUST do documento de requisitos.

A arquitetura é deliberadamente simples: **uma API Kotlin/Spring Boot, uma SPA Vue e um PostgreSQL**, num único repositório. Não há microsserviços, fila externa nem cache distribuído — nada disso é exigido pelos RNFs do MVP (RNF05: p95 < 500 ms; RNF06: 99% de uptime) e cada peça a mais custaria semanas que o prazo não tem.

## 2. Stack

| Camada | Tecnologia (versão) | Por quê | Descartado |
|---|---|---|---|
| Frontend | Vue 3.5 + Vite 8 + TypeScript 6 | SPA leve, curva suave, tipagem ponta a ponta; stack nova no portfólio | Nuxt (SSR desnecessário: não há SEO no MVP), React (já está no portfólio) |
| Roteamento e estado | Vue Router 5 + Pinia 4 | Padrão oficial do ecossistema Vue | Vuex (legado) |
| Estilo | Tailwind CSS 4 (`@tailwindcss/vite`) | Mobile-first rápido de construir (RNF03) | Vuetify/Quasar (pesados, visual genérico) |
| Backend | Kotlin 2.3 + Spring Boot 4.1 (Web MVC) em Java 21 | Segurança, e-mail, agendamento e sessão prontos; aproveita sua base Java | Ktor (menos baterias incluídas), WebFlux (reatividade sem ganho aqui) |
| Persistência | Spring Data JPA (Hibernate) | Produtividade no CRUD; SQL nativo onde a regra exige | jOOQ/Exposed (ótimos, mais uma coisa nova para aprender no prazo) |
| Banco | PostgreSQL 17 | `timestamptz`, transações e `SELECT ... FOR UPDATE` para a última vaga (RF07); `pg_trgm` para buscar cidades | MySQL (menos recursos para busca textual) |
| Migrations | Flyway (`V001__criar_tabela_...sql`) | SQL explícito e versionado; `ddl-auto=validate` | Liquibase (XML/YAML verboso) |
| Autenticação | Spring Security + Spring Session JDBC (cookie httpOnly) + CSRF | Logout e bloqueio reais (sessão apagada no servidor), sem refresh token; RNF02 | JWT (revogação e rotação de refresh token sem ganho para uma SPA na mesma origem) |
| E-mail | Spring Mail via SMTP da **Resend** + tabela de saída (`emails_pendentes`) | Plano gratuito (3 mil/mês), SPF/DKIM simples; a tabela garante reenvio (RF13) | Gmail SMTP (limites e entregabilidade), SES (configuração demorada) |
| Tarefas agendadas | `@Scheduled` + ShedLock (JDBC) | Gera ocorrências recorrentes (RF04) e envia e-mails; ShedLock evita execução dupla | Quartz (mais complexo que o necessário) |
| Testes | JUnit 5 + MockK + Testcontainers (backend); Vitest 4 + Vue Test Utils (front) | Testes de integração contra Postgres real | H2 em memória (esconde diferenças de SQL) |
| Qualidade | ktlint; ESLint + Oxlint + Prettier | Padrão travado no CI | detekt (entra quando suportar Kotlin 2.3) |
| CI/CD | GitHub Actions | Jobs separados para `backend/` e `frontend/` | — |
| Hospedagem | Imagem Docker única (Spring Boot serve a SPA) + Postgres, no Coolify de um VPS da Hetzner ([ADR 0005](adr/0005-imagem-unica-sem-vercel.md), [ADR 0006](adr/0006-producao-no-coolify-da-hetzner.md)); roda também em qualquer host com Docker | Mesma origem sem proxy de terceiros; trocar de host não muda código | Vercel + Railway (custo e dependência das duas plataformas) |
| Monitoramento | Spring Boot Actuator (`/actuator/health`) + Sentry (plano gratuito) | Health check do contêiner e erros agrupados | Prometheus/Grafana (excessivo no MVP) |

## 3. Visão da arquitetura

```mermaid
flowchart LR
  U["Estudante no celular"] -->|"HTTPS"| C["Coolify (Traefik)"]
  C --> A["Imagem única<br/>Spring Boot: SPA Vue + /api"]
  A --> DB[("PostgreSQL")]
  A -->|"SMTP"| R["Resend<br/>e-mails"]
  S["Agendador<br/>Scheduled + ShedLock"] --> A
```

| Decisão | Motivo | Consequência |
|---|---|---|
| Front e API na mesma origem (Spring Boot serve o build do Vue, ADR 0005) | Cookie de sessão first-party, sem CORS | O front sempre chama caminhos relativos (`/api/...`) |
| Sessão no banco em vez de JWT | Logout, bloqueio após 5 tentativas (RNF02) e exclusão de conta encerram a sessão na hora | Uma consulta a mais por requisição, irrelevante nesse volume |
| Vagas livres **calculadas**, nunca gravadas | Evita contador dessincronizado | Reserva em transação com `SELECT ... FOR UPDATE` na viagem (RF07) |
| Viagem recorrente gera linhas em `viagens` | Busca, reserva e cancelamento funcionam igual para única e recorrente | Job diário mantém 4 semanas à frente (RN04), idempotente por restrição única |
| E-mail via tabela de saída | Enviar e-mail dentro da transação acopla falha de SMTP à reserva | E-mail sai em até 1 minuto, com novas tentativas (RF13: até 5 min) |
| Cidades do IBGE carregadas por migration | São dados públicos de referência, necessários em todos os ambientes | Exceção à regra de seeds registrada no ADR 0003 |

## 4. Estrutura do repositório

```text
de-volta-a-minha-terra/
├── .github/
│   ├── workflows/ci.yml              # lint + testes + build de backend/ e frontend/
│   └── pull_request_template.md      # checklist da definição de pronto
├── docs/
│   ├── requisitos.md                 # cópia do documento de requisitos
│   ├── arquitetura.md                # este documento
│   └── adr/                          # decisões de arquitetura (0001-stack, 0002-sessao, 0003-cidades, 0005-imagem-unica)
├── backend/                          # API Kotlin + Spring Boot
│   ├── build.gradle.kts
│   └── src/
│       ├── main/kotlin/br/com/devoltaaminhaterra/
│       │   ├── BackendApplication.kt
│       │   ├── compartilhado/        # config de segurança, erros, e-mail (saída), relógio
│       │   ├── usuario/              # cadastro, perfil, exclusão de conta (RF01, RF02, RNF01)
│       │   ├── sessao/               # login, logout, bloqueio por tentativas (RNF02)
│       │   ├── verificacao/          # verificação universitária e selo (RF09)
│       │   ├── cidade/               # busca de cidades (IBGE)
│       │   ├── faculdade/            # faculdades por cidade (e-MEC)
│       │   ├── viagem/               # única, recorrente, busca, detalhes, divisão (RF03-06, RF11)
│       │   ├── reserva/              # reservar, contato, cancelar, remover (RF07, RF08, RF12)
│       │   └── rota/                 # Minha rota (RF10)
│       ├── main/resources/
│       │   ├── application.yml       # perfis local / test / prod
│       │   ├── db/migration/         # V001__criar_tabela_cidades.sql ...
│       │   └── templates/email/      # modelos HTML dos e-mails (RF13)
│       └── test/kotlin/...           # espelha os pacotes de main
└── frontend/                         # SPA Vue 3
    ├── vite.config.ts                # proxy /api -> localhost:8080 no desenvolvimento
    └── src/
        ├── main.ts
        ├── App.vue
        ├── router/index.ts
        ├── lib/
        │   ├── api.ts                # fetch com CSRF e tratamento de erro
        │   └── utils/                # moeda.ts (centavos), telefone.ts, data.ts
        ├── components/ui/            # botões, campos, cartões genéricos
        └── features/
            ├── autenticacao/         # cadastro e login
            ├── perfil/               # perfil, Pix, WhatsApp, exclusão de conta
            ├── verificacao/          # e-mail institucional e selo
            ├── viagens/              # anunciar, buscar, detalhes, calculadora
            ├── reservas/             # reservar, minhas reservas
            └── minha-rota/           # página inicial com a rota do usuário
```

Cada pasta de funcionalidade no front segue o mesmo formato: `paginas/` (rotas), `componentes/`, `composables/` (`useViagens.ts`) e `api.ts` (chamadas daquela funcionalidade).

## 5. Modelo de dados

| Tabela | Papel | Relacionamentos |
|---|---|---|
| `cidades` | municípios do IBGE | origem/destino de viagens; cidade natal e de estudo do usuário |
| `usuarios` | conta, perfil, Pix, WhatsApp, rota | 1:N `viagens` (motorista), 1:N `reservas` (passageiro), 1:1 `verificacoes_universitarias` |
| `faculdades` | instituições de ensino superior do e-MEC (ADR 0004) | N:1 `cidades` (sede) |
| `faculdades_cidades` | cidades onde cada faculdade tem curso presencial, com a quantidade de cursos | N:1 `faculdades`, N:1 `cidades` |
| `dominios_institucionais` | domínios aceitos na verificação (ex.: `ufla.br`) | referenciado pela verificação |
| `verificacoes_universitarias` | e-mail institucional, faculdade, curso, token | N:1 `usuarios` (única por usuário) |
| `viagens_recorrentes` | regra semanal (dia, horário, vagas, preço) | 1:N `viagens` geradas |
| `viagens` | viagem única ou ocorrência | N:1 motorista, N:1 recorrente (opcional), 1:N `reservas` |
| `reservas` | vagas de um passageiro numa viagem | N:1 `viagens`, N:1 passageiro |
| `emails_pendentes` | saída de e-mails com novas tentativas | — |
| `spring_session*`, `shedlock` | infraestrutura (sessões e trava do agendador) | — |

> `dominios_institucionais` e `emails_pendentes` são termos novos: entram no glossário (seção 11.2 dos requisitos) antes do código.

```sql
-- V002__criar_tabela_usuarios.sql
create table usuarios (
    id                     bigint generated always as identity primary key,
    nome                   varchar(120) not null,
    email                  varchar(254) not null,
    senha_hash             varchar(100) not null,
    whatsapp               varchar(20),
    foto_url               text,
    chave_pix              varchar(140),
    consumo_km_por_litro   numeric(4,1),
    cidade_natal_id        bigint references cidades(id),
    cidade_estudo_id       bigint references cidades(id),
    tentativas_login_falhas smallint not null default 0,
    bloqueado_ate          timestamptz,
    termos_aceitos_em      timestamptz not null,               -- RNF01
    criado_em              timestamptz not null default now(),
    atualizado_em          timestamptz not null default now(),
    removido_em            timestamptz                          -- exclusão de conta (anonimização)
);
create unique index uq_usuarios_email on usuarios (lower(email)) where removido_em is null;

-- V008__adicionar_curso_em_usuarios.sql (RF02: escolha por afinidade, Entrega 2)
alter table usuarios add column curso varchar(120);

-- V009__criar_tabela_viagens.sql (RF03)
create table viagens (
    id                     bigint generated always as identity primary key,
    motorista_id           bigint      not null references usuarios(id),
    origem_cidade_id       bigint      not null references cidades(id),
    destino_cidade_id      bigint      not null references cidades(id),
    partida_em             timestamptz not null,                  -- UTC; a tela mostra no horário de Brasília
    vagas_total            smallint    not null check (vagas_total between 1 and 6),
    tem_divisao_de_custos  boolean     not null,
    preco_centavos         integer     not null default 0 check (preco_centavos >= 0), -- por passageiro
    status                 varchar(20) not null default 'PUBLICADA'
                           check (status in ('PUBLICADA', 'CANCELADA', 'CONCLUIDA')),
    criado_em              timestamptz not null default now(),
    atualizado_em          timestamptz not null default now(),
    ponto_de_encontro      varchar(200),                          -- V011; obrigatório na API, nulo só nas viagens antigas
    check (origem_cidade_id <> destino_cidade_id),
    -- RN02: com divisão de custos há valor; sem ela, a carona é gratuita (0)
    check ((tem_divisao_de_custos and preco_centavos > 0) or (not tem_divisao_de_custos and preco_centavos = 0))
);
-- busca (RF05) e Minha rota (RF10)
create index idx_viagens_origem_destino_partida
    on viagens (origem_cidade_id, destino_cidade_id, partida_em) where status = 'PUBLICADA';
create index idx_viagens_motorista_id on viagens (motorista_id);

-- Viagem recorrente (RF04, depois do MVP): numa migration própria, cria viagens_recorrentes
-- (motorista, origem, destino, dia da semana, frequência semanal ou quinzenal, horário de Brasília,
-- vagas, divisão de custos, preço, encerrada_em) e acrescenta em viagens a coluna
-- viagem_recorrente_id com o índice único (viagem_recorrente_id, partida_em), que deixa o job
-- rodar N vezes sem duplicar ocorrências (RN04).

-- Reservas (RF07): `V010__criar_tabela_reservas.sql`
create table reservas (
    id             bigint generated always as identity primary key,
    viagem_id      bigint   not null references viagens(id),
    passageiro_id  bigint   not null references usuarios(id),
    vagas          smallint not null check (vagas between 1 and 6),
    status         varchar(20) not null default 'CONFIRMADA'
                   check (status in ('CONFIRMADA', 'CANCELADA', 'REMOVIDA')),     -- RN06
    criado_em      timestamptz not null default now(),
    atualizado_em  timestamptz not null default now()
);
-- um passageiro tem no máximo uma reserva ativa por viagem
create unique index uq_reservas_viagem_id_passageiro_id
    on reservas (viagem_id, passageiro_id) where status = 'CONFIRMADA';
create index idx_reservas_viagem_id on reservas (viagem_id) where status = 'CONFIRMADA';
create index idx_reservas_passageiro_id on reservas (passageiro_id);
```

**Reserva sem overbooking (RF07, RN05)** — dentro de uma transação:

```sql
select ... from viagens v where v.id = :viagemId for update of v;   -- trava a viagem
select v.vagas_total - coalesce(sum das CONFIRMADA, 0) ...;            -- VagasLivres.SQL, em consulta à parte
-- se vagas_total - ocupadas >= :vagas -> insert em reservas; senão 409 "Não há vagas suficientes"
```

Duas pessoas disputando a última vaga ficam em fila no `for update`: a segunda lê o total já atualizado e recebe 409. A contagem vem numa consulta separada porque, em `read committed`, uma subconsulta no próprio `select ... for update` enxergaria as reservas de antes da espera. O `ReservaControllerTest` dispara reservas em paralelo contra o Postgres e falha se a trava sair.

**Ordem das migrations:** `V001__criar_tabela_cidades` · `V002__criar_tabela_usuarios` · `V003__criar_tabelas_spring_session` · `V004__carregar_cidades_ibge` · `V005__criar_tabela_faculdades` · `V006__criar_tabela_faculdades_cidades` · `V007__carregar_faculdades_emec` · `V008__adicionar_curso_em_usuarios` · `V009__criar_tabela_viagens` · `V010__criar_tabela_reservas` (já existem). As próximas ficam fora do MVP: saída de e-mails e ShedLock (RF13), viagens recorrentes (RF04) e domínios e verificações universitárias (RF09). O número de cada uma é o próximo livre quando ela for criada.

## 6. API

Todas as rotas ficam sob `/api`, recebem e devolvem JSON em camelCase e usam valores em centavos. "Dono" significa o usuário dono do recurso; "participante", o motorista ou um passageiro com reserva confirmada na viagem.

**Conta e sessão**

| Método | Rota | Acesso | Descrição | Requisitos |
|---|---|---|---|---|
| GET | `/api/csrf` | público | grava o cookie `XSRF-TOKEN` e devolve o token CSRF | RNF02 |
| POST | `/api/usuarios` | público | cadastro com aceite dos termos | RF01, RNF01 |
| POST | `/api/sessoes` | público | login (bloqueia após 5 falhas) | RF01, RNF02 |
| DELETE | `/api/sessoes/atual` | autenticado | logout | RF01 |
| GET | `/api/usuarios/eu` | autenticado | perfil do usuário logado | RF02 |
| PATCH | `/api/usuarios/eu` | autenticado | edita nome, foto, WhatsApp, curso, cidade natal e Pix (campo ausente não muda; `null` apaga) | RF02 |
| DELETE | `/api/usuarios/eu` | autenticado | exclui a conta com a senha: cancela as próximas viagens e reservas, anonimiza os dados e encerra todas as sessões | RNF01 |

**Verificação universitária**

| Método | Rota | Acesso | Descrição | Requisitos |
|---|---|---|---|---|
| POST | `/api/verificacoes-universitarias` | autenticado | envia link para o e-mail institucional | RF09, RN03 |
| POST | `/api/verificacoes-universitarias/confirmacao` | público (token) | confirma o token e concede o selo | RF09 |

**Viagens**

| Método | Rota | Acesso | Descrição | Requisitos |
|---|---|---|---|---|
| GET | `/api/cidades?busca=lav` | público | autocompletar de cidades | RF03, RF05 |
| GET | `/api/cidades/distancia?origem=&destino=` | autenticado | distância de estrada estimada, para a calculadora do anúncio | RF03 |
| GET | `/api/faculdades?cidadeId=&busca=` | público | faculdades com curso presencial na cidade | RF05, RF09 |
| GET | `/api/divisao-de-custos?distanciaKm=&consumo=&precoCombustivelCentavos=&pedagiosCentavos=&vagas=` | autenticado | valor sugerido e detalhamento | RF11, RN02 |
| POST | `/api/viagens` | autenticado | anuncia viagem única; com divisão de custos exige chave Pix no perfil (422 `CHAVE_PIX_OBRIGATORIA`) | RF03, RN02, RN04 |
| POST | `/api/viagens-recorrentes` | autenticado | anuncia viagem recorrente e gera 4 semanas | RF04, RN04 |
| DELETE | `/api/viagens-recorrentes/{id}` | dono | encerra a recorrência (ocorrências com reserva continuam) | RF04 |
| GET | `/api/viagens?origem=&destino=&data=` | público | busca por rota e data; sem viagem no dia, traz as de até 2 dias antes e depois | RF05 |
| GET | `/api/viagens/{id}` | público | detalhes, sem WhatsApp nem Pix | RF06, RN07 |
| POST | `/api/viagens/{id}/cancelamento` | dono | cancela a viagem e todas as reservas confirmadas dela; o aviso por e-mail entra com as notificações | RF12, RF13 |
| GET | `/api/minha-rota/viagens` | autenticado | próximas viagens com vaga nos dois sentidos da rota (30 dias, até 5 por sentido), sem as da própria pessoa | RF10 |

**Reservas**

| Método | Rota | Acesso | Descrição | Requisitos |
|---|---|---|---|---|
| POST | `/api/viagens/{id}/reservas` | autenticado | reserva N vagas (confirmação imediata); exige WhatsApp no perfil | RF07, RN05, RN06 |
| GET | `/api/viagens/{id}/reservas/minha` | autenticado | a reserva confirmada de quem está logado nesta viagem (204 se não tem) | RF07 |
| GET | `/api/reservas/{id}` | participante | valor total, Pix e WhatsApp (só com a reserva confirmada) | RF08, RN07 |
| GET | `/api/viagens/{id}/passageiros` | motorista da viagem | passageiros confirmados com WhatsApp | RF08, RN07 |
| POST | `/api/reservas/{id}/cancelamento` | passageiro dono | cancela a reserva; o aviso por e-mail entra com as notificações | RF12, RF13 |
| DELETE | `/api/viagens/{id}/reservas/{reservaId}` | motorista da viagem | remove o passageiro, que não pode reservar a mesma viagem de novo | RF12, RN06 |
| GET | `/api/viagens/minhas` | autenticado | viagens futuras do motorista; os passageiros ficam em `/api/viagens/{id}/passageiros` | RF03, RF12 |
| GET | `/api/usuarios/eu/reservas` | autenticado | reservas do passageiro em viagens futuras, inclusive canceladas e removidas | RF12 |

Erros seguem um formato único (`{ "codigo": "SEM_VAGAS", "mensagem": "Não há vagas suficientes" }`) com status HTTP coerente: 400 validação (com `campos`, o erro de cada campo), 401 sem sessão, 403 sem permissão, 404 inexistente, 409 conflito de estado (ex.: vaga disputada), 422 regra de negócio que o usuário resolve em outro lugar (ex.: falta a chave Pix no perfil), 423 login bloqueado (RNF02). Corpo, cabeçalhos e respostas de cada rota, prontos para o Insomnia e o Postman, ficam em [`rotas-api/`](../rotas-api/).

## 7. Segurança e conformidade

- **Autenticação:** senha com BCrypt (custo 12); sessão em cookie `HttpOnly; Secure; SameSite=Lax`; CSRF por cookie + cabeçalho `X-XSRF-TOKEN` (`CookieCsrfTokenRepository`). Após 5 falhas, a conta fica bloqueada por 15 minutos (RNF02).
- **Autorização por recurso:** toda rota "dono"/"participante" confere o usuário da sessão no serviço, não só no controller — teste de integração para cada caso de acesso negado.
- **Dados pessoais (LGPD, RNF01, RN07):** WhatsApp e Pix só saem no `GET /api/reservas/{id}` (e na resposta da reserva) e no `GET /api/viagens/{id}/passageiros`, para participantes com reserva confirmada. Logs registram apenas IDs (padrão de log sem e-mail, telefone ou Pix). Exclusão de conta anonimiza nome, e-mail, WhatsApp e Pix, preservando reservas para histórico, e apaga as sessões.
- **Validação:** Bean Validation nos DTOs de entrada; o servidor revalida o valor da divisão (aviso de RN02) mesmo que o front já calcule.
- **Limite de requisições:** Bucket4j em login, cadastro e verificação (ex.: 10/min por IP) contra força bruta e abuso de envio de e-mail.
- **Segredos:** apenas em variáveis de ambiente do servidor (aba *Environment Variables* do Coolify, ou `deploy/.env` fora dele) e nos secrets do GitHub; `.env` fora do Git.

## 8. Roadmap do MVP

O projeto é o trabalho prático de Empreendedorismo em SI (UFLA), com cinco entregas: E1 29/09, E2 13/10, E3 27/10, **E4 10/11 (MVP funcional e testado com usuários)** e E5 01/12. O roadmap prioriza o **fluxo principal** — anunciar → buscar → detalhes → reservar → valor, Pix e WhatsApp — para que ele esteja publicado e testado antes da E4.

| Semana | Período | Entregas de software | Marco |
|---|---|---|---|
| 1 | 29/09 – 05/10 | Repositório e CI ✅, deploy (imagem Docker única), V001–V003, cadastro e login (RF01) | Login em produção |
| 2 | 06/10 – 12/10 | Perfil com WhatsApp e Pix (RF02), anunciar viagem única (RF03) | Viagem anunciada em produção |
| 3 | 13/10 – 19/10 | Busca com filtro por faculdade (RF05), detalhes (RF06) | Revisão do escopo com as evidências da E2 |
| 4 | 20/10 – 26/10 | Reservar com trava da última vaga (RF07), valor + Pix + WhatsApp (RF08) | **Fluxo principal completo** |
| 5 | 27/10 – 02/11 | Acabamento mobile, Lighthouse ≥ 80 (RNF03) | Pronto para testes com usuários |
| 6 | 03/11 – 09/11 | Correções a partir dos testes com ≥ 5 pessoas (RNF04) | **E4 · 10/11** |
| 7 | 10/11 – 16/11 | Viagem recorrente + job (RF04), verificação universitária (RF09), saída de e-mails | Recorrência conforme o resultado da validação |
| 8 | 17/11 – 23/11 | Cancelamento (RF12), notificações (RF13), calculadora (RF11), Minha rota (RF10), LGPD (RNF01) | Checklist de não funcionais |
| 9 | 24/11 – 01/12 | Release `v1.0.0` | **E5 · 01/12** |

**Ordem de corte se o prazo apertar:** RF10 (Minha rota) sai primeiro; depois RF11 vira valor digitado com o aviso de RN02. A **viagem recorrente (RF04)** só entra se as entrevistas da E2 mostrarem que o risco legal é aceitável: o DER-MG e decisões judiciais já usaram "rotas repetidas" como critério de transporte irregular.

**Próxima versão (SHOULD):** vaga cativa em viagem recorrente (RF14), pedido de carona (RF15). **Futuro (COULD):** avaliações (RF16), chat interno (RF17), notificações push.

## 9. Infraestrutura e custos

| Serviço | Plano | Custo/mês |
|---|---|---|
| Servidor com Docker (imagem única + PostgreSQL) | Coolify no VPS da Hetzner que já hospeda os outros projetos do Mateus (ADR 0006, `deploy/README.md`) | R$ 0 a mais |
| Resend (e-mails) | Free (3 mil/mês, 100/dia) | R$ 0 |
| Sentry (erros) | Developer (gratuito) | R$ 0 |
| Domínio | Subdomínio de um domínio que já existe, ou `.com.br` no Registro.br (R$ 40/ano) | R$ 0 a ≈ R$ 3,50 |
| **Total** | | **R$ 0** a mais com um subdomínio; ≈ R$ 3,50 com um domínio só do projeto |

Quando deixa de bastar: o limite de **100 e-mails/dia** da Resend é o primeiro teto (cada reserva gera 2 e-mails) — ao passar de ~40 reservas/dia, subir para o plano pago. O consumo do servidor cresce com CPU/memória da JVM: manter a imagem enxuta (JRE 21, `-XX:MaxRAMPercentage=75`).

## 10. Riscos técnicos

| Risco | Impacto | Mitigação |
|---|---|---|
| Kotlin, Spring e Vue são novos para o desenvolvedor | ALTO | Semana 1 entrega uma fatia vertical completa (cadastro → login → deploy) antes de qualquer outra funcionalidade; seguir o padrão do primeiro pacote nos demais |
| Armadilhas de JPA com Kotlin (entidades `final`, lazy loading, `equals`) | MEDIO | Plugins `kotlin-spring`/`kotlin-jpa` já configurados; entidades como `class` (não `data class`); consultas de leitura com projeções/DTO |
| Fuso horário nas viagens recorrentes (horário de Brasília vs UTC) | MEDIO | Gravar `partida_em` em UTC, converter com `ZoneId.of("America/Sao_Paulo")` num único lugar; teste com datas de virada |
| Reserva dupla da última vaga | ALTO | `SELECT ... FOR UPDATE` + teste de concorrência com Testcontainers |
| E-mails caindo em spam | MEDIO | Domínio próprio com SPF/DKIM na Resend desde a semana 2 |
| Consumo de memória da JVM no servidor | MEDIO | Imagem com JRE, limites de heap, Actuator para acompanhar |
| Carga inicial das 5.570 cidades | BAIXO | Script que gera `V004` a partir da API de localidades do IBGE, versionado no repositório |

## 11. Primeiros passos

1. Criar o repositório privado com `main` e `develop` protegidas e o fluxo `feature/*` (padrões, seção 11.6).
2. Gerar o backend: `curl https://start.spring.io/starter.zip -d type=gradle-project-kotlin -d language=kotlin -d javaVersion=21 -d groupId=br.com.devoltaaminhaterra -d artifactId=backend -d packageName=br.com.devoltaaminhaterra -d dependencies=web,data-jpa,postgresql,flyway,validation,security,session-jdbc,mail,actuator,testcontainers -o backend.zip`.
3. Gerar o frontend: `npx create-vue@latest --ts --router --pinia --vitest --eslint --prettier --bare frontend` e adicionar Tailwind: `npm i -D tailwindcss @tailwindcss/vite`.
4. Adicionar o ktlint ao Gradle e o workflow `ci.yml` rodando lint e testes dos dois projetos em todo PR.
5. Subir o Postgres local com `docker compose up -d --wait` (porta **5434**, para não colidir com outros Postgres da máquina).
6. Escrever `V001__criar_tabela_cidades.sql` e o script do IBGE que gera `V004__carregar_cidades_ibge.sql`.
7. `feature/rf01-cadastro-e-login`: `V002`, `V003`, configuração de segurança, cadastro, login e logout com testes de integração.
8. Publicar a imagem única do `Dockerfile` da raiz com `deploy/compose.yml` (app + Postgres + Caddy), ADR 0005.
9. Configurar domínio, Resend (SPF/DKIM) e Sentry.
10. Abrir o PR da semana 1 para a `develop` e validar o marco "login funcionando em produção".

---
*Gerado pelo Agente Arquiteto (sessão Claude Code) a partir do documento de requisitos, revisão 3.*
