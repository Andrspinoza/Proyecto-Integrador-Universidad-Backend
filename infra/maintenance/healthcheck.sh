#!/usr/bin/env bash
set -euo pipefail

URL="${HEALTH_URL:-http://127.0.0.1:9091/actuator/health}"
CONTAINER="${API_CONTAINER:-quesale-api}"

check() {
  curl -fsS --max-time 10 "$URL" | grep -q '"status":"UP"'
}

for _ in 1 2 3; do
  check && exit 0
  sleep 10
done

echo "$(date -Is) ERROR la API no responde; reiniciando $CONTAINER" >&2
docker restart "$CONTAINER" >/dev/null
sleep 60
if check; then
  echo "$(date -Is) WARN la API volvio tras el reinicio"
else
  echo "$(date -Is) ERROR la API sigue caida tras el reinicio" >&2
  exit 1
fi
