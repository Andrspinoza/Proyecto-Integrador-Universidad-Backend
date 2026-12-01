#!/usr/bin/env bash
set -euo pipefail

CONTAINER="${MYSQL_CONTAINER:-quesale-mysql}"
LOG_DIR="${LOG_DIR:-/var/log/quesale}"

docker exec "$CONTAINER" sh -c 'exec mysql -uroot -p"$MYSQL_ROOT_PASSWORD" quesale' <<'SQL'
DELETE FROM email_verifications WHERE expires_at < NOW() - INTERVAL 30 DAY AND verified_at IS NULL;
DELETE FROM password_resets WHERE expires_at < NOW() - INTERVAL 30 DAY;
SQL

docker image prune -f --filter 'until=168h' >/dev/null
if [[ -d "$LOG_DIR" ]]; then
  find "$LOG_DIR" -name '*.log' -mtime +30 -delete
fi
echo "$(date -Is) INFO limpieza terminada"
