# API de franquicias

Prueba técnica desarrollada con Spring Boot. Este repositorio se construye por etapas; el estado actual y la forma de comprobar cada etapa están en [docs/PLAN.md](docs/PLAN.md).

## Estado actual

**Entrega publicada.** Están implementados los endpoints obligatorios y los tres cambios de nombre opcionales. La base local funciona con MySQL y Docker Compose. La API también se conectó a Azure Database for MySQL Flexible Server: creó y consultó datos que permanecieron tras reiniciar el contenedor. Una copia limpia compiló y pasó las siete pruebas automáticas. El arranque Docker se verificó en Ubuntu desde el directorio de trabajo; no se ha repetido desde la copia limpia ni en Windows.

**Repositorio público:** [JonatanVelasquez77/franquicias-api](https://github.com/JonatanVelasquez77/franquicias-api).

## Requisitos para desarrollo local

- Git.
- Docker Desktop con contenedores Linux en Windows, o Docker Engine con `docker compose` o `docker-compose` en Ubuntu, para ejecutar API y MySQL juntos.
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

En una copia nueva del repositorio, copia `.env.example` **una sola vez**. Antes de `docker compose config`, guarda `.env` con dos claves locales propias, una para `DB_PASSWORD` y otra para `DB_ROOT_PASSWORD`. **`Started` en la salida de `up -d` no significa que Spring Boot ya acepte peticiones.** Tras `up -d`, repite la consulta a `/actuator/health` cada pocos segundos hasta que responda con `"status":"UP"`; solo entonces prueba los endpoints de la API. Una petición enviada durante el arranque puede fallar con `Recv failure: Connection reset by peer`. Si cambias `APP_PORT`, usa ese puerto en la URL. Para ver el arranque: `docker compose logs -f api`. Para detener: `docker compose down`; el volumen de MySQL conserva los datos. `docker compose down --volumes` sí borra ese volumen.

`docker version` debe mostrar tanto **Client** como **Server**. Si solo muestra Client, espera a que Docker Desktop termine de iniciar. Si `docker compose version` falla, revisa la instalación de Docker Desktop. Consulta los [requisitos oficiales de Docker Desktop para Windows](https://docs.docker.com/desktop/setup/install/windows-install/) y la [configuración de WSL 2](https://docs.docker.com/desktop/features/wsl/).

En **Ubuntu**, comprueba primero `docker info`. Tu instalación puede tener el plugin (`docker compose version`) o el ejecutable independiente (`docker-compose version`). Usa la variante que funcione; por ejemplo, con `docker-compose`:

```bash
cp .env.example .env   # solo si .env todavía no existe
nano .env              # cambia las dos claves de ejemplo
docker-compose config --quiet
docker-compose up --build -d
docker-compose ps
curl http://localhost:8080/actuator/health
```

Si `docker info` indica falta de permisos, prueba `sudo docker info`. Si funciona con `sudo`, puedes usar `sudo docker-compose` en lugar de `docker-compose` en los comandos anteriores. Esto es especialmente práctico con Docker instalado por Snap y evita reiniciar el motor mientras haya otros contenedores activos. La [documentación de Docker Snap](https://github.com/canonical/docker-snap/blob/main/README.md) explica cómo habilitar después el acceso sin `sudo`; el grupo `docker` otorga privilegios equivalentes a administrador. Si `sudo docker info` también falla, comprueba que el servicio Docker esté activo. No necesitas instalar el plugin `docker compose` si `docker-compose` ya funciona. En macOS se usan los mismos comandos de arranque con Docker Desktop, normalmente con `docker compose`.

En un equipo donde `sudo docker info` funciona y `docker-compose version` existe, el arranque exacto es:

```bash
sudo docker-compose config --quiet
sudo docker-compose up --build -d
sudo docker-compose ps
curl http://localhost:8080/actuator/health
```

`DB_NAME` es el nombre de la base y `DB_USER` el usuario de la aplicación. `DB_PASSWORD` y `DB_ROOT_PASSWORD` son **contraseñas nuevas que eliges para MySQL local**; no se obtienen de internet. Puedes generar cada una con `openssl rand -hex 24`. Usa dos valores diferentes y no compartas el contenido de `.env`. Las credenciales de una base administrada en la nube serán otras, proporcionadas o definidas al crearla en ese proveedor.

Si el arranque falla con `Bind for 0.0.0.0:8080 failed: port is already allocated`, otro proceso usa el puerto del equipo. Cambia `APP_PORT=8081` en `.env`, ejecuta de nuevo `sudo docker-compose up -d` (o la variante sin `sudo` que corresponda) y consulta `http://localhost:8081/actuator/health`. El puerto interno de la API sigue siendo 8080 y MySQL no pierde sus datos.

También en Ubuntu, espera a que `/actuator/health` devuelva `UP` antes de hacer el primer `POST`. Si la conexión se reinicia justo después de `up -d`, vuelve a comprobar la salud unos segundos después. Si nunca llega a `UP`, consulta `sudo docker-compose logs --tail=100 api` (o `docker-compose` sin `sudo` si tu usuario tiene acceso a Docker).

Al iniciar, Flyway aplica automáticamente la migración `V1__create_franchise_schema.sql` y Hibernate comprueba que las entidades coinciden con las tablas. Si ejecutas la API fuera de Docker, configura `DB_URL`, `DB_USER` y `DB_PASSWORD` para apuntar a MySQL.

Para las pruebas locales, comprueba `java -version` y ejecuta `./mvnw test` en Linux/macOS o `.\mvnw.cmd test` en Windows. Las pruebas usan una base H2 aislada; no modifican la base MySQL de Docker.

## Persistencia en la nube: criterio verificado

Se eligió **Azure Database for MySQL Flexible Server**; los pasos de creación, coste, conexión y comprobación están en [docs/AZURE.md](docs/AZURE.md). El archivo `compose.cloud.yaml` ejecuta **solo la API** contra esa instancia, mediante `DB_URL`, `DB_USER` y `DB_PASSWORD`. Usa un proyecto Compose distinto y el puerto externo 8082 por defecto para que pueda coexistir con la API local en 8081. La URL de ejemplo exige TLS y verificación de identidad.

El servidor flexible `franquicias` figura en estado `Ready` en West US 2 con MySQL 8.4. La base `franquicias` se creó en ese servidor. La API arrancó con salud `UP`, creó una franquicia, una sucursal y un producto en Azure, y la consulta de máximo stock devolvió el mismo producto antes y después de reiniciar la API. El despliegue de **toda** la solución en la nube es un punto extra distinto.

## Seguimiento

Cada etapa se registrará en Git y tendrá una comprobación concreta. Consulta [docs/PLAN.md](docs/PLAN.md) antes de avanzar. Nunca se deben subir credenciales, contraseñas ni archivos `.env` al repositorio público.

El esquema y la relación entre entidades se explican en [docs/MODELO_DATOS.md](docs/MODELO_DATOS.md).

El contrato de los endpoints, ejemplos y códigos HTTP está en [docs/API.md](docs/API.md).
