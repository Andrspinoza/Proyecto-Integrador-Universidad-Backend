# ¿Qué sale? — Backend

API REST del **Sistema de Conexión y Organización de Meetups Académicos y Sociales para Estudiantes Universitarios**. Proyecto del Curso Integrador I (UTP, 2026-2).

## Stack

Java 21 · Spring Boot · Spring Security (BCrypt + JWT) · Spring Data JPA · MySQL 8 · Maven.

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

## Cómo ejecutarlo

Se completa a medida que se incorporan los módulos.

## Repositorios

- Backend: este repositorio.
- Frontend: `Proyecto-Integrador-Universidad-Frontend`.
