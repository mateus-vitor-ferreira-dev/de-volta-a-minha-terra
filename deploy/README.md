# Produção no Coolify (VPS da Hetzner)

Como publicar a imagem única ([ADR 0005](../docs/adr/0005-imagem-unica-sem-vercel.md)) no Coolify que já roda no VPS da Hetzner, ao lado dos outros projetos do Mateus. A decisão de sair da AWS está no [ADR 0006](../docs/adr/0006-producao-no-coolify-da-hetzner.md). Custo extra: **R$ 0**, porque o VPS já é pago.

| Peça | Escolha |
|---|---|
| Servidor | VPS da Hetzner `codexa-vps` (CAX21: ARM64, 8 GB, `49.12.249.23`), dividido com os outros projetos |
| Painel | Coolify, em <https://coolify.digitalcodexa.com> (ou pelo túnel SSH, abaixo) |
| Banco | PostgreSQL criado no próprio Coolify, falando com a app pela rede interna do Docker |
| Domínio e HTTPS | `devolta.digitalcodexa.com` e o `sslip.io` do Coolify, os dois na mesma aplicação; o proxy do Coolify (Traefik) pede o certificado de cada um sozinho |
| No ar | <https://elgditmwh6ckrzqhgxqu5xne.49.12.249.23.sslip.io> (abre na UFLA) e <https://devolta.digitalcodexa.com> |
| Build | `Dockerfile` da raiz: front e API na mesma imagem, na mesma versão |
| Deploy | Job `deploy` do CI, depois dos testes. O auto-deploy do Coolify fica **desligado** |

> [!WARNING]
> **A rede da UFLA bloqueia o domínio `digitalcodexa.com` inteiro e a porta 8000.** Por isso:
> - **O subdomínio `devolta.digitalcodexa.com` não abre no Wi-Fi da UFLA**, que é de onde vem boa parte do público. O bloqueio é pelo nome, e não pelo IP: o endereço do `sslip.io`, no mesmo VPS, abre normalmente. Por isso o link que vai para os usuários, `URL_PUBLICA` e `URL_PRODUCAO` usam o `sslip.io`.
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
| Branch | `main` (desde a release `v1.0.0`) |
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

