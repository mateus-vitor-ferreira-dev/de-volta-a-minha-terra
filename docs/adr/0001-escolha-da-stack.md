# 0001 — Escolha da stack

- **Data:** 29/09/2026
- **Status:** aceita

## Contexto
MVP em 9 semanas (entrega em 01/12/2026) com verificação de e-mail, e-mails transacionais, tarefa agendada para viagens recorrentes, migrations e interface web responsiva. O projeto também serve para ampliar o portfólio com tecnologias ainda não usadas.

## Decisão
Kotlin 2.3 + Spring Boot 4.1 (Java 21) na API, Vue 3.5 + Vite + TypeScript na SPA, PostgreSQL 17 com Flyway, em um único repositório com `backend/` e `frontend/`.

## Consequências
- Segurança, e-mail, sessão e agendamento vêm prontos no Spring, compensando a curva de aprendizado de Kotlin e Vue.
- Dois projetos para manter no CI, mas um só repositório e um só PR por funcionalidade.
