# Guion de la sustentación (unos 10 minutos)

Todos participan. Cada parte vincula lo hecho con un concepto del curso.

| Min | Tema | Qué mostrar | Concepto |
|---|---|---|---|
| 1 | Contexto y problema | Quién sufre el problema | Análisis de contexto |
| 1 | Alternativas y solución | Por qué una plataforma solo universitaria | Alternativas de solución |
| 2 | Arquitectura | Diagrama, capas, MVC, repositorio como DAO, SOLID | Diseño de la solución |
| 2 | Demostración | Registro, Descubrir, conexión, chat, comunidad | Producto construido |
| 1 | Pruebas y seguridad | Resultados, cobertura, observaciones levantadas | Testing y seguridad |
| 1 | Despliegue | Diagrama del servidor y pasos | Despliegue con Maven y servidores |
| 1 | Monitoreo | Logs, salud, paneles y alertas | Monitoreo |
| 1 | Mantenimiento | Tareas cron, respaldos y restauración | Mantenimiento |

## Preguntas probables

| Pregunta | Idea de respuesta |
|---|---|
| ¿Dónde está el DAO? | En los repositorios: el contrato en el dominio y el adapter en la infraestructura |
| ¿Por qué capas? | Para probar las reglas sin base de datos y cambiar piezas sin tocar el negocio |
| ¿Cómo saben quién hace la petición? | Por el token JWT; el servidor no confía en datos del cliente |
| ¿Qué pasa si la API se cae? | El chequeo de salud la reinicia y quedan los registros |
| ¿Cómo recuperan datos? | Con el respaldo diario y el script de restauración |
| ¿Dónde se guardan las tarjetas? | En ninguna parte del sistema: las recibe Culqi |
