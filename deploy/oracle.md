# Plano B: produção na Oracle Cloud Always Free

> [!NOTE]
> A produção roda no [Coolify, num VPS da Hetzner](README.md). Este guia fica como alternativa: a Oracle não teve vaga para VM ARM em São Paulo em outubro de 2026.

Como publicar a imagem única ([ADR 0005](../docs/adr/0005-imagem-unica-sem-vercel.md)) numa VM ARM grátis da Oracle, com Postgres e Caddy na mesma máquina. Custo: **R$ 0**. Tarefa: [#3](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/3).

| Peça | Escolha |
|---|---|
| Máquina | `VM.Standard.A1.Flex` (ARM Ampere), **2 OCPU e 12 GB**, Ubuntu 24.04 |
| Domínio | `<ip-com-hífens>.sslip.io`, grátis e sem cadastro |
| HTTPS | Caddy, com certificado do Let's Encrypt renovado sozinho |
| Código | `git clone` com uma deploy key só de leitura (o repositório é privado) |

> [!WARNING]
> **Riscos do plano grátis.** Em 2026 a Oracle reduziu o Always Free de ARM de 4 OCPU/24 GB para **2 OCPU/12 GB** sem aviso. Não passe desse limite: se a conta passar, as VMs ARM podem ser apagadas em 30 dias. A Oracle também pode **recuperar VMs ociosas** de contas grátis (CPU baixa por 7 dias seguidos). Por isso o backup diário do passo 8 não é opcional.

## 1. Criar a conta

1. Cadastre-se em [oracle.com/cloud/free](https://www.oracle.com/cloud/free/). A Oracle pede um **cartão de crédito só para verificar a identidade**. O Always Free não cobra nada enquanto a conta continuar no plano Free (não clique em "Upgrade to Pay As You Go").
2. **Região de origem (home region):** ela não muda depois. **São Paulo** costuma ficar sem vaga para ARM; se a criação da VM falhar por falta de capacidade, não há como trocar a região. Escolha a região com calma (São Paulo e Vinhedo são as do Brasil; uma região dos EUA, como Ashburn, costuma ter mais vaga, com ~150 ms de latência).
3. Use o e-mail de um integrante que vá cuidar do servidor até 01/12 e registre no grupo quem é.

## 2. Criar a VM

No console: **Compute → Instances → Create instance**.

| Campo | Valor |
|---|---|
| Name | `devolta` |
| Image | **Canonical Ubuntu 24.04** (a versão aarch64 aparece sozinha com o shape ARM) |
| Shape | **Ampere → VM.Standard.A1.Flex**, **2 OCPU, 12 GB** |
| Networking | Crie uma VCN nova com sub-rede **pública** e marque **Assign a public IPv4 address** |
| SSH keys | Envie a sua chave pública (`~/.ssh/id_ed25519.pub`) |
| Boot volume | 50 GB (o grátis vai até 200 GB no total) |

Se aparecer **"Out of capacity"**, tente outro *availability domain* (AD-1, AD-2, AD-3) ou tente de novo mais tarde. Anote o **IP público** da VM.

## 3. Abrir as portas 80 e 443

São **dois** firewalls, e os dois precisam liberar.

**Na Oracle:** Networking → Virtual Cloud Networks → a VCN → Security Lists → Default Security List → **Add Ingress Rules**:

| Source CIDR | Protocolo | Porta de destino |
|---|---|---|
| `0.0.0.0/0` | TCP | 80 |
| `0.0.0.0/0` | TCP | 443 |

**No Ubuntu da Oracle**, que já vem com regras de `iptables` bloqueando tudo menos o SSH:

```bash
ssh ubuntu@<IP>
sudo iptables -I INPUT 6 -m state --state NEW -p tcp --dport 80 -j ACCEPT
sudo iptables -I INPUT 6 -m state --state NEW -p tcp --dport 443 -j ACCEPT
sudo netfilter-persistent save
```

## 4. Instalar o Docker

```bash
sudo apt update && sudo apt upgrade -y
curl -fsSL https://get.docker.com | sudo sh
sudo usermod -aG docker ubuntu
exit                                  # saia e entre de novo para o grupo docker valer
ssh ubuntu@<IP> docker run --rm hello-world
```

Ative as atualizações de segurança automáticas:

```bash
sudo apt install -y unattended-upgrades && sudo dpkg-reconfigure -plow unattended-upgrades
```

## 5. Clonar o repositório (deploy key)

Na VM, gere uma chave só para o deploy:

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

## 6. Configurar e subir

```bash
cd ~/devolta
cp deploy/.env.example deploy/.env
nano deploy/.env
```

- `DOMINIO`: o IP com hífens + `.sslip.io`. Para o IP `129.146.10.20`, fica `129-146-10-20.sslip.io`.
- `DATABASE_PASSWORD`: gere com `openssl rand -base64 24`.

```bash
docker compose -f deploy/compose.yml --env-file deploy/.env up -d --build --wait
```

O primeiro build compila o front e o back **na própria VM** (é ARM, então a imagem sai ARM) e leva uns 10 minutos. Os seguintes usam cache.

## 7. Conferir

```bash
curl -s https://<DOMINIO>/actuator/health        # {"status":"UP"}
docker compose -f deploy/compose.yml ps           # app, db e caddy "healthy"/"running"
docker compose -f deploy/compose.yml logs -f app  # se algo der errado
```

Abra `https://<DOMINIO>` no celular. Se o certificado falhar, quase sempre é porta 80 ou 443 fechada (passo 3): o Let's Encrypt precisa alcançar a porta 80.

## 8. Backup diário do Postgres

```bash
mkdir -p ~/backups
crontab -e
```

Acrescente (backup às 4h, guarda 14 dias):

```cron
0 4 * * * cd ~/devolta && docker compose -f deploy/compose.yml exec -T db pg_dump -U postgres devolta | gzip > ~/backups/devolta-$(date +\%F).sql.gz && find ~/backups -name '*.sql.gz' -mtime +14 -delete
```

Antes dos testes da E4, copie um backup para fora da VM (`scp ubuntu@<IP>:~/backups/*.gz .`): se a Oracle recuperar a máquina, o backup dentro dela vai junto.

Para restaurar: `gunzip -c arquivo.sql.gz | docker compose -f deploy/compose.yml exec -T db psql -U postgres devolta`.

## 9. Publicar uma versão nova

```bash
cd ~/devolta && git pull
docker compose -f deploy/compose.yml --env-file deploy/.env up -d --build --wait
docker image prune -f
```

O Flyway aplica as migrations novas na subida. Publique a partir da `develop` até a release `v1.0.0` (#22); depois, da `main`.
