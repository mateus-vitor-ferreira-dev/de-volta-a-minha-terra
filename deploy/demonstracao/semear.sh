#!/usr/bin/env bash
# Cria em produção os dados de demonstração para gravar o vídeo do pitch.
# Uso: deploy/demonstracao/semear.sh   (precisa de SSH no VPS e de python3 com o módulo bcrypt)
#
# Todas as contas de demonstração usam a mesma senha, gerada na primeira vez e guardada só nesta
# máquina, em deploy/demonstracao/.senha-da-demonstracao (fora do Git). Rodar de novo recria tudo.
# Depois da gravação, rode deploy/demonstracao/apagar.sh.
set -euo pipefail

pasta="$(cd "$(dirname "$0")" && pwd)"
servidor="${SERVIDOR:-root@49.12.249.23}"
banco="${CONTAINER_DO_BANCO:-s1yolnkwel6kn2xuyg3kct4e}"
arquivo_da_senha="$pasta/.senha-da-demonstracao"

if [ ! -s "$arquivo_da_senha" ]; then
  # 16 caracteres sem símbolos, fáceis de digitar na gravação
  openssl rand -base64 24 | tr -dc 'A-Za-z0-9' | head -c 16 > "$arquivo_da_senha"
  chmod 600 "$arquivo_da_senha"
fi

hash="$(python3 -c 'import sys, bcrypt; print(bcrypt.hashpw(sys.stdin.read().strip().encode(), bcrypt.gensalt(12)).decode())' < "$arquivo_da_senha")"

{
  # O \o esconde a linha que o select imprime: o hash não aparece no terminal
  echo "\\o /dev/null"
  echo "select set_config('demo.senha_hash', '$hash', false);"
  echo "\\o"
  cat "$pasta/apagar.sql" "$pasta/semear.sql"
} | ssh "$servidor" "docker exec -i $banco psql -v ON_ERROR_STOP=1 --single-transaction -q -U postgres -d devolta"

echo "Pronto. Contas: ana, bruno, carla, diego, fernanda, gustavo (motoristas) e helena, igor, julia,"
echo "lucas, marina, pedro (passageiros), todas @demo.devolta.invalid."
echo "Senha: em $arquivo_da_senha"
