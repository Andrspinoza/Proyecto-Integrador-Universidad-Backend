# Arquitectura

## Vista general

```mermaid
flowchart LR
  U[Navegador<br/>Angular] -->|HTTPS REST| N[Nginx]
  U <-->|WebSocket STOMP| N
  N --> A[API Spring Boot]
  A --> DB[(MySQL 8)]
  A -->|SMTP| M[Correo]
  A -->|HTTPS| P[Culqi]
  U <-.->|WebRTC audio y video| U2[Otro navegador]
```

## Capas

La API está organizada por módulos y, dentro de cada uno, en cuatro capas (diseño guiado por el
dominio, con CQRS en la capa de aplicación).

```mermaid
flowchart TD
  I[interfaces<br/>controllers, recursos, assemblers] --> AP[application<br/>comandos, consultas, manejadores]
  AP --> D[domain<br/>agregados, reglas, contratos de repositorio]
  INF[infrastructure<br/>JPA, adapters, correo, pagos, seguridad] --> D
```

El dominio no depende de Spring ni de JPA.

## Módulos

| Módulo | Responsabilidad |
|---|---|
| `iam` | Universidades, cuentas, JWT, verificación de correo, recuperación de contraseña |
| `profiles` | Estudiante, perfil, intereses, habilidades, foto, afinidad |
| `connections` | Solicitudes de conexión y admiradores |
| `messaging` | Chat privado |
| `communities` | Comunidades, publicaciones y chat grupal |
| `meetups` | Planes presenciales |
| `moderation` | Reportes y bloqueos |
| `subscriptions` | Planes y pagos |
| `calls` | Señalización de llamadas |
| `notifications` | Avisos de match |
| `shared` | Excepciones, eventos, errores REST y WebSocket |

## Relación con MVC

| MVC | En este proyecto | Ejemplo |
|---|---|---|
| Modelo | Capas `domain` y `application` | `Student`, `CreateStudentCommandHandler` |
| Vista | Aplicación Angular y recursos JSON de la API | `descubrir.ts`, `StudentResource` |
| Controlador | `interfaces/controllers` | `StudentsController` |

## Relación con DAO

El acceso a datos se separa del negocio con el patrón repositorio, que cumple el papel del DAO:

| Pieza | Función | Ejemplo |
|---|---|---|
| Contrato en el dominio | Qué operaciones de datos necesita el negocio | `StudentRepository` |
| Adapter en infraestructura | Implementa el contrato | `StudentRepositoryAdapter` |
| Repositorio Spring Data | Consultas a la base | `StudentJpaRepository` |
| Entidad JPA y mapper | Tabla y conversión a dominio | `StudentJpaEntity`, `StudentPersistenceMapper` |

```mermaid
classDiagram
  class StudentRepository {
    <<interface>>
    +save(Student) Student
    +findById(Long) Optional
  }
  StudentRepository <|.. StudentRepositoryAdapter
  StudentRepositoryAdapter --> StudentJpaRepository
  StudentRepositoryAdapter --> StudentPersistenceMapper
  CreateStudentCommandHandler --> StudentRepository
```

## SOLID en el código

| Principio | Ejemplo |
|---|---|
| Responsabilidad única | Cada manejador atiende un caso de uso (`PremiumPaymentCommandHandler` solo cobra) |
| Abierto / cerrado | Un nuevo medio de pago es otra implementación de `PaymentGateway` |
| Sustitución de Liskov | Las pruebas usan implementaciones en memoria de los repositorios sin cambiar el negocio |
| Segregación de interfaces | Fachadas pequeñas entre módulos (`ProfilesContextFacade`, `ModerationContextFacade`) |
| Inversión de dependencias | La aplicación depende de interfaces; `CulqiPaymentGateway` se inyecta en la infraestructura |

## Otros patrones

| Patrón | Dónde |
|---|---|
| Repositorio / Adapter | Persistencia de todos los módulos |
| Fachada | Comunicación entre módulos |
| Eventos de dominio | Registro de estudiante, mensaje enviado, conexión aceptada |
| Objeto de valor | `FullName`, `EmailDomain`, `VerificationCode` |
| DTO y assembler | Ningún endpoint devuelve entidades |

## Base de datos

21 tablas: `universities`, `students`, `auth_accounts`, `email_verifications`,
`password_resets`, `profiles`, `interests`, `skills`, `student_photos`, `connections`, `messages`,
`communities`, `memberships`, `community_posts`, `community_chat_messages`, `meetups`,
`participations`, `reports`, `blocks`, `subscriptions` y `premium_payments`.

El diagrama entidad-relación se obtiene con ingeniería inversa en MySQL Workbench.
