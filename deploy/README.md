# Produção no Coolify (VPS da Hetzner)

Como publicar a imagem única ([ADR 0005](../docs/adr/0005-imagem-unica-sem-vercel.md)) no Coolify que já roda no VPS da Hetzner, ao lado dos outros projetos do Mateus. A decisão de sair da AWS está no [ADR 0006](../docs/adr/0006-producao-no-coolify-da-hetzner.md). Custo extra: **R$ 0**, porque o VPS já é pago.

| Peça | Escolha |
|---|---|
| Servidor | VPS da Hetzner `codexa-vps` (CAX21: ARM64, 8 GB, `49.12.249.23`), dividido com os outros projetos |
| Painel | Coolify, em <https://coolify.digitalcodexa.com> (ou pelo túnel SSH, abaixo) |
| Banco | PostgreSQL criado no próprio Coolify, falando com a app pela rede interna do Docker |
| Domínio e HTTPS | Subdomínio próprio apontando para o VPS; o proxy do Coolify (Traefik) pede o certificado sozinho |
| Build | `Dockerfile` da raiz: front e API na mesma imagem, na mesma versão |
| Deploy | Job `deploy` do CI, depois dos testes. O auto-deploy do Coolify fica **desligado** |

> [!WARNING]
> **A rede da UFLA bloqueia o domínio `digitalcodexa.com` inteiro e a porta 8000.** Por isso:
> - **O app não pode ficar num subdomínio de `digitalcodexa.com`**: quem abrisse o link no Wi-Fi da UFLA, que é o nosso público, veria "Web Site Bloqueado". Use um domínio próprio do projeto ou outro domínio que a rede não filtre.
> - **Para abrir o painel de dentro da UFLA**, use um túnel SSH e acesse pelo `localhost`. As portas 6001 e 6002 são o realtime e o terminal do painel: sem elas, a aba Terminal diz "Could not connect to the terminal server".
>
>   ```bash
>   ssh -N -L 8000:localhost:8000 -L 6001:localhost:6001 -L 6002:localhost:6002 root@49.12.249.23
>   # e abra http://localhost:8000 no navegador
>   ```

Os planos B continuam documentados: [AWS Free Plan](aws.md) e [Oracle Always Free](oracle.md), com o mesmo [`compose.yml`](compose.yml).

## 1. Banco

No Coolify: **Projects → (projeto) → + New → Database → PostgreSQL**.

- Imagem **PostgreSQL 17**, a mesma do desenvolvimento e dos testes. Nome do recurso: `devolta-db`.
- Em **General**, troque o **Initial database** para `devolta` **antes do primeiro Start**: o Postgres só lê esse campo quando o volume está vazio. Se já subiu com `postgres`, crie o banco pelo VPS:

  ```bash
  ssh root@49.12.249.23 "docker exec <uuid-do-banco> psql -U postgres -c 'CREATE DATABASE devolta;'"
  ```

- **Não** marque "Make it publicly available": só a app fala com ele, pela rede interna.
- Em **Backups**, agende o backup diário (`0 4 * * *`, em UTC) só do banco `devolta`. O campo pede o nome do banco **dentro** do Postgres, e não o nome do recurso no Coolify. Ligue o S3 no mesmo storage do R2 dos outros projetos e deixe a retenção em 7 backups locais e 14 no S3. Rode um **Back Up Now** e confira se a execução aparece com **Local** e **S3**.

O endereço interno aparece em **Postgres URL (internal)**, no formato `postgres://usuario:senha@<host-interno>:5432/<banco>`. A app usa JDBC, então ele vira:

```text
jdbc:postgresql://<host-interno>:5432/<banco>
```

## 2. Aplicação

**+ New → Application → Private Repository (with GitHub App)** e escolha este repositório. Se o GitHub App do Coolify ainda não tiver acesso a ele, libere em **Settings → GitHub Apps** no próprio GitHub.

| Campo | Valor |
|---|---|
| Branch | `develop` até a release `v1.0.0`; depois, `main` |
| Build Pack | **Dockerfile**, com o `Dockerfile` da raiz (`/`) |
| Ports Exposes | `8080` |
| Domains | `https://<subdomínio>`, de um domínio que a rede da UFLA não bloqueie (veja o aviso acima) |
| Healthcheck | Ativo, caminho `/actuator/health`, porta `8080`. Dê um *start period* de uns 90 s: a JVM demora para subir |
| Auto Deploy | **Desligado**: o CI publica só depois dos testes |
| Resource Limits | Memória de 1 GB, para a JVM não apertar os outros projetos do VPS |

**Environment Variables:**

| Variável | Valor |
|---|---|
| `DATABASE_URL` | `jdbc:postgresql://<host-interno>:5432/<banco>` (passo 1) |
| `DATABASE_USERNAME` | usuário do passo 1 |
| `DATABASE_PASSWORD` | senha do passo 1 |
| `URL_PUBLICA` | `https://<subdomínio>`, a mesma do campo Domains. Vai nos links dos e-mails e do WhatsApp |
| `JAVA_TOOL_OPTIONS` | `-XX:MaxRAMPercentage=75`, que já é o padrão da imagem: 75% do limite de memória do contêiner |

