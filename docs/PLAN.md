# Plan de trabajo y criterios de cierre

Esta lista permite revisar qué se hizo, cómo se comprobó y qué falta. Una etapa terminada debe dejar un commit de Git y una breve explicación en el README si cambia la forma de ejecutar la aplicación.

## Etapa 1. Base reproducible

- [x] Generar el proyecto Spring Boot con versión fija, Java 21 y Maven Wrapper para Windows, Linux y macOS.
- [x] Iniciar el repositorio Git dentro de `franquicias-api`.
- [x] Registrar requisitos, decisiones y plan de entrega.
- [x] Compilar el proyecto con JDK 21 en este entorno.

**Comprobación:** `mvnw.cmd -DskipTests package` en Windows o `./mvnw -DskipTests package` en Linux/macOS.

**Resultado local:** Maven Wrapper 3.10.2 y JDK 21 compilaron el proyecto correctamente. Se omitieron las pruebas porque la prueba de arranque generada necesita la configuración de base de datos que corresponde a la siguiente etapa.

## Etapa 2. Datos y persistencia local

- [x] Modelar franquicia, sucursal y producto con identificadores y relaciones.
- [x] Configurar MySQL mediante variables de entorno, sin credenciales en Git.
- [x] Definir migraciones de esquema y reglas de validación (nombres y stock no negativo).
- [x] Comprobar persistencia después de reiniciar la aplicación.

**Comprobación:** dos pruebas automáticas pasaron con H2; la aplicación arrancó contra MySQL 8.0.46, Flyway aplicó la migración v1 y un registro siguió presente tras reiniciar la API. El endpoint `/actuator/health` respondió `UP`.

## Etapa 3. API obligatoria

- [x] Crear franquicia, sucursal y producto.
- [x] Eliminar producto y modificar su stock.
- [x] Consultar los productos con mayor stock por cada sucursal de una franquicia.
- [x] Documentar rutas, ejemplos y códigos HTTP.

**Decisiones del contrato:** en un empate de stock se devolverán todos los productos empatados; las sucursales sin productos no aparecerán en ese listado. La frase «eliminar un nuevo producto» se interpreta como eliminar un producto existente de la sucursal.

**Comprobación:** tres pruebas de integración HTTP cubren creación, cambio de stock, eliminación, validación, pertenencia a sucursal, máximos, empates y sucursales vacías. La prueba de persistencia existente también pasó. En Ubuntu también se comprobaron manualmente todos los endpoints obligatorios con Docker y MySQL.

## Etapa 4. Calidad y puntos extra de la API

- [x] Añadir endpoints para actualizar los nombres de franquicia, sucursal y producto.
- [x] Probar flujos correctos, datos inválidos, recursos inexistentes, empates y sucursales vacías.
- [x] Mantener respuestas de error consistentes.

**Comprobación:** las pruebas de integración HTTP incluyen los tres cambios de nombre, su persistencia, validación y pertenencia del producto a la sucursal. Las pruebas anteriores siguen cubriendo empates y sucursales vacías. El conjunto completo terminó con 7 pruebas correctas.

## Etapa 5. Ejecución en otros equipos y persistencia en la nube

- [x] Agregar Dockerfile y Docker Compose para iniciar API y MySQL con un comando.
- [x] Documentar pasos exactos para Windows y Linux/macOS.
- [x] Comprobar en Ubuntu el arranque local con MySQL saludable y `/actuator/health` en `UP` (puerto externo 8081).
- [ ] Verificar una ejecución desde una copia limpia del repositorio.
- [x] Preparar un modo de ejecución que conecte solo la API a MySQL administrado mediante variables de entorno y no interfiera con el Compose local.
- [x] **Criterio obligatorio:** aprovisionar una instancia MySQL en un proveedor de nube.
- [x] **Criterio obligatorio:** conectar la API a esa instancia y verificar migración, salud y persistencia.

**Comprobación:** el usuario verificó Docker Compose en Ubuntu. El servidor flexible `franquicias` está en estado `Ready`, con MySQL 8.4 en West US 2 y la base de aplicación `franquicias` creada. La API arrancó con salud `UP`; Flyway pudo inicializar la base. Se crearon una franquicia, una sucursal y un producto mediante la API conectada a Azure; la consulta de máximo stock devolvió el mismo producto después de reiniciar el contenedor. El entorno restringido del agente no tiene acceso directo al motor Docker; el reinicio lo ejecutó el usuario. Una copia limpia del repositorio compiló y pasó las 7 pruebas automáticas con Java 21 y Maven Wrapper. Falta repetir en ella el arranque Docker.

## Etapa 6. Entrega pública y extras de infraestructura

- [x] Revisar que no haya secretos ni archivos generados en Git.
- [x] Publicar el repositorio con historial de commits y README final.
- [ ] Como puntos extra, aprovisionar la persistencia con infraestructura como código y desplegar toda la aplicación en la nube.

La programación reactiva es un punto extra opcional. Se evaluará después de cumplir y probar los criterios obligatorios, para no introducir complejidad que perjudique la entrega.

**Revisión para publicación:** `.env`, `.env.cloud` y `target/` están ignorados. Los archivos de credenciales locales no aparecen en el historial Git. La copia limpia terminó con `BUILD SUCCESS` y 7 pruebas correctas. La rama `main` se publicó en [GitHub](https://github.com/JonatanVelasquez77/franquicias-api) y se verificó que el remoto público apunta al mismo commit.
