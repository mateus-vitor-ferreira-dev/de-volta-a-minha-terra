# 0002 — Sessão no banco em vez de JWT

- **Data:** 29/09/2026
- **Status:** aceita

## Contexto
RNF02 exige bloqueio após 5 tentativas de login e RNF01 exige exclusão de conta. A SPA e a API podem ficar na mesma origem com o rewrite `/api` da Vercel.

## Decisão
Spring Security com sessão em cookie `HttpOnly; Secure; SameSite=Lax`, guardada no PostgreSQL (Spring Session JDBC), e proteção CSRF com `CookieCsrfTokenRepository`.

## Consequências
- Logout, bloqueio e exclusão encerram a sessão imediatamente; não há refresh token para rotacionar nem guardar no navegador.
- Uma consulta a mais por requisição, irrelevante no volume do MVP.
- O front sempre chama caminhos relativos `/api/...`.
