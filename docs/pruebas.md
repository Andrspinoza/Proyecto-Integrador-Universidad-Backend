# Pruebas de software

## Conceptos aplicados

| Tipo | Qué comprueba | Herramienta | Clases |
|---|---|---|---|
| Unitarias de dominio | Reglas de negocio sin base de datos ni servidor | JUnit 5 | 32 |
| De aplicación | Casos de uso con repositorios en memoria o simulados | JUnit 5 · Mockito | 36 |
| De persistencia | Entidades, consultas y adapters sobre H2 | `@DataJpaTest` | 16 usan la anotación |
| De interfaz | Peticiones HTTP, validaciones y códigos de respuesta | MockMvc | 20 usan MockMvc |
| De integración | La aplicación completa arrancada | `@SpringBootTest` | 8 usan la anotación |
| De frontend | Reglas, servicios y componentes | Vitest | 14 archivos |

Se sigue la pirámide de pruebas: muchas pruebas rápidas de dominio y aplicación, menos de
integración.

## Cómo ejecutarlas

```bash
./mvnw clean test
```

El informe de cobertura queda en `target/site/jacoco/index.html`.

En el frontend:

```bash
npm ci
npm test -- --watch=false
```

## Resultados (1-dic-2026)

| Parte | Ejecutadas | Fallos | Omitidas |
|---|---|---|---|
| Backend | 738 | 0 | 1 (requiere un MySQL real) |
| Frontend | 77 | 0 | 0 |

| Cobertura del backend | Porcentaje |
|---|---|
| Líneas | 93,1 % (3595 de 3863) |
| Instrucciones | 90,3 % |
| Ramas | 78,5 % |

## Ejemplos para el informe

| Prueba | Qué demuestra |
|---|---|
| `PremiumPaymentCommandHandlerTest` | Un pago rechazado no activa el plan; pagar de nuevo suma 30 días |
| `CulqiPaymentGatewayTest` | La llamada a la pasarela contra un servidor falso local |
| `EmailVerificationTest` | El código vence y se bloquea tras 5 intentos |
| `AffinityCalculatorTest` | Puntaje por intereses, carrera afín y cercanía de sedes |
| `CommunityChatHandlersTest` | Quien no es miembro no puede leer ni escribir en el chat |
| `MonitoringEndpointsTest` | La salud y las métricas responden solo en el puerto de gestión |
| `ApplicationStartupTest` | La aplicación completa arranca |

## Integración continua

GitHub Actions ejecuta las pruebas en cada Pull Request y en cada cambio de `main`
(`.github/workflows/ci.yml`). Un cambio con pruebas en rojo no se fusiona. El informe de cobertura
se guarda como artefacto de cada ejecución.

## Pruebas manuales

Las colecciones de Postman están en [`api`](api) y la API se puede probar desde Swagger.
