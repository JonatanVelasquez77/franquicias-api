# API de franquicias

Prueba técnica desarrollada con Spring Boot. Este repositorio se construye por etapas; el estado actual y la forma de comprobar cada etapa están en [docs/PLAN.md](docs/PLAN.md).

## Estado actual

**Etapa 1: proyecto base.** Está creada la estructura oficial de Spring Boot 4.2.0 con Java 21, Maven Wrapper y dependencias para API REST, validación, JPA y MySQL. Los endpoints y la configuración de base de datos todavía no están implementados.

## Requisitos para desarrollo local

- Git.
- JDK 21 para ejecutar Maven localmente. Maven no necesita instalación adicional porque el repositorio incluye `mvnw` y `mvnw.cmd`.
- Docker con Docker Compose para la etapa de ejecución integral, que se incorporará más adelante.

En Windows, comprueba Java con `java -version` y usa `mvnw.cmd`. En Linux o macOS, usa `./mvnw`. La guía completa de arranque se agregará cuando estén implementados la base de datos y los endpoints.

## Seguimiento

Cada etapa se registrará en Git y tendrá una comprobación concreta. Consulta [docs/PLAN.md](docs/PLAN.md) antes de avanzar. Nunca se deben subir credenciales, contraseñas ni archivos `.env` al repositorio público.
