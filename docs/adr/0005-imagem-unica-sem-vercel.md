# 0005 — Front e API numa imagem Docker única, sem Vercel

- **Data:** 05/10/2026
- **Status:** aceita · substitui a hospedagem "Vercel + Railway" da arquitetura (seção 2) e o proxy `/api` citado no ADR 0002

## Contexto
O plano era publicar o front na Vercel e a API no Railway, com o rewrite `/api` da Vercel deixando os dois na mesma origem (ADR 0002). Na prática, isso:

- prende o projeto a duas plataformas e ao formato de configuração de cada uma (`vercel.json`, projeto do Railway);
- custa mais do que o esperado: a conta da Vercel já está cara, e o proxy dela era o único motivo de usá-la;
- deixa a mesma origem dependente de um proxy de terceiros, que precisa saber a URL da API.

## Decisão
Uma imagem Docker só, construída pelo `Dockerfile` da raiz:

1. compila o Vue (`npm run build-only`);
2. copia o `dist/` para `src/main/resources/static/` e gera o jar do Spring Boot;
3. roda só a JRE.

O Spring Boot serve a SPA (`SpaConfig`): arquivos de `/assets/` com cache de um ano, qualquer outra rota fora de `/api/` e `/actuator/` devolve o `index.html`. A segurança libera só `GET` fora da API.

Para hospedar, `deploy/compose.yml` sobe app + Postgres + Caddy (HTTPS automático) em qualquer VPS com Docker. A mesma imagem também roda em plataformas que aceitam Dockerfile (Railway, Render, Fly), sem mudar código.

## Consequências
- Mesma origem sem proxy de terceiros: o cookie de sessão continua first-party e o front continua chamando só `/api/...` (ADR 0002 segue valendo).
- Trocar de hospedagem é mudar onde a imagem roda, não o código. Nada no repositório depende de uma plataforma.
- Um deploy só publica front e API juntos, na mesma versão; não existe mais front novo falando com API velha.
- Perdemos a CDN da Vercel para os arquivos estáticos. Para o volume do MVP (uma região, poucos usuários), o cache longo em `/assets/` basta.
- Numa VPS, atualizações do sistema e backup do Postgres ficam com o grupo (`pg_dump` agendado).
- No desenvolvimento nada muda: Vite na 5173 com proxy para a API na 8080.
