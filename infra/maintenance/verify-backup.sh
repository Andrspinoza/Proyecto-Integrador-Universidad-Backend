#!/usr/bin/env bash
set -euo pipefail

BACKUP_DIR="${BACKUP_DIR:-/var/backups/quesale}"
latest="$(ls -1t "$BACKUP_DIR"/quesale-*.sql.gz 2>/dev/null | head -1 || true)"

[[ -n "$latest" ]] || { echo "$(date -Is) ERROR no hay respaldos en $BACKUP_DIR" >&2; exit 1; }

name="verificacion-$$"
trap 'docker rm -f "$name" >/dev/null 2>&1 || true' EXIT
docker run -d --name "$name" -e MYSQL_ALLOW_EMPTY_PASSWORD=yes mysql:8.4 >/dev/null
for _ in $(seq 1 60); do
  docker exec "$name" mysqladmin ping -h127.0.0.1 --silent >/dev/null 2>&1 && break
  sleep 2
done
gunzip -c "$latest" | docker exec -i "$name" mysql -h127.0.0.1 -uroot
tables="$(docker exec "$name" mysql -h127.0.0.1 -uroot -N -e "select count(*) from information_schema.tables where table_schema='quesale'")"

(( tables > 0 )) || { echo "$(date -Is) ERROR el respaldo $latest no restauro tablas" >&2; exit 1; }
echo "$(date -Is) INFO respaldo verificado: $latest ($tables tablas)"
