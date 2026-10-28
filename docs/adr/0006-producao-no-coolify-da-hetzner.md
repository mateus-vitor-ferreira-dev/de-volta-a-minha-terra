# 0006 — Produção no Coolify, no VPS da Hetzner

- **Data:** 27/10/2026
- **Status:** aceita · substitui a hospedagem na AWS da atualização de 16/10 do [ADR 0005](0005-imagem-unica-sem-vercel.md); a imagem única continua valendo

## Contexto
Desde 16/10 a produção roda numa EC2 t4g.small da conta AWS do Mateus, publicada à mão (`git pull` e `docker compose up --build` na máquina). Isso deixou três problemas:

- **O crédito acaba antes do pitch.** A conta tem cerca de US$ 35, que duram até perto de 24/11. O plano era migrar para uma conta nova do grupo no Free Plan, o que exige que outro integrante crie a conta com o próprio cartão e refaça o servidor.
- **Produção fica para trás.** Sem deploy automático, a máquina ficou servindo uma versão de antes da taxa de teste e do ponto de encontro, que os testes da Entrega 4 precisam.
- **2 GB é pouco.** O build da imagem roda na própria máquina e depende de swap para não estourar a memória.

O Mateus já mantém um VPS da Hetzner com Coolify, onde rodam os backends dos outros projetos dele, com deploy pelo CI e backup diário.

## Decisão
A imagem única do ADR 0005 passa a rodar no **Coolify do VPS da Hetzner**, com o Postgres no mesmo servidor:

1. O Coolify builda o `Dockerfile` da raiz a partir do GitHub e serve a app num subdomínio próprio, com HTTPS do proxy dele.
2. O auto-deploy do Coolify fica desligado. O job `deploy` do CI pede o deploy pela API (`deploy/coolify/sobe-para-coolify.sh`) só depois dos testes, espera o desfecho e confere em `/actuator/info` que produção serve o commit do push.
3. O banco é um PostgreSQL do próprio Coolify, sem porta pública, com backup diário agendado no painel.

O passo a passo está em [`deploy/README.md`](../../deploy/README.md).

## Consequências
- **Sem custo extra:** o VPS já é pago, e a produção deixa de ter data para acabar antes do pitch. A migração para uma conta AWS nova deixa de ser necessária.
- **Produção acompanha a `develop`:** todo push verde publica, com rolling update. O contêiner antigo só sai depois que o novo passa no healthcheck.
- **Domínio próprio:** com um subdomínio de verdade, dá para verificar o remetente na Resend com SPF e DKIM, o que o `sslip.io` não permitia.
- **Dependência de uma pessoa:** o VPS e o painel são do Mateus. Os outros integrantes acompanham o deploy pelo CI, mas mexer na configuração passa por ele.
- **Memória dividida:** a app divide o VPS com outros projetos, por isso o contêiner tem limite de memória e a heap fica em 75% dele.
- **Domínio fora da zona do painel:** a rede da UFLA bloqueia `digitalcodexa.com`, o domínio do painel. O app precisa de um domínio que o Wi-Fi da universidade abra, porque é de lá que boa parte do público acessa.
  - *Atualização (28/10/2026):* o bloqueio é pelo nome, e não pelo IP do VPS. A aplicação ficou com dois domínios: `devolta.digitalcodexa.com`, para quem está fora da UFLA, e o `sslip.io` do Coolify, que abre no Wi-Fi da universidade e é o endereço dos testes e dos links do app. Um domínio próprio do projeto continua sendo a saída se o grupo quiser um endereço só.
- **Planos B:** os guias da AWS (`deploy/aws.md`) e da Oracle (`deploy/oracle.md`) continuam valendo com o mesmo `deploy/compose.yml`, sem mudar código.