**E-mails (opcional):** para Resend com domínio próprio, basta `EMAIL_REMETENTE` e `RESEND_API_KEY` (o app configura `smtp.resend.com:587` com STARTTLS automaticamente). Para outro provedor SMTP (como o Gmail usado hoje), configure `EMAIL_REMETENTE` + `SPRING_MAIL_HOST`, `SPRING_MAIL_PORT`, `SPRING_MAIL_USERNAME` e `SPRING_MAIL_PASSWORD`. Veja a seção [E-mail](#e-mail). Sem essas variáveis (como em desenvolvimento e nos testes), o app usa o enviador falso: só registra no log sem o endereço, sem sair nada para a internet.

## 3. Domínio

No Cloudflare da `digitalcodexa.com`, o registro `A` de `devolta` aponta para `49.12.249.23` com o proxy **desligado** (nuvem cinza). Com o proxy laranja, o desafio HTTP do Let's Encrypt passa pelo Cloudflare e pode falhar.

Na aplicação, **Domains** é uma lista, um domínio por linha: o protocolo fica num seletor à parte, e o campo **Domain** leva só o nome, sem `https://` e sem vírgula. Use **+ Add Domain** com `https`, `devolta.digitalcodexa.com` e a porta `8080`, e mantenha a linha do `sslip.io`. Se o painel criar sozinho uma linha `www.`, apague: esse nome não existe no DNS. O domínio novo só passa a responder depois de um **Redeploy**, quando o Traefik pede o certificado.

### E-mail

O app envia por SMTP na porta 587, com STARTTLS (ligado no `application.yml`). Qualquer provedor serve: só as variáveis mudam.

#### Gmail (o que está em uso)

Não precisa de domínio nem de DNS. O remetente é a própria conta do Gmail, e o limite de cerca de 500 e-mails por dia sobra para o MVP.

1. Na conta Google que vai enviar, em [Segurança](https://myaccount.google.com/security), ative a **Verificação em duas etapas**.
2. Em [Senhas de app](https://myaccount.google.com/apppasswords), crie uma com o nome `devolta`. O Google mostra 16 letras **uma vez só**: copie sem os espaços.
3. Na aplicação do Coolify, em **Environment Variables** (os valores não vão para o Git):

   ```bash
   EMAIL_REMETENTE=De volta à minha terra <conta@gmail.com>
   SPRING_MAIL_HOST=smtp.gmail.com
   SPRING_MAIL_PORT=587
   SPRING_MAIL_USERNAME=conta@gmail.com
   SPRING_MAIL_PASSWORD=<as 16 letras da senha de app>
   ```

   `EMAIL_REMETENTE` aceita só o endereço ou `Nome <endereço>`; o endereço precisa ser o mesmo de `SPRING_MAIL_USERNAME`, porque o Gmail troca qualquer outro pelo da conta. Marque `SPRING_MAIL_PASSWORD` como segredo e deixe as cinco como **Runtime**.
4. Faça **Redeploy** da aplicação e o teste de ponta a ponta do passo 5 da Resend, abaixo.

Se o Google bloquear o login (`535 Username and Password not accepted`), confira se a senha é a de app, e não a da conta, e se a verificação em duas etapas continua ativa. Trocar a senha da conta Google invalida as senhas de app.

#### Resend (com domínio próprio)

O envio de verdade depende de um **domínio verificado na Resend**: o `sslip.io` não permite criar os registros de DNS (SPF e DKIM) que o Gmail usa para confiar no remetente. O `devolta.digitalcodexa.com` permite, pelo Cloudflare.

1. No painel da Resend, adicione o domínio e crie no Cloudflare os registros que ela mostrar (SPF, DKIM e, de preferência, DMARC), com o proxy desligado. Espere o status ficar **Verified**.
2. Crie uma **API key** com permissão de envio.
3. Na aplicação do Coolify, em **Environment Variables** (ou no `deploy/.env` fora do Git; **nunca comite a chave**):

   ```bash
   EMAIL_REMETENTE=De volta à minha terra <avisos@devolta.digitalcodexa.com>
   RESEND_API_KEY=re_...
   ```

   *(Opcionalmente, também é possível configurar manualmente via `SPRING_MAIL_HOST=smtp.resend.com`, `SPRING_MAIL_PORT=587`, `SPRING_MAIL_USERNAME=resend` e `SPRING_MAIL_PASSWORD=re_...`. Com `EMAIL_MODO=smtp`, a aplicação falha na subida se alguma credencial estiver faltando.)*

4. Faça **Redeploy** da aplicação.
5. Teste de ponta a ponta: faça uma reserva com um Gmail de verdade e confira se o e-mail chega **na caixa de entrada**, em até 5 minutos. Se cair no spam, confira no painel da Resend se SPF e DKIM estão verificados e se o remetente usa exatamente o domínio verificado.

Sem provedor configurado (desenvolvimento local e testes), o app usa o enviador falso: marca `enviado_em` na fila e registra o ID no log (sem o endereço do destinatário), garantindo que nenhum e-mail real saia para a internet. Em caso de falha do provedor em produção, o agendador tenta novamente após 1, 5, 15 e 60 minutos e desiste na 5ª tentativa (`status = FALHOU`).

## 4. Ligar o deploy pelo CI

O job `deploy` do [`ci.yml`](../.github/workflows/ci.yml) roda em todo push na `main` com os três jobs verdes. Ele chama [`coolify/sobe-para-coolify.sh`](coolify/sobe-para-coolify.sh), que pede o deploy pela API do Coolify e espera o desfecho, e depois confere de fora que produção responde com **este** commit.

No GitHub, em **Settings → Secrets and variables → Actions**:

| Tipo | Nome | Valor |
|---|---|---|
| Secret | `COOLIFY_TOKEN` | token da API do Coolify (**Keys & Tokens → API tokens**, permissão de deploy) |
| Variable | `COOLIFY_URL` | `https://coolify.digitalcodexa.com` |
| Variable | `COOLIFY_APP_UUID` | o uuid da aplicação, que aparece na URL dela no painel |
| Variable | `URL_PRODUCAO` | `https://elgditmwh6ckrzqhgxqu5xne.49.12.249.23.sslip.io`, sem barra no fim |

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

Feito em 28/10/2026. A EC2 não tinha nenhum usuário, viagem ou reserva, só as tabelas de apoio, e o Flyway aplicou as migrations que faltavam no redeploy seguinte. Fica o registro para uma próxima migração.

Rode **um comando por vez** e confira o resultado antes do próximo. Se o dump falhar e os comandos seguintes rodarem mesmo assim, a restauração apaga o banco de destino e não põe nada no lugar.

Se o SSH da EC2 não responder, o security group só libera a porta 22 para o IP de quando ela foi criada: rode `deploy/aws/criar-servidor.sh` de novo (depois de `aws login --region sa-east-1`), que ele libera o IP atual. Gere o dump e confira se ele terminou:

```bash
set -o pipefail; ssh -o ConnectTimeout=15 ubuntu@54.94.199.173 'cd ~/devolta && docker compose -f deploy/compose.yml exec -T db pg_dump -U postgres --no-owner --no-acl devolta' | gzip > devolta-aws.sql.gz && ls -lh devolta-aws.sql.gz && zgrep -c 'PostgreSQL database dump complete' devolta-aws.sql.gz
```

A última linha precisa ser `1`. Restaure numa transação só, para que qualquer erro deixe o banco de destino como estava:

```bash
# o contêiner do banco tem o uuid do recurso, que aparece no painel
zgrep -q 'PostgreSQL database dump complete' devolta-aws.sql.gz && { echo 'DROP SCHEMA public CASCADE; CREATE SCHEMA public;'; gunzip -c devolta-aws.sql.gz; } | ssh root@49.12.249.23 "docker exec -i <uuid-do-banco> psql -v ON_ERROR_STOP=1 --single-transaction -U postgres -d devolta" > /dev/null && echo RESTAURADO
```

Depois faça **Redeploy** da aplicação: ela reconecta nas tabelas novas, e o Flyway aplica as migrations que o banco de origem ainda não tinha. Apague o `devolta-aws.sql.gz` ao terminar; o `.gitignore` já ignora `*.sql.gz`.
