# Producto final

## Problema y solución

Los universitarios, sobre todo entre sedes y universidades distintas, tienen pocas formas seguras
de conocer gente afín y convertirlo en un plan presencial. ¿Qué sale? es una plataforma solo para
estudiantes con correo institucional verificado.

## Alcance entregado

| Función | Detalle |
|---|---|
| Registro y acceso | Correo institucional, código de verificación, JWT, recuperación de contraseña |
| Perfil | Nombre real, carrera, ciclo, sede, intereses, habilidades, foto, privacidad |
| Descubrir | Sugerencias de todas las universidades con porcentaje y explicación de afinidad |
| Conexiones | Solicitar, aceptar, rechazar; aviso de match en tiempo real |
| Mensajes y llamadas | Chat en tiempo real, voz y video |
| Comunidades | Publicaciones, chat grupal y miembros |
| Planes presenciales | Para dos o grupales, con cupo, solicitudes e invitaciones |
| Moderación | Bloquear y reportar |
| Premium | Campus por 30 días con tarjeta o Yape (Culqi en modo de pruebas) |

## Afinidad

| Concepto | Puntos |
|---|---|
| Interés en común | 8 cada uno, hasta 5 |
| Habilidad en común | 2 cada una, hasta 5 |
| Misma carrera / carrera de la misma área | 25 / 15 |
| Ciclo igual, a 1 o a 2 ciclos | 15 / 10 / 5 |
| Misma sede / misma zona / misma ciudad | 10 / 7 / 3 |

El género de interés ordena las sugerencias, no las excluye.

## Buenas prácticas

| Práctica | Evidencia |
|---|---|
| Control de versiones | Git, ramas `main` y `dev`, Pull Requests |
| Integración continua | GitHub Actions con pruebas, seguridad y validación de infraestructura |
| Patrones y principios | Ver [arquitectura.md](arquitectura.md) |
| Librerías | Spring Boot, Spring Data JPA, Spring Security (BCrypt), Nimbus JWT, springdoc, Angular, Tailwind, STOMP, Vitest |
| Documentación de la API | Swagger generado desde el código |
| Pruebas | Ver [pruebas.md](pruebas.md) |
