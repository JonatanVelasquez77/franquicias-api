# API de franquicias

Prueba técnica desarrollada con Spring Boot. Este repositorio se construye por etapas; el estado actual y la forma de comprobar cada etapa están en [docs/PLAN.md](docs/PLAN.md).

## Estado actual

**Etapa 2: datos y persistencia.** Están creadas las entidades, la migración inicial de MySQL y la configuración por variables de entorno. También están preparados los contenedores de la API y MySQL. Los endpoints de negocio corresponden a la etapa 3 y todavía no están implementados.

## Requisitos para desarrollo local

- Git.
- Docker Desktop en modo de contenedores Linux, con Docker Compose, para ejecutar API y MySQL juntos.
- JDK 21 solo si deseas compilar o ejecutar las pruebas fuera de Docker. Maven no necesita instalación adicional porque el repositorio incluye `mvnw` y `mvnw.cmd`.

## Arranque con Docker

En **PowerShell de Windows**, desde la carpeta del proyecto:

```powershell
Copy-Item .env.example .env
notepad .env
docker compose up --build -d
docker compose ps
Invoke-RestMethod http://localhost:8080/actuator/health
```

Sustituye las dos claves de ejemplo en `.env` por claves locales propias antes de iniciar los contenedores. El resultado esperado del endpoint de salud contiene `"status":"UP"`. Si cambias `APP_PORT` en `.env`, usa ese puerto en la URL. Para ver el arranque: `docker compose logs -f api`. Para detener: `docker compose down`; el volumen de MySQL conserva los datos.

En **Linux o macOS**, el flujo es el mismo, usando `cp .env.example .env` y `curl http://localhost:8080/actuator/health`.

Al iniciar, Flyway aplica automáticamente la migración `V1__create_franchise_schema.sql` y Hibernate comprueba que las entidades coinciden con las tablas. Si ejecutas la API fuera de Docker, configura `DB_URL`, `DB_USER` y `DB_PASSWORD` para apuntar a MySQL.

Para las pruebas locales, comprueba `java -version` y ejecuta `./mvnw test` en Linux/macOS o `.\mvnw.cmd test` en Windows. Las pruebas usan una base H2 aislada; no modifican la base MySQL de Docker.

## Seguimiento

Cada etapa se registrará en Git y tendrá una comprobación concreta. Consulta [docs/PLAN.md](docs/PLAN.md) antes de avanzar. Nunca se deben subir credenciales, contraseñas ni archivos `.env` al repositorio público.

El esquema y la relación entre entidades se explican en [docs/MODELO_DATOS.md](docs/MODELO_DATOS.md).
