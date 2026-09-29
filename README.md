# De volta à minha terra

Plataforma web de caronas intermunicipais para estudantes universitários voltarem para a cidade natal. O motorista anuncia uma viagem única ou recorrente ("toda sexta às 17h para Perdões") com vagas e valor de divisão de custos; o passageiro reserva na hora e paga direto ao motorista via Pix.

![Kotlin](https://img.shields.io/badge/Kotlin-2.3-7F52FF?logo=kotlin&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1-6DB33F?logo=springboot&logoColor=white)
![Vue](https://img.shields.io/badge/Vue-3.5-4FC08D?logo=vuedotjs&logoColor=white)
![TypeScript](https://img.shields.io/badge/TypeScript-6-3178C6?logo=typescript&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-4169E1?logo=postgresql&logoColor=white)

## Documentação

- [Requisitos](docs/requisitos.md) ([PDF](docs/requisitos.pdf)) — RFs, RNFs, regras de negócio e **padrões do projeto**
- [Arquitetura](docs/arquitetura.md) ([PDF](docs/arquitetura.pdf)) — stack, modelo de dados, API e roadmap do MVP
- [Decisões de arquitetura](docs/adr/)

## Estrutura

```text
backend/    API Kotlin + Spring Boot (pacotes por funcionalidade)
frontend/   SPA Vue 3 + Vite + TypeScript (src/features/*)
docs/       requisitos, arquitetura e ADRs
```

## Rodando localmente

Pré-requisitos: Java 21, Node 22+ e Docker.

```bash
# banco
docker run -d --name devolta-db -e POSTGRES_PASSWORD=devolta -e POSTGRES_DB=devolta -p 5432:5432 postgres:17

# API (http://localhost:8080)
cd backend && ./gradlew bootRun

# front (http://localhost:5173, /api vai para a API local)
cd frontend && npm install && npm run dev
```

Testes: `./gradlew build` no backend (sobe um Postgres com Testcontainers) e `npx vitest run` no frontend.

## Fluxo de trabalho

- `main` recebe apenas releases; `develop` é a integração. As duas são protegidas.
- Trabalho novo sai de `develop` em `feature/<req>-<descricao>` (ex.: `feature/rf03-anunciar-viagem-unica`) ou `fix/<descricao>` e volta por PR.
- Commits: `tipo(escopo): descrição` no infinitivo, com o requisito quando houver — `feat(viagem): anunciar viagem única (RF03)`.

Detalhes e o que é proibido: seção 11 do [documento de requisitos](docs/requisitos.md).
