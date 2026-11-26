#!/usr/bin/env bash
# Apaga de produção os dados de demonstração criados pelo semear.sh. Só mexe nas contas
# @demo.devolta.invalid e no que pertence a elas.
set -euo pipefail

pasta="$(cd "$(dirname "$0")" && pwd)"
servidor="${SERVIDOR:-root@49.12.249.23}"
banco="${CONTAINER_DO_BANCO:-s1yolnkwel6kn2xuyg3kct4e}"

ssh "$servidor" "docker exec -i $banco psql -v ON_ERROR_STOP=1 --single-transaction -q -U postgres -d devolta" < "$pasta/apagar.sql"
ssh "$servidor" "docker exec $banco psql -tA -U postgres -d devolta -c \"select count(*) from usuarios where email like '%@demo.devolta.invalid'\"" \
  | { read -r restantes; echo "Contas de demonstração restantes: $restantes"; }
