# ¿Qué sale? — API

> **Estudiar, conocerse… o lo que salga.**

**Sistema de Conexión y Organización de Meetups Académicos y Sociales para Estudiantes
Universitarios.** Plataforma web exclusiva para alumnos universitarios, con correo
institucional verificado, que permite descubrir estudiantes con gustos afines, conectar y
convertir esa afinidad en un plan presencial.

Este repositorio contiene la **API REST** (Spring Boot). El frontend Angular está en
[Proyecto-Integrador-Universidad-Frontend](https://github.com/Andrspinoza/Proyecto-Integrador-Universidad-Frontend).

---

## Qué permite hacer

| Funcionalidad | Descripción |
|---|---|
| Acceso universitario | Cuenta con correo de una universidad admitida, verificado con un código de 6 dígitos |
| Sesión | Autenticación con JWT y contraseñas con BCrypt |
| Perfil | Nombre real, carrera, ciclo, sede, intereses, habilidades, foto y visibilidad |
| Descubrir | Sugerencias de todas las universidades ordenadas por preferencia y afinidad |
| Conexiones | Solicitud y aceptación (*match*) |
| Mensajes | Chat privado en tiempo real entre estudiantes conectados |
| Llamadas | Voz y video con WebRTC entre estudiantes conectados |
| Planes presenciales | Para dos o grupales, con fecha, lugar y cupo |
| Comunidades | Publicaciones y chat en tiempo real de cada comunidad |
| Moderación | Reportes y bloqueo entre estudiantes |
| Premium | Campus por 30 días con Culqi (tarjeta o Yape), en modo de pruebas |

---

## Arquitectura

Diseño por capas guiado por el dominio, con CQRS en la capa de aplicación.

```text
  interfaces  ──►  application  ──►  domain  ◄──  infrastructure
  (REST, WS)       (casos de uso)    (reglas)      (JPA · MySQL · correo · pagos)
```

| Capa | Responsabilidad |
|---|---|
| `interfaces` | Controllers REST, recursos (DTO) y assemblers |
| `application` | Comandos, consultas y sus manejadores |
| `domain` | Agregados, entidades, objetos de valor, eventos y contratos de repositorio |
| `infrastructure` | Entidades JPA, repositorios Spring Data, mappers, adapters y servicios externos |

Módulos: `iam`, `profiles`, `connections`, `meetups`, `messaging`, `communities`,
`moderation`, `subscriptions`, `calls` y `notifications`, más el núcleo compartido `shared`.

---

## Tecnologías

| Área | Tecnología |
|---|---|
| Backend | Java 21 · Spring Boot 4.1.1 · Spring Web MVC · Spring Data JPA · Spring Security |
| Tiempo real | WebSocket con STOMP · WebRTC |
| Base de datos | MySQL 8 · H2 (pruebas) |
| API | Swagger / OpenAPI |
| Pruebas | JUnit 5 · Mockito · `@DataJpaTest` · MockMvc · Postman |
| Infraestructura | Docker · Nginx · GitHub Actions · Terraform · Ansible |

---

## Cómo ejecutarlo

**Requisitos:** JDK 21, MySQL 8 (instalado o con Docker) y Git.

```bash
git clone https://github.com/Andrspinoza/Proyecto-Integrador-Universidad-Backend.git
cd Proyecto-Integrador-Universidad-Backend
./mvnw test
docker compose up -d
JWT_SECRET="una-clave-local-de-al-menos-32-caracteres" ./mvnw spring-boot:run
```

En Windows se usa `mvnw.cmd`. Las pruebas no necesitan MySQL. Si la contraseña de tu MySQL no
es `root`, pásala en `DB_PASSWORD`.

| Recurso | URL |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI | http://localhost:8080/v3/api-docs |

Para levantar la API sin MySQL y con datos de ejemplo, ver [`scripts/dev`](scripts/dev/README.md).

---

## Documentación

| Archivo | Contenido |
|---|---|
| [`docs/README.md`](docs/README.md) | Índice del proyecto final: pruebas, seguridad, despliegue, monitoreo y mantenimiento |
| [`infra/README.md`](infra/README.md) | Despliegue y servidores |
| [`docs/autenticacion-jwt.md`](docs/autenticacion-jwt.md) | Autenticación |
| [`docs/api`](docs/api) | Colecciones de Postman |

---

## Cómo trabajamos

- Ramas `main` y `dev`. Los cambios entran a `main` con Pull Request y *merge commit*.
- Un commit por cambio lógico, en español.

Proyecto académico. No es un sistema oficial de ninguna universidad.
