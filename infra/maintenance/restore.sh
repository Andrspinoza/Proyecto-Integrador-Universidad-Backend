#!/usr/bin/env bash
set -euo pipefail

CONTAINER="${MYSQL_CONTAINER:-quesale-mysql}"
file="${1:-}"

if [[ -z "$file" || ! -f "$file" ]]; then
  echo "Uso: restore.sh <archivo.sql.gz>" >&2
  exit 2
fi
if [[ -f "$file.sha256" ]]; then
  sha256sum -c "$file.sha256" >/dev/null
fi
gzip -t "$file"

read -rp "Esto reemplaza la base quesale con $file. Escribe RESTAURAR para continuar: " answer
[[ "$answer" == RESTAURAR ]] || { echo "Cancelado"; exit 1; }

gunzip -c "$file" | docker exec -i "$CONTAINER" sh -c 'exec mysql -uroot -p"$MYSQL_ROOT_PASSWORD"'
echo "$(date -Is) INFO base restaurada desde $file"
