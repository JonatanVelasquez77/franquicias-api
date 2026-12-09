# API de franquicias

Prueba técnica desarrollada con Spring Boot. Este repositorio se construye por etapas; el estado actual y la forma de comprobar cada etapa están en [docs/PLAN.md](docs/PLAN.md).

## Estado actual

**Etapa 2: datos y persistencia local.** Están creadas las entidades, la migración inicial de MySQL y la configuración por variables de entorno. Los contenedores de la API y MySQL están preparados para desarrollo local. **Todavía no hay una base de datos aprovisionada en la nube**; ese criterio del enunciado sigue pendiente. Los endpoints de negocio corresponden a la etapa 3.

## Requisitos para desarrollo local

- Git.
- Docker Desktop con contenedores Linux en Windows, o Docker Engine con el plugin Compose en Ubuntu, para ejecutar API y MySQL juntos.
- JDK 21 solo si deseas compilar o ejecutar las pruebas fuera de Docker. Maven no necesita instalación adicional porque el repositorio incluye `mvnw` y `mvnw.cmd`.

## Arranque local con Docker

Este modo inicia dos contenedores: `api` y `db`. Sirve para desarrollar y para que el evaluador pueda ejecutar el proyecto sin tener una cuenta de nube. **No reemplaza la comprobación obligatoria con una base de datos en un proveedor de nube.**

En **PowerShell de Windows**, inicia Docker Desktop, comprueba que está usando contenedores Linux y abre una terminal en la carpeta `franquicias-api`. Docker Desktop suele utilizar WSL 2 como motor; debe estar habilitada la virtualización del equipo. Ejecuta:

```powershell
docker version
docker compose version
Copy-Item .env.example .env
notepad .env
docker compose config --quiet
docker compose up --build -d
docker compose ps
Invoke-RestMethod http://localhost:8080/actuator/health
```

Antes de `docker compose config`, guarda `.env` con dos claves locales propias, una para `DB_PASSWORD` y otra para `DB_ROOT_PASSWORD`. El resultado esperado del endpoint de salud contiene `"status":"UP"`. Si cambias `APP_PORT`, usa ese puerto en la URL. Para ver el arranque: `docker compose logs -f api`. Para detener: `docker compose down`; el volumen de MySQL conserva los datos. `docker compose down --volumes` sí borra ese volumen.

`docker version` debe mostrar tanto **Client** como **Server**. Si solo muestra Client, espera a que Docker Desktop termine de iniciar. Si `docker compose version` falla, revisa la instalación de Docker Desktop. Consulta los [requisitos oficiales de Docker Desktop para Windows](https://docs.docker.com/desktop/setup/install/windows-install/) y la [configuración de WSL 2](https://docs.docker.com/desktop/features/wsl/).

En **Ubuntu**, comprueba primero `docker info` y `docker compose version`. Si ambos funcionan, ejecuta:

```bash
cp .env.example .env
# Edita .env y cambia las dos claves de ejemplo.
docker compose config --quiet
docker compose up --build -d
docker compose ps
curl http://localhost:8080/actuator/health
```

Si `docker info` indica falta de permisos, revisa el [acceso del usuario al motor de Docker](https://docs.docker.com/engine/install/linux-postinstall/). Si `docker compose version` falla, instala el [plugin Compose para Ubuntu](https://docs.docker.com/compose/install/linux/). Ambos comandos deben funcionar antes de `docker compose up`. En macOS se usan los mismos comandos de arranque con Docker Desktop.

Al iniciar, Flyway aplica automáticamente la migración `V1__create_franchise_schema.sql` y Hibernate comprueba que las entidades coinciden con las tablas. Si ejecutas la API fuera de Docker, configura `DB_URL`, `DB_USER` y `DB_PASSWORD` para apuntar a MySQL.

Para las pruebas locales, comprueba `java -version` y ejecuta `./mvnw test` en Linux/macOS o `.\mvnw.cmd test` en Windows. Las pruebas usan una base H2 aislada; no modifican la base MySQL de Docker.

## Persistencia en la nube: criterio pendiente

La entrega final debe crear una instancia MySQL administrada en un proveedor de nube y conectar la API a ella. El archivo `compose.cloud.yaml` ya permite ejecutar **solo la API** contra esa instancia, mediante `DB_URL`, `DB_USER` y `DB_PASSWORD`. Copia `.env.cloud.example` a `.env.cloud`, rellena los valores reales fuera de Git y ejecuta `docker compose --env-file .env.cloud -f compose.cloud.yaml up --build -d` cuando la base esté aprovisionada y sea accesible. La URL de ejemplo exige TLS y verificación de identidad; puede requerir configurar el certificado de confianza del proveedor.

Falta seleccionar el proveedor, aprovisionar la base, autorizar el acceso desde la API y verificar allí la migración y la persistencia. Hasta completar esos pasos, no se considerará cumplido el requisito de nube. El despliegue de **toda** la solución en la nube es un punto extra distinto.

## Seguimiento

Cada etapa se registrará en Git y tendrá una comprobación concreta. Consulta [docs/PLAN.md](docs/PLAN.md) antes de avanzar. Nunca se deben subir credenciales, contraseñas ni archivos `.env` al repositorio público.

El esquema y la relación entre entidades se explican en [docs/MODELO_DATOS.md](docs/MODELO_DATOS.md).