O Flyway aplica as migrations na subida, então não há comando de pré-deploy.

**E-mails (opcional):** `EMAIL_REMETENTE`, `SPRING_MAIL_HOST`, `SPRING_MAIL_PORT`, `SPRING_MAIL_USERNAME` e `SPRING_MAIL_PASSWORD` (na Resend: `smtp.resend.com`, `587`, `resend` e a chave da API). Com subdomínio próprio, dá para verificar o domínio na Resend com SPF e DKIM, o que o `sslip.io` não permitia. Sem essas variáveis, o app funciona e não envia nada.

## 3. Domínio

No DNS do domínio escolhido, crie um registro `A` do subdomínio para `49.12.249.23`. Depois de propagar, o Coolify pede o certificado do Let's Encrypt sozinho no primeiro deploy.

## 4. Ligar o deploy pelo CI

O job `deploy` do [`ci.yml`](../.github/workflows/ci.yml) roda em todo push na `develop` com os três jobs verdes. Ele chama [`coolify/sobe-para-coolify.sh`](coolify/sobe-para-coolify.sh), que pede o deploy pela API do Coolify e espera o desfecho, e depois confere de fora que produção responde com **este** commit.

No GitHub, em **Settings → Secrets and variables → Actions**:

| Tipo | Nome | Valor |
|---|---|---|
| Secret | `COOLIFY_TOKEN` | token da API do Coolify (**Keys & Tokens → API tokens**, permissão de deploy) |
| Variable | `COOLIFY_URL` | `https://coolify.digitalcodexa.com` |
| Variable | `COOLIFY_APP_UUID` | o uuid da aplicação, que aparece na URL dela no painel |
| Variable | `URL_PRODUCAO` | `https://<subdomínio>`, sem barra no fim |

Enquanto `COOLIFY_APP_UUID` não existir, o job é pulado e o resto do CI segue igual.

**Qual commit está no ar:** `GET /actuator/info` devolve `{"commit": "..."}`, lido do `SOURCE_COMMIT` que o Coolify passa para o contêiner. Se vier vazio, o job do CI falha dizendo isso: confira nas configurações da aplicação se o Coolify está incluindo o commit nas variáveis.

## 5. Conferir

```bash
curl -s https://<subdomínio>/actuator/health   # {"status":"UP"}
curl -s https://<subdomínio>/actuator/info     # {"commit":"<sha deste release>"}
```

Abra `https://<subdomínio>` no celular. Se algo der errado, os logs estão na aba **Logs** da aplicação no Coolify, e o log de cada build em **Deployments**.

**Quando o job `deploy` ficar vermelho, o log do build já está no próprio job:**

| Onde falhou | O que aconteceu |
|---|---|
| *Coolify não atendeu* | O pedido nem entrou: painel fora do ar ou `COOLIFY_TOKEN` inválido. Nada mudou em produção; reexecute o job |
| *Build ou migration quebrou* | O build, uma migration ou o healthcheck reprovou; o passo imprime as últimas linhas do log. O contêiner anterior continua servindo |
| *Deploy não terminou* | Passou de 14 minutos; confira o deploy no painel antes de reexecutar |
| *Confere que produção serve este commit* | Subiu, mas não respondeu com este commit em seis tentativas |

## 6. Migrar os dados da AWS

Uma vez só, antes dos testes da Entrega 4. Na EC2 antiga, gere o dump:

```bash
ssh ubuntu@54.94.199.173 'cd ~/devolta && docker compose -f deploy/compose.yml exec -T db pg_dump -U postgres --no-owner --no-acl devolta' | gzip > devolta-aws.sql.gz
```

Suba a aplicação no Coolify uma vez **antes** de restaurar, para ver que ela conecta no banco, e depois pare a aplicação no painel. Restaure no Postgres do Coolify pelo VPS:

```bash
VPS=root@49.12.249.23   # troque pelo usuário SSH que você usa no VPS
# o nome do contêiner do banco é o uuid do recurso, que aparece no painel
DB=$(ssh "$VPS" "docker ps --format '{{.Names}}' | grep <uuid-do-banco>")
ssh "$VPS" "docker exec $DB psql -U <usuario> -d <banco> -c 'DROP SCHEMA public CASCADE; CREATE SCHEMA public;'"
gunzip -c devolta-aws.sql.gz | ssh "$VPS" "docker exec -i $DB psql -U <usuario> -d <banco>"
```

O dump já traz o histórico do Flyway (`flyway_schema_history`), então a app sobe sem reaplicar nada. Inicie a aplicação de novo e confira se os usuários e as viagens continuam lá.

Com tudo no ar, desmonte a EC2 (passo 10 do [guia da AWS](aws.md)) e atualize o endereço do app no README e no material dos testes.
