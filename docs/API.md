# Contrato de la API

La URL base es `http://localhost:APP_PORT`; `APP_PORT` se define en `.env` (8080 por defecto, 8081 en la instalación donde ya se usa 8080). Las solicitudes con cuerpo usan `Content-Type: application/json`.

| Acción | Método y ruta | Cuerpo | Resultado |
| --- | --- | --- | --- |
| Crear franquicia | `POST /api/franchises` | `{"name":"Marca Uno"}` | `201`, franquicia con `id` y `name` |
| Cambiar nombre de franquicia | `PATCH /api/franchises/{franchiseId}/name` | `{"name":"Marca Nueva"}` | `200`, franquicia actualizada |
| Agregar sucursal | `POST /api/franchises/{franchiseId}/branches` | `{"name":"Centro"}` | `201`, sucursal con `id`, `franchiseId` y `name` |
| Cambiar nombre de sucursal | `PATCH /api/branches/{branchId}/name` | `{"name":"Centro Renovado"}` | `200`, sucursal actualizada |
| Agregar producto | `POST /api/branches/{branchId}/products` | `{"name":"Café","stock":8}` | `201`, producto con `id`, `branchId`, `name` y `stock` |
| Cambiar nombre de producto | `PATCH /api/branches/{branchId}/products/{productId}/name` | `{"name":"Café Especial"}` | `200`, producto actualizado |
| Eliminar producto | `DELETE /api/branches/{branchId}/products/{productId}` | Sin cuerpo | `204`, sin cuerpo |
| Modificar stock | `PATCH /api/branches/{branchId}/products/{productId}/stock` | `{"stock":12}` | `200`, producto actualizado |
| Máximo stock por sucursal | `GET /api/franchises/{franchiseId}/products/max-stock-by-branch` | Sin cuerpo | `200`, lista descrita abajo |

La consulta de máximos devuelve, por cada sucursal con productos, los que tengan el stock más alto. Si dos productos empatan, devuelve ambos. Las sucursales vacías se omiten. La lista se ordena por identificador de sucursal y luego por identificador de producto. Por ejemplo:

```json
[
  {"branchId": 2, "branchName": "Centro", "productId": 5, "productName": "Café", "stock": 20},
  {"branchId": 2, "branchName": "Centro", "productId": 6, "productName": "Té", "stock": 20},
  {"branchId": 3, "branchName": "Norte", "productId": 7, "productName": "Pan", "stock": 7}
]
```

## Reglas y errores

- Los nombres son obligatorios, se guardan sin espacios exteriores y admiten hasta 150 caracteres.
- El stock es obligatorio y debe ser un número entero igual o mayor a cero.
- Un producto solo puede modificarse o eliminarse mediante la sucursal a la que pertenece.
- Un identificador de franquicia, sucursal o producto inexistente devuelve `404`.
- Una solicitud inválida devuelve `400`.

Ejemplo de error de validación:

```json
{"code":"VALIDATION_ERROR","message":"La solicitud contiene datos inválidos","fields":{"stock":"must be greater than or equal to 0"}}
```

Los mensajes de campos pueden variar según el idioma de configuración, pero `code` y el código HTTP mantienen el significado indicado.

## Prueba rápida en Ubuntu

Sustituye el puerto y los identificadores por los que recibas en las respuestas. En esta instalación se usa el puerto 8081:

```bash
curl -i -X POST http://localhost:8081/api/franchises -H 'Content-Type: application/json' -d '{"name":"Marca Uno"}'
curl -i -X POST http://localhost:8081/api/franchises/1/branches -H 'Content-Type: application/json' -d '{"name":"Centro"}'
curl -i -X POST http://localhost:8081/api/branches/1/products -H 'Content-Type: application/json' -d '{"name":"Café","stock":8}'
curl -i -X PATCH http://localhost:8081/api/franchises/1/name -H 'Content-Type: application/json' -d '{"name":"Marca Nueva"}'
curl -i -X PATCH http://localhost:8081/api/branches/1/name -H 'Content-Type: application/json' -d '{"name":"Centro Renovado"}'
curl -i -X PATCH http://localhost:8081/api/branches/1/products/1/name -H 'Content-Type: application/json' -d '{"name":"Café Especial"}'
curl -i -X PATCH http://localhost:8081/api/branches/1/products/1/stock -H 'Content-Type: application/json' -d '{"stock":12}'
curl -i http://localhost:8081/api/franchises/1/products/max-stock-by-branch
curl -i -X DELETE http://localhost:8081/api/branches/1/products/1
```

En PowerShell de Windows se puede usar `Invoke-RestMethod` con las mismas rutas. Ejemplo: `Invoke-RestMethod -Uri http://localhost:8080/api/franchises -Method Post -ContentType 'application/json' -Body '{"name":"Marca Uno"}'`. Si cambias `APP_PORT`, utiliza ese puerto también en Windows.
