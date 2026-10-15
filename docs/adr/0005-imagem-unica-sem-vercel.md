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

## Atualização (15/10/2026): onde a imagem roda
Escolhemos a **Oracle Cloud Always Free**: uma VM ARM (`VM.Standard.A1.Flex`, 2 OCPU e 12 GB) com o `deploy/compose.yml` como está, e domínio grátis pelo `sslip.io`. O passo a passo está em [`deploy/README.md`](../../deploy/README.md).

- **Por quê:** é a única opção sem custo nenhum que aguenta a JVM e o Postgres juntos. As VMs grátis da Azure e da AWS têm 1 GB, e os planos grátis do Render e do Koyeb hibernam a app, o que atrapalharia os testes com usuários da Entrega 4.
- **Consequências:** a imagem é construída na própria VM, que é ARM (todas as imagens base têm versão arm64). A Oracle pode recuperar VMs ociosas e já reduziu o free sem aviso, então o backup diário do Postgres sai da VM antes de cada teste. Se a Oracle falhar, a mesma imagem sobe sem mudança de código numa VPS paga (Hetzner, cerca de € 6 por mês) ou com o crédito do Azure for Students.
