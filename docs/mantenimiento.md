# Mantenimiento

Todo está en `infra/maintenance`.

## Tareas programadas (cron)

| Cuándo | Script | Qué hace |
|---|---|---|
| Cada 5 minutos | `healthcheck.sh` | Consulta la salud; tras 3 fallos reinicia la API y comprueba que volvió |
| Todos los días 03:00 | `backup.sh` | Respalda la base, verifica el archivo, guarda su suma SHA-256 y borra los de más de 7 días |
| Domingos 03:30 | `verify-backup.sh` | Restaura el último respaldo en un MySQL temporal y comprueba que tiene tablas |
| Domingos 04:00 | `cleanup.sh` | Borra códigos vencidos hace más de 30 días, imágenes sin uso y registros antiguos |

La definición está en `infra/maintenance/crontab`.

## Instalación

```bash
sudo ./infra/maintenance/install.sh
```

Copia los scripts a `/opt/quesale/maintenance`, crea `/var/backups/quesale` (solo root) y registra
las tareas en `/etc/cron.d/quesale`. Los resultados quedan en `/var/log/quesale`.

## Respaldos

| Tema | Política |
|---|---|
| Contenido | Base `quesale` completa, con rutinas y disparadores |
| Frecuencia | Diaria, y además antes de cada despliegue |
| Retención | 7 días |
| Integridad | `gzip -t` y suma SHA-256 |
| Prueba de restauración | Semanal, automática |
| Contraseña | Se lee dentro del contenedor; no aparece en los scripts |

En Kubernetes, `infra/k8s/base/mysql-backup-cronjob.yaml` define el respaldo diario equivalente.

## Procedimientos

### Crear un respaldo manual

```bash
sudo /opt/quesale/maintenance/backup.sh
```

### Restaurar la base

```bash
sudo /opt/quesale/maintenance/restore.sh /var/backups/quesale/<archivo>.sql.gz
```

Pide escribir `RESTAURAR` antes de reemplazar los datos y verifica la suma del archivo. Después se
reinicia la API.

### La API no responde

1. Revisar `/var/log/quesale/healthcheck.log`.
2. Ver los registros: `docker logs --tail 200 quesale-api`.
3. Comprobar la base: `docker ps` y el disco con `df -h`.
4. Si el problema llegó con un despliegue, volver a la versión anterior.

### Disco lleno

1. `df -h` y `docker system df`.
2. Ejecutar `cleanup.sh`.
3. Revisar el tamaño de `/var/backups/quesale`.

### Actualizar dependencias

1. Revisar los informes de Trivy y `npm audit`.
2. Actualizar en una rama, ejecutar las pruebas y abrir un Pull Request.

## Tipos de mantenimiento

| Tipo | Ejemplo en el proyecto |
|---|---|
| Correctivo | Verificación por código al fallar la de enlace |
| Preventivo | Respaldos, limpieza y chequeo de salud |
| Adaptativo | Pasarela de pago y nuevas universidades |
| Perfectivo | Afinidad por carrera afín y cercanía de sedes |
