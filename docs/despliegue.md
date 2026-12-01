# Despliegue

## Cómo está desplegada la aplicación

```mermaid
flowchart LR
  U[Navegador] -->|HTTPS| C[Cloudflare]
  C -->|túnel cifrado| N[Nginx]
  N -->|archivos| F[Angular compilado]
  N -->|/api y /ws| A[API Spring Boot<br/>contenedor Docker]
  A --> DB[(MySQL 8<br/>contenedor Docker)]
```

| Elemento | Detalle |
|---|---|
| Servidor | VPS Linux (Ubuntu) con Docker |
| HTTPS | Cloudflare con túnel: el servidor no abre puertos web |
| Servidor web | Nginx: sirve Angular y reenvía `/api`, `/ws` y Swagger |
| API | `.jar` con Tomcat embebido sobre Java 21, publicado solo en la interfaz local |
| Base de datos | MySQL 8 en un contenedor con volumen persistente |
| Configuración | Archivo de entorno en el servidor, fuera del repositorio |

## Compilación con Maven

```bash
./mvnw clean test
./mvnw -DskipTests package
```

El resultado es `target/quesale-api-*.jar`. El `Dockerfile` lo hace en dos etapas: compila con el
JDK y ejecuta con el JRE usando un usuario sin privilegios.

## Variables de entorno

| Variable | Uso |
|---|---|
| `DB_HOST`, `DB_PORT`, `DB_USERNAME`, `DB_PASSWORD` | Conexión a MySQL |
| `JWT_SECRET` | Firma de sesiones (32 caracteres como mínimo, obligatoria) |
| `CORS_ALLOWED_ORIGINS`, `WS_ALLOWED_ORIGINS` | Dominios del frontend |
| `SPRING_MAIL_HOST`, `SPRING_MAIL_USERNAME`, `SPRING_MAIL_PASSWORD`, `MAIL_FROM` | Correo |
| `EMAIL_VERIFICATION_REQUIRED` | Exigir correo verificado |
| `CULQI_SECRET_KEY`, `CULQI_PUBLIC_KEY` | Pagos |
| `SEED_UNIVERSITIES` | Crear universidades y catálogos iniciales |

## Pasos de un despliegue

1. Fusionar el cambio en `main` con las pruebas en verde.
2. Compilar el `.jar`.
3. Respaldar la base de datos.
4. Reemplazar el contenedor de la API con la nueva versión.
5. Esperar la respuesta de salud; si no responde en 3 minutos, volver a la versión anterior.

El script `infra/deploy/quesale-deploy-api.sh` hace los pasos 3 a 5 de forma automática, verifica
la suma SHA-256 del archivo recibido y conserva las últimas 5 versiones.

## Despliegue con Docker Compose

`infra/monitoring/docker-compose.yml` levanta la aplicación completa con su monitoreo:

```bash
cp infra/monitoring/.env.example infra/monitoring/.env
docker compose -f infra/monitoring/docker-compose.yml up -d --build
```

## Infraestructura como código

| Carpeta | Contenido |
|---|---|
| `infra/terraform` | Servidores y registros DNS |
| `infra/ansible` | Preparación del sistema, red privada WireGuard y K3s |
| `infra/k8s` | Manifiestos de la API, MySQL y respaldo diario |

Sirven para crecer a un clúster de tres servidores. El CI valida su sintaxis en cada cambio.
