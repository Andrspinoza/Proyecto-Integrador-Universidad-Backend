#!/usr/bin/env bash
set -euo pipefail

here="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
[[ $EUID -eq 0 ]] || { echo "Ejecutar como root" >&2; exit 1; }

install -d /opt/quesale/maintenance /var/log/quesale
install -d -m 700 /var/backups/quesale
install -m 750 "$here"/*.sh /opt/quesale/maintenance/
install -m 644 "$here/crontab" /etc/cron.d/quesale
echo "Tareas instaladas en /etc/cron.d/quesale"
