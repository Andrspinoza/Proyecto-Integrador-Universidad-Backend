# Monitoreo

## Qué se implementó

| Requisito | Cómo se hizo |
|---|---|
| Logs estructurados con niveles | Registros en formato JSON (ECS) con niveles `INFO`, `WARN` y `ERROR`, archivo con rotación y un identificador por petición |
| Herramienta de rendimiento y salud | Spring Boot Actuator, Micrometer, Prometheus, Grafana y node-exporter |
| Métricas clave | 12 paneles en Grafana |
| Plan de monitoreo | Este documento |

```mermaid
flowchart LR
  A[API<br/>Actuator :9091] -->|métricas cada 15 s| P[Prometheus]
  S[node-exporter<br/>servidor] --> P
  P --> G[Grafana<br/>paneles]
  P --> R[Reglas de alerta]
  A -->|JSON| L[Archivo de logs]
```

## Logs

`RequestLogFilter` registra cada petición con método, ruta, estado y duración:

| Resultado | Nivel |
|---|---|
| Respuestas correctas | `INFO` |
| Errores del cliente (4xx) | `WARN` |
| Errores del servidor (5xx) | `ERROR` |

Cada petición lleva un identificador (`X-Request-Id`) que se devuelve en la respuesta y aparece en
todos sus registros. No se registran contraseñas, tokens ni parámetros de la URL.

| Ajuste | Valor |
|---|---|
| Formato JSON | `LOGGING_STRUCTURED_FORMAT_CONSOLE=ecs` y `LOGGING_STRUCTURED_FORMAT_FILE=ecs` |
| Nivel de la aplicación | `LOG_LEVEL` (por defecto `INFO`) |
| Rotación | 10 MB por archivo, 14 días, 200 MB en total |

## Salud

Actuator publica en el puerto de gestión `9091`, que no pasa por Nginx:

| Ruta | Uso |
|---|---|
| `/actuator/health` | Estado general, base de datos y disco |
| `/actuator/health/liveness` y `/readiness` | Para el orquestador |
| `/actuator/metrics` | Métricas disponibles |
| `/actuator/prometheus` | Métricas para Prometheus |

## Métricas clave

| Panel | Para qué sirve |
|---|---|
| API activa | Saber si la API responde |
| Peticiones por segundo | Carga |
| Errores 5xx por segundo | Estabilidad |
| Tiempo de respuesta p95 | Experiencia del usuario |
| Memoria de Java en uso | Fugas y dimensionamiento |
| Conexiones activas a la base | Saturación de la base de datos |
| CPU del servidor y disco libre | Recursos |
| Registros por hora | Crecimiento |
| Inicios de sesión fallidos por hora | Posibles ataques |
| Mensajes enviados por hora | Uso de la función principal |
| Pagos aprobados por día | Ingresos |

Además, el frontend mide el uso de las pantallas con PostHog cuando se configura su clave.

## Alertas

Definidas en `infra/monitoring/alertas.yml`:

| Alerta | Condición | Severidad | Qué hacer |
|---|---|---|---|
| `ApiCaida` | Sin respuesta 1 minuto | Crítica | Revisar los logs y el contenedor |
| `ErroresDelServidor` | Más de 5 % de errores 5 minutos | Alta | Buscar `ERROR` por identificador |
| `RespuestaLenta` | p95 mayor a 1 segundo 5 minutos | Media | Revisar base de datos y memoria |
| `BaseSinConexiones` | Peticiones esperando conexión | Alta | Revisar consultas lentas |
| `DiscoCasiLleno` | Menos de 15 % libre | Alta | Ejecutar la limpieza |

## Cómo activarlo

```bash
cp infra/monitoring/.env.example infra/monitoring/.env
docker compose -f infra/monitoring/docker-compose.yml up -d --build
```

| Herramienta | Dirección (en el servidor) |
|---|---|
| Grafana | http://127.0.0.1:3000, usuario `admin` |
| Prometheus y alertas | http://127.0.0.1:9090/alerts |

Los puertos escuchan solo en el servidor. Desde fuera se entra con un túnel SSH:

```bash
ssh -L 3000:127.0.0.1:3000 usuario@servidor
```

## Plan de revisión

| Frecuencia | Actividad | Responsable |
|---|---|---|
| Diaria | Alertas activas y errores del día | Responsable de turno |
| Semanal | Tiempo de respuesta, memoria y disco | Líder técnico |
| Mensual | Uso, crecimiento y ajuste de umbrales | Equipo |
