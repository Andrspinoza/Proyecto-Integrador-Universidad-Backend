#!/usr/bin/env bash
set -euo pipefail

CONTAINER="${MYSQL_CONTAINER:-quesale-mysql}"
BACKUP_DIR="${BACKUP_DIR:-/var/backups/quesale}"
KEEP_DAYS="${KEEP_DAYS:-7}"

mkdir -p "$BACKUP_DIR"
file="$BACKUP_DIR/quesale-$(date +%Y%m%d-%H%M%S).sql.gz"

docker exec "$CONTAINER" sh -c 'exec mysqldump -uroot -p"$MYSQL_ROOT_PASSWORD" --single-transaction --routines --triggers --databases quesale' | gzip > "$file.part"
gzip -t "$file.part"
mv "$file.part" "$file"
sha256sum "$file" > "$file.sha256"

find "$BACKUP_DIR" -name 'quesale-*.sql.gz*' -mtime +"$KEEP_DAYS" -delete
echo "$(date -Is) INFO respaldo creado: $file ($(du -h "$file" | cut -f1))"
