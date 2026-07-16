# API REST Endpoints

La API se ejecuta por defecto en:

```text
http://localhost:8082
```

Todas las respuestas siguen este formato:

```json
{
  "success": true,
  "message": "OK",
  "data": {}
}
```

Los listados administrativos paginados devuelven `data` con esta forma:

```json
{
  "items": [],
  "page": 1,
  "size": 10,
  "total": 100,
  "totalPages": 10
}
```

Parametros comunes para listados paginados:

```text
page=1
size=10
texto=busqueda
sort=nombre
dir=desc
```

`dir` acepta `asc` o `desc`. Si no se envia `page`, algunos endpoints de catalogo siguen devolviendo lista simple para alimentar combos.

## Publicos

### `GET /api/health`

Comprueba que la API esta levantada.

### `POST /api/auth/login`

Autentica usando RMI y devuelve JWT.

Request:

```json
{
  "nombreUsuario": "admin",
  "password": "clave"
}
```

Response contiene:

```text
data.usuario
data.roles
data.permisos
data.token
```

## Protegidos

Todos los endpoints protegidos requieren:

```http
Authorization: Bearer TOKEN
```

### Auth

| Metodo | Endpoint | Permiso |
|---|---|---|
| GET | `/api/auth/me` | Token valido |

### Catalogos

| Metodo | Endpoint | Permiso |
|---|---|---|
| GET | `/api/catalogos/categorias` | `categorias.listar` |
| GET | `/api/catalogos/categorias/{id}` | `categorias.listar` |
| POST | `/api/catalogos/categorias` | `categorias.crear` |
| PUT | `/api/catalogos/categorias` | `categorias.editar` |
| DELETE | `/api/catalogos/categorias/{id}` | `categorias.eliminar` |
| PUT | `/api/catalogos/categorias/{id}/activar` | `categorias.activar` |
| GET | `/api/catalogos/unidades-medida` | `unidades.listar` |
| DELETE | `/api/catalogos/unidades-medida/{id}` | `unidades.eliminar` |
| PUT | `/api/catalogos/unidades-medida/{id}/activar` | `unidades.activar` |
| GET | `/api/catalogos/metodos-pago` | Token valido |
| GET | `/api/catalogos/comprobantes` | Token valido |
| GET | `/api/catalogos/tipos-documento` | Token valido |
| GET | `/api/catalogos/cargos` | Token valido |
| GET | `/api/catalogos/nombres-precio` | `precios.listar` |

Catalogos usados directamente por productos:

```text
GET /api/catalogos/categorias
GET /api/catalogos/unidades-medida
GET /api/catalogos/nombres-precio
```

Listados administrativos paginados:

```text
GET /api/catalogos/categorias?page=1&size=10&texto=pan&sort=nombre&dir=asc
GET /api/catalogos/unidades-medida?page=1&size=10&texto=kg&sort=abreviatura&dir=asc
```

Filtro de estado para unidades de medida:

```text
estado=activos    (valor por defecto)
estado=inactivos
estado=todos
```

Filtro de estado para categorias:

```text
estado=activos    (valor por defecto)
estado=inactivos
estado=todos
```

Busqueda por campos:

```text
categorias: nombre, descripcion
unidades-medida: nombre, abreviatura
```

Ordenamiento permitido:

```text
categorias: categoriaId, nombre, updatedAt
unidades-medida: unidadMedidaId, nombre, abreviatura
```

Request para crear o actualizar categoria:

```json
{
  "categoriaId": 1,
  "nombre": "Panes",
  "descripcion": "Productos horneados"
}
```

Notas de alcance para productos:

- Categorias tiene CRUD web/API porque es parte administrativa del modulo productos.
- Unidades de medida se consumen como catalogo de lectura para registrar productos.
- Nombres de precio se consumen como catalogo de lectura para crear o editar precios de producto.

### Productos

| Metodo | Endpoint | Permiso |
|---|---|---|
| GET | `/api/productos` | `productos.listar` |
| GET | `/api/productos?texto=pan` | `productos.listar` |
| GET | `/api/productos/{id}` | `productos.ver` |
| GET | `/api/productos/{id}/stock` | `productos.ver` |
| GET | `/api/productos/{id}/precios` | `precios.listar` |
| POST | `/api/productos` | `productos.crear` |
| PUT | `/api/productos/{id}` | `productos.editar` |
| PUT | `/api/productos/{id}/stock` | `productos.editar` |
| POST | `/api/productos/{id}/precios` | `precios.crear` |
| PUT | `/api/productos/{id}/precios/{precioId}` | `precios.editar` |
| DELETE | `/api/productos/{id}/precios/{precioId}` | `precios.eliminar` |
| POST | `/api/productos/{id}/imagen` | `productos.editar` |
| DELETE | `/api/productos/{id}/imagen` | `productos.editar` |
| DELETE | `/api/productos/{id}` | `productos.eliminar` |
| PUT | `/api/productos/{id}/activar` | `productos.activar` |

