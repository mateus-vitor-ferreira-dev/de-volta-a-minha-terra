#!/usr/bin/env bash
# Cria o servidor de produção na AWS (Free Plan): EC2 t4g.small (ARM) em São Paulo, IP fixo e portas 80/443.
# Pode rodar de novo sem medo: o que já existe (pela tag Name=devolta) é reaproveitado, e a porta 22 é
# liberada para o IP atual de quem roda (rode de novo quando o seu IP mudar).
#   deploy/aws/criar-servidor.sh                  # usa ~/.ssh/id_ed25519.pub
#   ZONA=sa-east-1c deploy/aws/criar-servidor.sh  # se a zona escolhida pela AWS não tiver o tipo
set -euo pipefail
export AWS_REGION=${AWS_REGION:-sa-east-1} AWS_PAGER=""

NOME=devolta
TIPO=${TIPO:-t4g.small}
DISCO_GB=20
CHAVE_SSH=${CHAVE_SSH:-$HOME/.ssh/id_ed25519.pub}
AMI_UBUNTU=/aws/service/canonical/ubuntu/server/24.04/stable/current/arm64/hvm/ebs-gp3/ami-id
AQUI=$(cd "$(dirname "$0")" && pwd)

passo() { echo "==> $*"; }

[[ -f "$CHAVE_SSH" ]] || { echo "Chave SSH não encontrada em $CHAVE_SSH (gere com ssh-keygen -t ed25519)"; exit 1; }
aws sts get-caller-identity --query Account --output text >/dev/null || { echo "Faça login antes: aws login"; exit 1; }

passo "Chave SSH"
if ! aws ec2 describe-key-pairs --key-names "$NOME" >/dev/null 2>&1; then
  aws ec2 import-key-pair --key-name "$NOME" --public-key-material "fileb://$CHAVE_SSH" >/dev/null
fi

passo "Firewall (security group)"
VPC=$(aws ec2 describe-vpcs --filters Name=is-default,Values=true --query 'Vpcs[0].VpcId' --output text)
[[ "$VPC" != "None" ]] || { echo "A região $AWS_REGION não tem VPC padrão: crie com 'aws ec2 create-default-vpc'"; exit 1; }
SG=$(aws ec2 describe-security-groups --filters Name=group-name,Values="$NOME" Name=vpc-id,Values="$VPC" \
  --query 'SecurityGroups[0].GroupId' --output text)
if [[ "$SG" == "None" ]]; then
  SG=$(aws ec2 create-security-group --group-name "$NOME" --vpc-id "$VPC" \
    --description "devolta: HTTP/HTTPS publicos, SSH so de quem administra" --query GroupId --output text)
  aws ec2 authorize-security-group-ingress --group-id "$SG" --ip-permissions \
    'IpProtocol=tcp,FromPort=80,ToPort=80,IpRanges=[{CidrIp=0.0.0.0/0}]' \
    'IpProtocol=tcp,FromPort=443,ToPort=443,IpRanges=[{CidrIp=0.0.0.0/0}]' >/dev/null
fi
MEU_IP=$(curl -fsS https://checkip.amazonaws.com)
# Regra repetida dá InvalidPermission.Duplicate, que aqui significa "já liberado"
aws ec2 authorize-security-group-ingress --group-id "$SG" --protocol tcp --port 22 --cidr "$MEU_IP/32" \
  >/dev/null 2>&1 || true

passo "Máquina ($TIPO)"
INSTANCIA=$(aws ec2 describe-instances \
  --filters Name=tag:Name,Values="$NOME" Name=instance-state-name,Values=pending,running,stopping,stopped \
  --query 'Reservations[0].Instances[0].InstanceId' --output text)
if [[ "$INSTANCIA" == "None" ]]; then
  AMI=$(aws ssm get-parameter --name "$AMI_UBUNTU" --query Parameter.Value --output text)
  ZONA_ARG=()
  [[ -n "${ZONA:-}" ]] && ZONA_ARG=(--placement "AvailabilityZone=$ZONA")
  # CpuCredits=standard: o padrão da t4g é "unlimited", que cobra à parte quando a CPU fica alta por muito tempo
  INSTANCIA=$(aws ec2 run-instances --image-id "$AMI" --instance-type "$TIPO" --key-name "$NOME" \
    --security-group-ids "$SG" "${ZONA_ARG[@]}" \
    --block-device-mappings "DeviceName=/dev/sda1,Ebs={VolumeSize=$DISCO_GB,VolumeType=gp3,DeleteOnTermination=true}" \
    --credit-specification CpuCredits=standard \
    --metadata-options HttpTokens=required \
    --user-data "file://$AQUI/user-data.sh" \
    --tag-specifications "ResourceType=instance,Tags=[{Key=Name,Value=$NOME}]" \
                         "ResourceType=volume,Tags=[{Key=Name,Value=$NOME}]" \
    --query 'Instances[0].InstanceId' --output text)
fi
aws ec2 wait instance-running --instance-ids "$INSTANCIA"

passo "IP fixo (Elastic IP)"
# O IP vira o domínio (sslip.io), então ele não pode mudar quando a máquina reinicia
ALOCACAO=$(aws ec2 describe-addresses --filters Name=tag:Name,Values="$NOME" \
  --query 'Addresses[0].AllocationId' --output text)
if [[ "$ALOCACAO" == "None" ]]; then
  ALOCACAO=$(aws ec2 allocate-address --domain vpc \
    --tag-specifications "ResourceType=elastic-ip,Tags=[{Key=Name,Value=$NOME}]" --query AllocationId --output text)
fi
aws ec2 associate-address --instance-id "$INSTANCIA" --allocation-id "$ALOCACAO" >/dev/null
IP=$(aws ec2 describe-addresses --allocation-ids "$ALOCACAO" --query 'Addresses[0].PublicIp' --output text)

echo
echo "Pronto. Instância $INSTANCIA, IP $IP"
echo "  ssh ubuntu@$IP"
echo "  DOMINIO=${IP//./-}.sslip.io"
echo "O primeiro boot instala o Docker e leva uns 3 minutos: 'cloud-init status --wait' na máquina mostra quando terminou."
