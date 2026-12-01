# Seguridad

## Conceptos y herramientas de pruebas de seguridad

| Tipo | Qué busca | Herramienta usada o propuesta |
|---|---|---|
| Análisis de dependencias (SCA) | Librerías con vulnerabilidades conocidas | `npm audit`, Trivy |
| Revisión de contenedores | Vulnerabilidades del sistema y librerías de la imagen | Trivy en el CI |
| Búsqueda de secretos | Claves subidas por error | Trivy (`secret`) |
| Revisión de configuración | Errores en Dockerfile, Kubernetes y Terraform | Trivy (`config`) |
| Pruebas funcionales de seguridad | Autorización y validaciones | JUnit y MockMvc |
| Análisis dinámico (DAST) | Fallos sobre la aplicación corriendo | OWASP ZAP (propuesta) |

Como referencia se usa el OWASP Top 10.

## Medidas implementadas

| Riesgo (OWASP) | Medida |
|---|---|
| Control de acceso roto | La identidad sale del token: el servidor reemplaza el identificador del estudiante, así el cliente no puede suplantarlo. Las acciones de administración responden 403 |
| Fallas criptográficas | Contraseñas con BCrypt; tokens JWT HS256 de 1 hora; de los códigos de verificación se guarda solo el hash |
| Fallas de identificación | Correo institucional verificado con código de 6 dígitos (15 minutos, 5 intentos); límite de 30 peticiones por dirección cada 5 minutos en rutas sensibles y bloqueo tras 8 fallos por correo en 15 minutos |
| Inyección | Consultas con Spring Data JPA (parámetros enlazados) y validación de entradas con Bean Validation |
| Diseño inseguro | Los datos de tarjeta van directo a Culqi: nunca pasan por la API |
| Mala configuración | Claves en variables de entorno; endpoints de gestión en un puerto aparte; contenedor sin usuario root; cabeceras de seguridad en Nginx |
| Subida de archivos | Fotos de hasta 1 MB, tipo verificado por su contenido y servidas con `nosniff` |

### Cabeceras de Nginx

`infra/nginx/quesale-web.conf` envía `X-Content-Type-Options`, `X-Frame-Options`,
`Referrer-Policy`, `Strict-Transport-Security` y `Permissions-Policy`, y oculta la versión del
servidor.

## Revisiones automáticas en el CI

El trabajo `seguridad` de `.github/workflows/ci.yml`:

1. Construye la imagen Docker.
2. Informa las vulnerabilidades altas y críticas con Trivy.
3. Falla si hay una vulnerabilidad crítica con corrección disponible.
4. Falla si encuentra un secreto en el repositorio.
5. Informa errores de configuración.

## Reporte: dependencias del frontend (1-dic-2026)

| Momento | Críticas | Altas y moderadas | En dependencias de producción |
|---|---|---|---|
| Antes de corregir | 1 | 14 | 0 |
| Después de `npm audit fix` | 0 | 12 (1 alta, 11 moderadas) | 0 |

Las 12 restantes están en herramientas de desarrollo (`@angular/cli`, `@angular/build` y sus
dependencias): no forman parte de lo que se publica. Corregirlas exige cambiar de versión mayor.

## Reporte: revisión de la imagen Docker con Trivy (1-dic-2026)

| Librería | Versión con fallas | Hallazgos | Versión corregida |
|---|---|---|---|
| `tomcat-embed-core` | 11.0.24 | 4 críticos (CVE-2026-65182, 65637, 65905, 68525) | 11.0.25 |
| `jackson-core` y `jackson-databind` 2 | 2.21.5 | Altos (CVE-2026-89407, 89425, 68497, 91776, 91777) | 2.21.7 |
| `jackson-core` y `jackson-databind` 3 | 3.1.5 | Los mismos cinco | 3.1.7 |
| Sistema operativo de la imagen | Ubuntu | 0 | — |

En total, 14 hallazgos: 4 críticos y 10 altos. La primera ejecución del CI falló por los
críticos; se corrigieron las versiones en `pom.xml` y se repitieron las pruebas (738, sin fallos).

## Observaciones levantadas

| Hallazgo | Riesgo | Corrección |
|---|---|---|
| El correo de la universidad abría el enlace de verificación automáticamente y la cuenta quedaba verificada sin el usuario | Registro sin comprobar al dueño del correo | Se reemplazó el enlace por un código de 6 dígitos que el usuario escribe |
| El nombre aceptaba cualquier texto | Perfiles falsos o ilegibles | Validación de nombre y apellido en el dominio y en el formulario |
| La configuración imprimía todas las consultas SQL | Exposición de datos en los registros | Se desactivó `show-sql` |
| Dependencia de desarrollo con vulnerabilidad crítica | Riesgo en la máquina de desarrollo y en el CI | `npm audit fix` |

## Riesgos aceptados

| Riesgo | Motivo | Mitigación posible |
|---|---|---|
| El límite de intentos vive en memoria | Hay una sola copia de la API | Moverlo a un almacén compartido si se agregan copias |
| El token se guarda en `sessionStorage` | La API es consumida por una aplicación de una sola página | Cookie `HttpOnly` y política CSP |
| El esquema se actualiza con `ddl-auto` | Simplicidad del proyecto | Migraciones versionadas |
