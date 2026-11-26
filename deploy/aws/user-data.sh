#!/bin/bash
# Roda uma vez, como root, no primeiro boot da EC2 (cloud-init), enviado pelo criar-servidor.sh.
# Log na máquina: /var/log/cloud-init-output.log
set -euxo pipefail

# 2 GB de RAM não bastam para compilar o front e o back na própria máquina: 4 GB de swap,
# usado só quando falta memória
fallocate -l 4G /swapfile
chmod 600 /swapfile
mkswap /swapfile
swapon /swapfile
echo '/swapfile none swap sw 0 0' >> /etc/fstab
echo 'vm.swappiness=10' > /etc/sysctl.d/99-swap.conf
sysctl --system

export DEBIAN_FRONTEND=noninteractive
apt-get update
apt-get upgrade -y

# Docker oficial; as atualizações de segurança automáticas já vêm ligadas na imagem Ubuntu da AWS
curl -fsSL https://get.docker.com | sh
usermod -aG docker ubuntu
