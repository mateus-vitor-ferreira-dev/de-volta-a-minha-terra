# Produção na AWS (Free Plan)

Como publicar a imagem única ([ADR 0005](../docs/adr/0005-imagem-unica-sem-vercel.md)) numa EC2 ARM em São Paulo, com Postgres e Caddy na mesma máquina. A máquina é criada por script (`deploy/aws/`), não clicando no console. Custo: **R$ 0** (sai do crédito do Free Plan). Tarefas: [#3](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/3) e [#81](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/81).

| Peça | Escolha |
|---|---|
| Máquina | EC2 **t4g.small** (ARM Graviton, 2 vCPU, 2 GB + 4 GB de swap), Ubuntu 24.04, disco gp3 de 20 GB |
| Região | `sa-east-1` (São Paulo) |
| IP | Elastic IP: não muda quando a máquina reinicia |
| Domínio | `<ip-com-hífens>.sslip.io`, grátis e sem cadastro |
| HTTPS | Caddy, com certificado do Let's Encrypt renovado sozinho |
| Código | `git clone` com uma deploy key só de leitura (o repositório é privado) |

O plano B, se a AWS falhar, é a [Oracle Always Free](oracle.md): o mesmo compose, só muda onde a máquina é criada.

> [!IMPORTANT]
> **Como o Free Plan funciona.** A conta ganha **US$ 100 de crédito** ao ser criada, mais **US$ 20 por atividade** feita no console (até US$ 100), e **nunca é cobrada no cartão** enquanto continuar no Free Plan: quando o crédito ou o prazo acaba, a conta é suspensa, não cobrada. A conta **fecha 6 meses depois de criada**. A nossa (conta do Mateus, de 07/07/2026) fecha em **07/01/2027**, depois do pitch de 01/12. **Não clique em "Upgrade to paid plan"**.
>
> **Quanto custa** (preços de São Paulo, outubro de 2026): t4g.small US$ 0,0268/h, disco gp3 US$ 0,152 por GB/mês e IP público US$ 0,005/h. Com 20 GB de disco, dá **cerca de US$ 26 por mês**, ou US$ 0,86 por dia. Faça as contas com o crédito restante (passo 9) antes de criar qualquer coisa a mais.

## 1. Criar a conta

1. Cadastre-se em [aws.amazon.com/free](https://aws.amazon.com/free/) e escolha o **Free plan** quando a AWS perguntar o plano. O cartão é pedido só para verificar a identidade. Se for usar uma conta que já existe, confira no passo 9 se ela está no Free Plan e quanto crédito sobrou, e apague o que sobrou de projetos antigos: o crédito é um só.
2. Use o e-mail de um integrante que vá cuidar do servidor até 01/12 e registre no grupo quem é.
3. Ative o **MFA** do usuário root (canto superior direito → Security credentials → Assign MFA device). É a conta que segura a produção.
4. No console, deixe a região em **South America (São Paulo)**.

## 2. Instalar a AWS CLI e entrar

No seu computador (Linux):

```bash
curl -fsSL "https://awscli.amazonaws.com/awscli-exe-linux-x86_64.zip" -o /tmp/awscli.zip
unzip -q /tmp/awscli.zip -d /tmp && /tmp/aws/install -i ~/.local/aws-cli -b ~/.local/bin
aws --version                     # aws-cli/2.x
aws login --region sa-east-1      # abre o navegador e usa a sessão do console, sem chave de acesso no disco
aws sts get-caller-identity       # mostra o número da conta
```

Se o `aws login` não existir na sua versão, atualize a CLI. Não crie chave de acesso do root.

## 3. Criar o servidor

```bash
deploy/aws/criar-servidor.sh
```

O script cria, nesta ordem, e reaproveita o que já existir:

1. a **chave SSH** `devolta`, a partir da sua `~/.ssh/id_ed25519.pub`;
2. o **security group** `devolta`: portas 80 e 443 abertas, porta 22 só para o seu IP atual;
3. a **EC2 t4g.small** com Ubuntu 24.04 ARM, `CpuCredits=standard` (a t4g vem em `unlimited`, que cobra à parte quando a CPU fica alta por muito tempo) e IMDSv2 obrigatório;
4. o **Elastic IP**, associado à máquina.

No primeiro boot, o [`user-data.sh`](aws/user-data.sh) cria 4 GB de swap e instala o Docker. No fim, o script mostra o IP e o `DOMINIO` para o passo 5.

```bash
ssh ubuntu@<IP> cloud-init status --wait     # espere "status: done"
ssh ubuntu@<IP> docker run --rm hello-world
```

Se o seu IP mudar (internet de casa costuma mudar) e o SSH parar de responder, rode o script de novo: ele só libera a porta 22 para o IP novo. Se a AWS disser que o tipo não existe na zona escolhida, rode com outra zona: `ZONA=sa-east-1c deploy/aws/criar-servidor.sh`.

## 4. Clonar o repositório (deploy key)

Na máquina, gere uma chave só para o deploy:

```bash
ssh-keygen -t ed25519 -C "deploy devolta" -f ~/.ssh/deploy_devolta -N ""
cat ~/.ssh/deploy_devolta.pub
```

No GitHub: **Settings do repositório → Deploy keys → Add deploy key**, cole a chave e **deixe "Allow write access" desmarcado**. Depois:

```bash
cat >> ~/.ssh/config <<'EOF'
Host github.com
  IdentityFile ~/.ssh/deploy_devolta
EOF
git clone --branch develop git@github.com:mateus-vitor-ferreira-dev/de-volta-a-minha-terra.git ~/devolta
```

## 5. Configurar e subir

```bash
cd ~/devolta
cp deploy/.env.example deploy/.env
nano deploy/.env
```

- `DOMINIO`: o que o script mostrou. Para o IP `54.232.10.20`, fica `54-232-10-20.sslip.io`.
- `DATABASE_PASSWORD`: gere com `openssl rand -base64 24`.
- `JAVA_TOOL_OPTIONS=-Xmx640m`: **descomente**. Com 2 GB, a JVM precisa dividir a RAM com o Postgres e o Caddy.
- **E-mails (opcional):** `EMAIL_REMETENTE` e `SPRING_MAIL_HOST`, `SPRING_MAIL_PORT`, `SPRING_MAIL_USERNAME` e `SPRING_MAIL_PASSWORD` (na Resend: `smtp.resend.com`, `587`, `resend` e a chave da API). O remetente precisa ser de um domínio verificado no provedor, com SPF e DKIM, o que o `sslip.io` não permite. Sem essas variáveis, o app funciona e não envia nada.

```bash
docker compose -f deploy/compose.yml --env-file deploy/.env up -d --build --wait
```

O primeiro build compila o front e o back **na própria máquina** (é ARM, então a imagem sai ARM). Com 2 GB ele usa o swap e leva uns 15 minutos. Os seguintes usam cache.

### E-mail (Resend)

O envio de verdade depende de um **domínio próprio verificado na Resend**: o `sslip.io` não permite criar os
registros de DNS (SPF e DKIM) que o Gmail usa para confiar no remetente. Comprar o domínio é decisão do Mateus.

1. No painel da Resend, adicione o domínio e crie no DNS os registros que ela mostrar (SPF, DKIM e, de
   preferência, DMARC). Espere o status ficar **Verified**.
2. Crie uma **API key** com permissão de envio.
3. No servidor, preencha `deploy/.env` (os valores não vão para o Git):

   ```bash
   EMAIL_REMETENTE=De volta à minha terra <avisos@seudominio.com.br>
   SPRING_MAIL_HOST=smtp.resend.com
   SPRING_MAIL_PORT=587
   SPRING_MAIL_USERNAME=resend
   SPRING_MAIL_PASSWORD=re_...
   ```

4. Suba de novo: `docker compose -f deploy/compose.yml --env-file deploy/.env up -d --wait`.
5. Teste de ponta a ponta: faça uma reserva com um Gmail de verdade e confira se o e-mail chega
   **na caixa de entrada**, em até 5 minutos. Se cair no spam, confira no painel da Resend se SPF e DKIM
   estão verificados e se o remetente usa exatamente o domínio verificado.

Sem essas variáveis o app funciona normalmente e só deixa a fila parada; nenhum e-mail sai.

## 6. Conferir

```bash
curl -s https://<DOMINIO>/actuator/health        # {"status":"UP"}
docker compose -f deploy/compose.yml ps           # app, db e caddy "healthy"/"running"
docker compose -f deploy/compose.yml logs -f app  # se algo der errado
free -h                                           # memória e swap em uso
```

Abra `https://<DOMINIO>` no celular. Se o certificado falhar, quase sempre é a porta 80 fechada no security group: o Let's Encrypt precisa alcançá-la.

## 7. Backup diário do Postgres

```bash
mkdir -p ~/backups
crontab -e
```

Acrescente (backup às 4h, guarda 14 dias):

```cron
0 4 * * * cd ~/devolta && docker compose -f deploy/compose.yml exec -T db pg_dump -U postgres devolta | gzip > ~/backups/devolta-$(date +\%F).sql.gz && find ~/backups -name '*.sql.gz' -mtime +14 -delete
```

Antes dos testes da E4 e antes de a conta fechar, copie um backup para fora da máquina (`scp ubuntu@<IP>:~/backups/*.gz .`): se a conta for suspensa, o disco vai junto.

Para restaurar: `gunzip -c arquivo.sql.gz | docker compose -f deploy/compose.yml exec -T db psql -U postgres devolta`.

## 8. Publicar uma versão nova

```bash
cd ~/devolta && git pull
docker compose -f deploy/compose.yml --env-file deploy/.env up -d --build --wait
docker image prune -f
```

O Flyway aplica as migrations novas na subida. Publique a partir da `develop` até a release `v1.0.0` (#22); depois, da `main`.

## 9. Acompanhar o crédito

```bash
aws freetier get-account-plan-state --region us-east-1        # crédito restante e data em que a conta fecha
aws freetier list-account-activities --region us-east-1 \
  --query 'activities[].[status,title,reward.credit.amount]' --output table   # atividades que ainda dão crédito
```

As atividades (lançar uma EC2, criar um orçamento no Budgets, uma Lambda com URL, um prompt no Bedrock) são tutoriais do console e custam centavos: vale fazer todas. Também no console: **Billing and Cost Management → Free plan**. Confira uma vez por semana. Se o crédito cair rápido, algo fora do script foi criado (`aws ec2 describe-instances --query 'Reservations[].Instances[].[InstanceId,InstanceType,State.Name]'` lista as máquinas).

## 10. Desmontar

Depois da entrega final, ou para recomeçar do zero:

```bash
export AWS_REGION=sa-east-1
INSTANCIA=$(aws ec2 describe-instances --filters Name=tag:Name,Values=devolta Name=instance-state-name,Values=running,stopped --query 'Reservations[0].Instances[0].InstanceId' --output text)
ALOCACAO=$(aws ec2 describe-addresses --filters Name=tag:Name,Values=devolta --query 'Addresses[0].AllocationId' --output text)
aws ec2 terminate-instances --instance-ids "$INSTANCIA" && aws ec2 wait instance-terminated --instance-ids "$INSTANCIA"
aws ec2 release-address --allocation-id "$ALOCACAO"    # Elastic IP solto continua gastando crédito
aws ec2 delete-security-group --group-name devolta
aws ec2 delete-key-pair --key-name devolta
```
