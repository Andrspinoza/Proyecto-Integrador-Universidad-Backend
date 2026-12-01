# Documentación del proyecto final

Material para el informe y la sustentación. Cada archivo responde a un criterio de la rúbrica y
explica qué se hizo, cómo se hizo y cómo se usa.

| Criterio de la rúbrica | Puntos | Archivo |
|---|---|---|
| Pruebas de software y seguridad | 2 | [pruebas.md](pruebas.md) · [seguridad.md](seguridad.md) |
| Despliegue del proyecto | 2 | [despliegue.md](despliegue.md) |
| Monitoreo del proyecto | 5 | [monitoreo.md](monitoreo.md) |
| Mantenimiento del proyecto | 5 | [mantenimiento.md](mantenimiento.md) |
| Construcción del producto final | 4 | [producto.md](producto.md) · [arquitectura.md](arquitectura.md) |
| Sustentación oral | 2 | [sustentacion.md](sustentacion.md) |

## Anexos del informe

| Anexo | Dónde |
|---|---|
| Diagramas de arquitectura (MVC, SOLID, DAO) | [arquitectura.md](arquitectura.md) |
| Documentación de código | [arquitectura.md](arquitectura.md) y Swagger (`/swagger-ui.html`) |
| Informes de pruebas de software y seguridad | [pruebas.md](pruebas.md) y [seguridad.md](seguridad.md) |
| Planes de despliegue, monitoreo y mantenimiento | [despliegue.md](despliegue.md), [monitoreo.md](monitoreo.md), [mantenimiento.md](mantenimiento.md) |
| Referencias bibliográficas | [referencias.md](referencias.md) |

## Datos rápidos

| Dato | Valor al 1-dic-2026 |
|---|---|
| Aplicación en línea | https://que-sale.me |
| API documentada | https://que-sale.me/swagger-ui.html |
| Backend | Java 21 · Spring Boot 4.1.1 · Maven · MySQL 8 |
| Frontend | Angular 21 · Tailwind CSS 4 |
| Endpoints REST | 76 |
| Tablas | 21 |
| Pruebas backend | 738 ejecutadas, 0 fallos, 1 omitida |
| Cobertura backend (JaCoCo) | 93,1 % de líneas · 90,3 % de instrucciones · 78,5 % de ramas |
| Pruebas frontend | 77 ejecutadas, 0 fallos |

## Qué corre en el servidor y qué está configurado

Para no afirmar de más en el informe o en la sustentación:

- **Corriendo en el servidor:** la aplicación (frontend, API y MySQL en Docker detrás de Nginx) y el
  respaldo previo a cada despliegue.
- **Implementado en el repositorio y listo para activar:** Prometheus, Grafana, alertas y las tareas
  programadas de respaldo, verificación, salud y limpieza.
