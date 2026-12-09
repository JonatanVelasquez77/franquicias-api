# Persistencia administrada en Azure

Esta etapa cumple el criterio de usar una base de datos en un proveedor de nube. La base MySQL del Compose local seguirá disponible para desarrollo; los datos que ya contiene **no se copian automáticamente** a Azure. La aplicación y Flyway crearán las tablas vacías en la nueva base.

## 1. Revisar la configuración y el coste

En [Azure Portal](https://portal.azure.com/), busca **Servicios gratuitos** y entra desde allí a **Azure Database for MySQL Flexible Server**. [Microsoft recomienda esa página](https://learn.microsoft.com/en-us/azure/cost-management-billing/manage/create-free-services#create-free-services-in-the-azure-portal) porque al crear desde otra ruta el portal puede seleccionar opciones de pago por defecto. Usa la suscripción con la oferta gratuita vigente. Antes de crear, comprueba en **Revisar y crear** que el coste estimado y las opciones coincidan con lo que esperas. La [oferta gratuita oficial](https://learn.microsoft.com/en-us/azure/mysql/flexible-server/overview#free-12-month-offer) incluye, si la suscripción es elegible y no se superan sus límites, hasta 750 horas mensuales de Standard_B1ms, 32 GB de almacenamiento y 32 GB de respaldo durante 12 meses. No presupongas que cualquier configuración entra en la oferta.

**No aceptes los valores de un formulario nuevo sin revisarlos.** El portal puede proponer `Standard_D4ads_v5`, 64 GiB y alta disponibilidad; esa combinación no corresponde a la oferta gratuita y puede mostrar cientos de dólares mensuales. En **Datos básicos**, busca **Tipo de carga de trabajo** y elige **Desarrollo**. En **Proceso y almacenamiento**, abre **Configurar servidor**, selecciona **Burstable / Standard_B1ms**, almacenamiento dentro del límite gratuito y retención de respaldo de 7 días; guarda. Deja **Alta disponibilidad** desactivada. La [guía oficial de creación](https://learn.microsoft.com/en-us/azure/mysql/flexible-server/quickstart-create-server-portal) describe esos controles. Si no puedes seleccionar estas opciones o confirmar la elegibilidad de tu suscripción, detente antes de crear el recurso.

Para esta carga de prueba, elige **IOPS preaprovisionadas** en el valor básico (100 IOPS, si el portal lo ofrece) en vez de escalado automático, que puede facturarse según el uso. Activa **Agregar regla de firewall para la dirección IP actual**, que en algunos formularios aparece dentro de Datos básicos. Antes de crear, abre **Suscripciones → tu suscripción** y comprueba que aparezca la sección de uso de servicios gratuitos. [Microsoft indica](https://learn.microsoft.com/en-us/azure/cost-management-billing/manage/check-free-service-usage) que, si esa sección no aparece, los beneficios gratuitos no están disponibles para esa suscripción. Un estimado mensual en el formulario no confirma por sí mismo si se aplicará la oferta.

Configuración inicial para esta prueba:

| Campo | Valor recomendado |
| --- | --- |
| Grupo de recursos | Uno dedicado a la prueba, por ejemplo `rg-franquicias-prueba` |
| Servidor | Nombre único que elijas; Azure asignará `<nombre>.mysql.database.azure.com` |
| Región | Una cercana que ofrezca MySQL Flexible Server y la configuración elegida |
| Versión | MySQL 8.4, igual que el Compose local |
| Nivel de proceso | Burstable, Standard_B1ms |
| Almacenamiento | 32 GB o menos, según permita el portal |
| Alta disponibilidad | Desactivada para esta prueba |
| Respaldo | Ajuste mínimo apropiado para la prueba, dentro del límite gratuito |
| Autenticación | Usuario y contraseña de MySQL; crea una contraseña nueva y no la publiques |

En **Redes**, selecciona **Acceso público (direcciones IP permitidas)** y **Agregar la dirección IP actual del cliente**. No abras el acceso a todas las IP ni actives la opción de todos los servicios de Azure para esta prueba local. El contenedor Docker sale a Internet por la IP pública de tu equipo. Si cambia esa IP, actualiza la regla de firewall en el portal. Azure indica que la propagación de la regla puede tardar unos minutos; la salida TCP hacia el puerto 3306 también debe estar permitida. [Guía oficial de red y firewall](https://learn.microsoft.com/en-us/azure/mysql/security/security-how-to-manage-firewall-portal).

Si la implementación falla con `ProvisionNotSupportedForRegion`, el servidor **no se creó**: la suscripción no obtuvo acceso a MySQL Flexible Server en la región elegida. Prueba otra región que ofrezca el servicio, conservando `Standard_B1ms` y los demás límites gratuitos; la [oferta gratuita puede usarse en cualquier región disponible](https://learn.microsoft.com/en-us/azure/cost-management-billing/manage/create-free-services#services-can-be-created-in-any-region). Si la restricción se repite, solicita acceso regional a [soporte de Azure](https://learn.microsoft.com/en-us/azure/mysql/flexible-server/resolve-capacity-errors#enable-region). Un grupo de recursos vacío o una implementación fallida no demuestra que exista el servidor.

**Revisa el resumen y el coste antes de seleccionar Crear.** Guarda el nombre completo del servidor y el usuario administrador; guarda la contraseña solo en un gestor de contraseñas o en el archivo local ignorado por Git. No la envíes por chat ni la incluyas en capturas.

## 2. Crear la base `franquicias`

Cuando el servidor esté disponible, abre su página en Azure Portal. En **Configuración → Bases de datos**, selecciona **Agregar**, escribe `franquicias` y guarda. Puedes elegir `utf8mb4` y `utf8mb4_unicode_ci` si el portal ofrece esos valores. Las bases del sistema que Azure crea por defecto no son la base de esta aplicación. [Guía oficial para crear bases](https://learn.microsoft.com/en-us/azure/mysql/flexible-server/how-to-create-manage-databases).

## 3. Conectar la API desde Docker

En Ubuntu, dentro de `franquicias-api`:

```bash
cp .env.cloud.example .env.cloud
nano .env.cloud
```

En Windows PowerShell, dentro de `franquicias-api`:

```powershell
Copy-Item .env.cloud.example .env.cloud
notepad .env.cloud
```

Haz la copia **una sola vez** para no sobrescribir tus datos. Sustituye el servidor, usuario y contraseña de Azure. Mantén el nombre de base `franquicias` en `DB_URL` y `sslMode=VERIFY_IDENTITY`, que cifra la conexión y verifica certificado y nombre del servidor. Usa el nombre completo `*.mysql.database.azure.com`, no una dirección IP. El puerto `APP_PORT=8082` permite que esta API conviva con la API local en 8081. `.env.cloud` está ignorado por Git. [Documentación de Connector/J sobre verificación](https://dev.mysql.com/doc/connector-j/en/connector-j-server-authentication.html).

Valida e inicia solo la API conectada a Azure. En tu Ubuntu, donde Docker necesita `sudo`:

```bash
sudo docker-compose --env-file .env.cloud -f compose.cloud.yaml config --quiet
sudo docker-compose --env-file .env.cloud -f compose.cloud.yaml up --build -d
sudo docker-compose --env-file .env.cloud -f compose.cloud.yaml ps
curl http://localhost:8082/actuator/health
```

En Windows PowerShell con Docker Desktop:

```powershell
docker compose --env-file .env.cloud -f compose.cloud.yaml config --quiet
docker compose --env-file .env.cloud -f compose.cloud.yaml up --build -d
docker compose --env-file .env.cloud -f compose.cloud.yaml ps
Invoke-RestMethod http://localhost:8082/actuator/health
```

Repite la consulta de salud cada pocos segundos hasta recibir `"status":"UP"`. El proyecto Compose de Azure tiene otro nombre; no sustituye los contenedores `api` y `db` del modo local. Si no llega a `UP`, consulta `sudo docker-compose --env-file .env.cloud -f compose.cloud.yaml logs --tail=100 api` en Ubuntu o la variante sin `sudo` en Windows. Las causas más comunes son firewall, base `franquicias` inexistente, credenciales o verificación TLS. No desactives TLS para resolver un error: comprueba primero el nombre completo del servidor y su cadena de certificados. [Guía oficial de TLS en Azure MySQL](https://learn.microsoft.com/en-us/azure/mysql/flexible-server/how-to-connect-tls-ssl).

Si el registro muestra `SQL State: 28000`, `Error Code: 1045` y `Access denied`, comprueba que `DB_USER` sea el inicio de sesión del administrador del servidor y que `DB_PASSWORD` coincida con su contraseña. En Azure Portal puedes usar **Restablecer contraseña** en la página del servidor. Actualiza el archivo local `.env.cloud` y recrea solo la API, sin recompilar: `sudo docker-compose --env-file .env.cloud -f compose.cloud.yaml up -d --no-build --force-recreate`. No compartas la contraseña ni la incluyas en Git. [Diagnóstico oficial del error 1045](https://learn.microsoft.com/en-us/azure/mysql/flexible-server/how-to-troubleshoot-connectivity-issues).

## 4. Comprobar migración y persistencia

Cuando la salud esté en `UP`, crea una franquicia, una sucursal y un producto por la API de Azure, usando `http://localhost:8082` y los identificadores devueltos. El contrato y los ejemplos están en [API.md](API.md). Consulta `GET /api/franchises/{franchiseId}/products/max-stock-by-branch` y anota la respuesta. Reinicia **solo** la API de Azure:

```bash
sudo docker-compose --env-file .env.cloud -f compose.cloud.yaml restart api
```

Espera otra vez a `UP` y repite la consulta. Si sigue apareciendo el producto, verificaste que los datos están en Azure y sobreviven al reinicio del contenedor. En Windows, usa el mismo comando sin `sudo` y con `docker compose`.

**Resultado de esta prueba (9 de diciembre de 2026):** la API respondió `UP` en el puerto 8082. Se crearon una franquicia, una sucursal y un producto con stock 11; `GET /api/franchises/1/products/max-stock-by-branch` devolvió el producto antes y después de reiniciar solo la API. Flyway inicializó el esquema durante el arranque. Los datos locales del Compose con MySQL no se copiaron a Azure.

Para detener solo esta API: `sudo docker-compose --env-file .env.cloud -f compose.cloud.yaml down` en Ubuntu o la variante de Windows. Esto **no elimina el servidor de Azure**. Cuando ya no necesites conservar la demostración, revisa el coste y elimina el recurso desde Azure Portal; no borres el grupo de recursos si contiene recursos ajenos a la prueba.
