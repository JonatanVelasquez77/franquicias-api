# Modelo de datos

```mermaid
erDiagram
    franchises ||--o{ branches : tiene
    branches ||--o{ products : ofrece
    franchises {
        BIGINT id PK
        VARCHAR name
    }
    branches {
        BIGINT id PK
        BIGINT franchise_id FK
        VARCHAR name
    }
    products {
        BIGINT id PK
        BIGINT branch_id FK
        VARCHAR name
        INT stock
    }
```

Cada sucursal pertenece a una franquicia y cada producto pertenece a una sucursal. Los nombres son obligatorios, se guardan sin espacios al inicio o al final y tienen un máximo de 150 caracteres. El stock debe ser mayor o igual a cero.

La estructura SQL vive en `src/main/resources/db/migration/V1__create_franchise_schema.sql`. Flyway aplica cada migración pendiente al arrancar y registra su versión en la tabla `flyway_schema_history`. Hibernate usa `ddl-auto=validate`: comprueba el esquema, pero no lo crea ni lo altera por su cuenta.

Docker Compose ejecuta la API y MySQL en contenedores separados. La API se conecta al servicio `db`; MySQL conserva sus archivos en el volumen `mysql_data`. Las contraseñas se leen del `.env` local, que Git ignora.
