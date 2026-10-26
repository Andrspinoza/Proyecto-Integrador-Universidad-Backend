# ¿Qué sale? — Backend

API REST del **Sistema de Conexión y Organización de Meetups Académicos y Sociales para Estudiantes Universitarios**. Proyecto del Curso Integrador I (UTP, 2026-2).

## Stack

Java 21 · Spring Boot 4.1.1 · Spring Security (BCrypt + JWT) · Spring Data JPA · MySQL 8 · Maven · springdoc (Swagger).

## Arquitectura

MVC con capa DAO, principios SOLID y desarrollo guiado por pruebas (TDD).

```
controller   recibe las peticiones HTTP y delega
service      reglas de negocio (interfaces + impl)
dao          acceso a datos tras una interfaz (+ dao.jpa)
model        entidades y enumeraciones
dto          objetos que viajan por la API
mapper       conversión entre modelo y DTO
security     autenticación, JWT y autorización
config       configuración de la aplicación
exception    excepciones y manejo de errores
util         utilidades
```

- **MVC:** los controladores REST reciben la petición, los servicios aplican las reglas y el modelo guarda el estado; el frontend Angular es la vista.
- **DAO:** cada servicio depende de una interfaz `XxxDao`; la implementación con Spring Data vive aparte en `dao.jpa`.
- **SOLID:** un servicio por caso de uso, dependencias hacia interfaces y DAO pequeños.
- **TDD:** cada regla nace con su prueba; en el historial, `test(...)` en rojo aparece antes que `feat(...)`.

## Requisitos

- JDK 21
- MySQL 8 en `localhost:3306`

## Variables de entorno

| Variable | Obligatoria | Uso |
|---|---|---|
| `JWT_SECRET` | sí | Secreto para firmar los tokens; mínimo 32 caracteres. La aplicación no arranca sin él. |
| `DB_PASSWORD` | sí | Contraseña del usuario de MySQL. |
| `DB_USERNAME` | no | Usuario de MySQL; por defecto `root`. |
| `DB_PORT` | no | Puerto de MySQL; por defecto `3306`. |
| `CORS_ORIGENES` | no | Orígenes permitidos; por defecto `http://localhost:4200`. |

Ninguna contraseña ni clave se guarda en el repositorio.

## Cómo ejecutarlo

```bash
export JWT_SECRET="una-clave-larga-de-al-menos-32-caracteres"
export DB_PASSWORD="la-clave-de-tu-mysql"
./mvnw spring-boot:run
```

La base `quesale` se crea sola. Con la propiedad `app.sembrar-datos=true` (activa por defecto) se cargan las universidades de Lima y los catálogos de intereses y habilidades la primera vez.

- Swagger: <http://localhost:8080/swagger-ui.html>
- Documento OpenAPI: <http://localhost:8080/v3/api-docs>

## Pruebas

```bash
./mvnw clean test
```

Las pruebas usan H2 en memoria. Cubren los DAO, los servicios con Mockito y los endpoints con MockMvc y seguridad real.

## Javadoc

```bash
./mvnw javadoc:javadoc
```

El sitio se genera en `target/reports/apidocs`.

## Endpoints

Todos requieren el encabezado `Authorization: Bearer <token>`, salvo los marcados como públicos.

| Método y ruta | Descripción |
|---|---|
| `POST /api/v1/auth/registro` | Registro con correo institucional (público) |
| `POST /api/v1/auth/login` | Inicio de sesión (público) |
| `GET /api/v1/auth/yo` | Usuario autenticado |
| `GET /api/v1/universidades` | Universidades disponibles (público) |
| `GET /api/v1/catalogos/intereses` · `/habilidades` | Catálogos para el perfil |
| `GET · PUT /api/v1/perfil/yo` | Perfil propio |
| `GET /api/v1/estudiantes/{id}/perfil` | Perfil de otro estudiante (vista reducida si es privado) |
| `GET /api/v1/estudiantes` | Búsqueda por universidad, carrera, ciclo, interés y habilidad |
| `POST · GET /api/v1/meetups` | Crear y listar meetups |
| `GET /api/v1/meetups/mios` | Meetups que organizo |
| `GET · PUT /api/v1/meetups/{id}` | Consultar y modificar (solo el organizador modifica) |
| `POST /api/v1/meetups/{id}/cancelar` | Cancelar (solo el organizador) |
| `POST /api/v1/meetups/{id}/participaciones` | Solicitar participar |
| `DELETE /api/v1/meetups/{id}/participaciones/yo` | Retirarme |
| `GET /api/v1/meetups/{id}/participantes` | Participantes (solo el organizador) |
| `GET /api/v1/meetups/{id}/participantes/exportar` | Excel de participantes (solo el organizador) |
| `POST /api/v1/participaciones/{id}/aprobar` · `/rechazar` | Resolver una solicitud (solo el organizador) |
| `GET /api/v1/participaciones/mias` | Meetups en los que participo |
| `POST · GET /api/v1/conexiones` | Enviar solicitud y listar contactos |
| `GET /api/v1/conexiones/recibidas` · `/enviadas` | Solicitudes pendientes |
| `POST /api/v1/conexiones/{id}/aceptar` · `/rechazar` · `/cancelar` | Responder o cancelar |

## Seguridad

- Contraseñas con hash BCrypt; nunca se devuelven ni se registran.
- Token JWT firmado con HS256, sesión sin estado y roles `ESTUDIANTE` y `ADMINISTRADOR`.
- Respuesta idéntica ante cualquier credencial inválida.
- El correo debe pertenecer al dominio de la universidad elegida.
- La autorización se aplica en el servidor: solo el organizador modifica, cancela, resuelve solicitudes y exporta.
- Los perfiles privados solo muestran nombre y universidad a otros estudiantes.
- Las celdas del Excel que podrían interpretarse como fórmula se neutralizan.
- CORS limitado a los orígenes configurados.

## Librerías

| Librería | Uso |
|---|---|
| Logback | `logback-spring.xml`: consola, archivo rotativo, registro de auditoría e id de petición |
| Guava | `Preconditions` en el JWT y el Excel; `ImmutableList` en las respuestas |
| Apache Commons | `commons-lang3` (`StringUtils`) y `commons-collections4` (`CollectionUtils`) |
| Apache POI | Exportación de participantes a `.xlsx` |

## Repositorios

- Backend: este repositorio.
- Frontend: `Proyecto-Integrador-Universidad-Frontend`.