Endpoints minimos para movil del Integrante 5:

```text
GET /api/productos
GET /api/productos?texto=pan
GET /api/productos/{id}
GET /api/productos/{id}/stock
GET /api/productos/{id}/precios
```

Listado administrativo paginado de productos:

```text
GET /api/productos?page=1&size=10&texto=pan&categoriaId=1&stockBajo=true&sort=nombre&dir=asc
```

Filtro de estado para productos:

```text
estado=activos    (valor por defecto)
estado=inactivos
estado=todos
```

Busqueda por campos:

```text
productos: nombre, descripcion, categoria
```

Filtros permitidos:

```text
categoriaId
stockBajo
```

Ordenamiento permitido:

```text
nombre
stock
categoriaNombre
updatedAt
productoId
```

Campos principales devueltos por productos:

```json
{
  "productoId": 1,
  "nombre": "Pan frances",
  "descripcion": "Unidad horneada",
  "categoriaId": 1,
  "categoriaNombre": "Panes",
  "stock": 25,
  "unidadVentaMinima": 1,
  "unidadMedidaId": 1,
  "unidadMedidaNombre": "Unidad",
  "unidadMedidaAbreviatura": "und",
  "medida": 1.00,
  "foto": null,
  "precios": []
}
```

Campos principales devueltos por precios:

```json
{
  "precioId": 1,
  "productoId": 1,
  "nombreId": 1,
  "nombrePrecio": "Precio venta",
  "precio": 0.50
}
```

Request para crear o actualizar precio:

```json
{
  "nombreId": 1,
  "precio": 0.50
}
```

Request para actualizar stock:

```json
{
  "stock": 25
}
```

Request para cargar imagen de producto:

```json
{
  "imagen": "data:image/png;base64,..."
}
```

La web selecciona el archivo desde un `input type="file"`, muestra una previsualizacion local y envia el contenido al endpoint. La API guarda el archivo en `uploads/productos/`, persiste una ruta corta en `Productos.Foto` y lo publica desde `/uploads/productos/{archivo}`. Se admiten JPG, PNG, WEBP y GIF con un maximo de 2 MB.

Notas para consumo movil:

- Todos los endpoints requieren `Authorization: Bearer TOKEN`.
- Si el producto no existe, `/api/productos/{id}`, `/stock` y `/precios` responden `404`.
- Si el producto existe pero no tiene precios, `/api/productos/{id}/precios` responde lista vacia.
- No crear endpoints separados para movil; la app debe consumir estos mismos endpoints compartidos.

### Caja

| Metodo | Endpoint | Permiso |
|---|---|---|
| GET | `/api/caja/cajas` | `caja.abrir` o `caja.reportes.listar` |
| GET | `/api/caja/cajas/{id}` | `caja.reportes.listar` |
| GET | `/api/caja/cajas/{id}/sesion-abierta` | `caja.abrir` |
| POST | `/api/caja/sesiones` | `caja.abrir` |
| PUT | `/api/caja/sesiones/{id}/cerrar` | `caja.cerrar` |
| GET | `/api/caja/sesiones?fechaInicio=yyyy-MM-dd&fechaFin=yyyy-MM-dd` | `caja.reportes.listar` |
| GET | `/api/caja/sesiones/{id}/movimientos` | `caja.reportes.listar` |
| GET | `/api/caja/sesiones/{id}/resumen` | `caja.reportes.listar` |
| POST | `/api/caja/movimientos` | `caja.movimientos.crear` |
| PUT | `/api/caja/movimientos/{id}/anular` | `caja.cerrar` |

Request apertura:

```json
{
  "cajaId": 1,
  "montoInicial": 100.00,
  "observacionApertura": "Inicio de turno"
}
```

Request cierre:

```json
{
  "montoContado": 250.00,
  "observacionCierre": "Cierre sin incidencias"
}
```

Request movimiento manual:

```json
{
  "sesionCajaId": 1,
  "metodoPagoId": 1,
  "tipoMovimiento": "INGRESO",
  "monto": 20.00,
  "descripcion": "Ingreso adicional"
}
```

## Codigos HTTP

| Codigo | Significado |
|---|---|
| 200 | OK |
| 400 | Solicitud invalida |
| 401 | Token ausente, invalido o expirado |
| 403 | Token valido sin permiso requerido |
| 404 | Endpoint o recurso no encontrado |
| 405 | Metodo no permitido |
| 500 | Error interno |

## Agregar Nuevos Endpoints

1. Crear controller en `PanaderiaAPIREST/src/controller/modulo`.
2. Agregar ruta en `http/ApiServer.java`.
3. Consumir RMI mediante `RMIServiceLocator`.
4. Validar permiso con `PermissionGuard`.
5. Responder con `ResponseUtil.ok` o `ResponseUtil.error`.
