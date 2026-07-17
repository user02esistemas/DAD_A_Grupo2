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
| GET | `/api/catalogos/tipos-documento` | `categorias.listar`, `clientes.listar` o `trabajadores.listar` |
| GET | `/api/catalogos/cargos` | `trabajadores.listar` |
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

El importe debe ser mayor a cero. Solo puede existir un precio activo de cada tipo (`nombreId`) por producto. Aplicar `actualizacion_precios.sql` antes de desplegar para crear el indice unico filtrado que garantiza esta regla tambien en base de datos.

La gestion web dedicada esta en `/precios/index.jsp`. Reutiliza los mismos endpoints anidados, por lo que no existe una API separada para precios.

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

### Reportes

| Metodo | Endpoint | Permiso |
|---|---|---|
| GET | `/api/reportes/ventas?fecha=yyyy-MM-dd` | `reportes.listar` |
| GET | `/api/reportes/ventas/rango?fechaInicio=yyyy-MM-dd&fechaFin=yyyy-MM-dd` | `reportes.listar` |
| GET | `/api/reportes/dashboard` | `reportes.listar` |

`fecha` es opcional en el reporte diario y, si no se indica, se consulta el día actual. En el reporte por rango ambas fechas son obligatorias y la fecha de inicio no puede ser posterior a la fecha final.

El dashboard resume ventas del día y de los últimos siete días, ticket promedio, productos activos y con bajo stock, tendencia diaria, productos y trabajadores destacados, y las ocho ventas más recientes.

### Administración

| Metodo | Endpoint | Permiso |
|---|---|---|
| GET | `/api/usuarios?page&size&texto&estado&sort&dir` | `usuarios.listar` |
| GET | `/api/usuarios/{id}` | `usuarios.listar` |
| GET | `/api/usuarios/personas-disponibles?tipo&texto&page&size` | `usuarios.crear` |
| POST | `/api/usuarios` | `usuarios.crear` |
| PUT | `/api/usuarios/{id}` | `usuarios.editar` |
| POST, DELETE | `/api/usuarios/{id}/imagen` | `usuarios.editar` |
| DELETE | `/api/usuarios/{id}` | `usuarios.eliminar` |
| PUT | `/api/usuarios/{id}/activar` | `usuarios.eliminar` |
| GET | `/api/roles?page&size&texto&estado&sort&dir` | `roles.listar` |
| GET | `/api/roles/{id}` | `roles.listar` |
| POST | `/api/roles` | `roles.crear` |
| PUT | `/api/roles/{id}` | `roles.editar` |
| DELETE | `/api/roles/{id}` | `roles.eliminar` |
| PUT | `/api/roles/{id}/activar` | `roles.activar` |
| GET | `/api/permisos?page&size&texto&estado&sort&dir` | `permisos.listar` |

Los usuarios se crean sobre una persona activa disponible y requieren al menos un rol. Las contraseñas tienen un mínimo de ocho caracteres y solo se actualizan cuando se envían. Los roles requieren al menos un permiso activo. Los permisos son catálogos de solo lectura: la API no expone operaciones de creación, edición, activación ni eliminación para ellos.

La respuesta de usuarios está limitada a los datos necesarios para administración y no incluye hashes de contraseña.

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

### Surtidos

Un surtido agrupa productos activos para administracion y sugerencias rapidas en POS. La cantidad de items se calcula en servidor a partir de los productos distintos enviados.

| Metodo | Endpoint | Permiso |
|---|---|---|
| GET | `/api/surtidos` | `surtidos.listar` |
| GET | `/api/surtidos/{id}` | `surtidos.listar` |
| GET | `/api/surtidos/productos-disponibles` | `surtidos.listar` |
| POST | `/api/surtidos` | `surtidos.crear` |
| PUT | `/api/surtidos/{id}` | `surtidos.editar` |
| DELETE | `/api/surtidos/{id}` | `surtidos.desactivar` |
| PUT | `/api/surtidos/{id}/activar` | `surtidos.activar` |
| GET | `/api/surtidos/disponibles` | `ventas.crear` |
| POST | `/api/surtidos/{id}/sugerencia` | `ventas.crear` |

```text
GET /api/surtidos?page=1&size=10&texto=desayuno&estado=activos&sort=nombre&dir=asc
```

`estado` acepta `activos`, `inactivos` y `todos`. `sort` acepta `surtidoId`, `nombre`, `cantidadItems` y `updatedAt`.

Request de alta o edicion:

```json
{
  "nombre": "Desayuno basico",
  "productoIds": [1, 5, 8]
}
```

Se requiere al menos un producto activo. Las relaciones producto-surtido se mantienen con baja logica dentro de la misma transaccion que el surtido.

Request de sugerencia POS:

```json
{
  "presupuesto": 10.00,
  "nombrePrecioId": 1
}
```

La sugerencia se calcula en servidor. Solo usa productos, relaciones y precios activos, precio mayor a cero y stock positivo. Nunca supera el stock por producto; si no existe una alternativa dentro del presupuesto, propone el producto mas economico y marca la respuesta como aproximada.

### Empleados

Un empleado combina datos de `Personas` y `Trabajadores`. Crear un empleado no crea una cuenta de acceso; la administracion de usuarios es un flujo separado.

| Metodo | Endpoint | Permiso |
|---|---|---|
| GET | `/api/trabajadores` | `trabajadores.listar` |
| GET | `/api/trabajadores/{id}` | `trabajadores.listar` |
| POST | `/api/trabajadores` | `trabajadores.crear` |
| PUT | `/api/trabajadores/{id}` | `trabajadores.editar` |
| DELETE | `/api/trabajadores/{id}` | `trabajadores.desactivar` |
| PUT | `/api/trabajadores/{id}/activar` | `trabajadores.activar` |

Listado administrativo paginado:

```text
GET /api/trabajadores?page=1&size=10&texto=ana&cargoId=2&estado=activos&sort=nombre&dir=asc
```

Filtros y ordenamiento:

```text
estado=activos | inactivos | todos
texto busca nombre, apellido, documento y cargo
cargoId filtra por cargo
sort acepta trabajadorId, nombre, apellido, numeroDocumento, cargoNombre, fechaInicio o salario
```

Request para crear o actualizar:

```json
{
  "nombre": "Ana",
  "apellido": "Paredes",
  "tipoDocumentoId": 1,
  "numeroDocumento": "12345678",
  "email": "ana@example.com",
  "telefono": "999888777",
  "direccion": "Av. Central 123",
  "fechaNacimiento": "1994-05-18",
  "cargoId": 2,
  "fechaInicio": "2026-07-16",
  "fechaFin": null,
  "salario": 1800.00
}
```

`fechaFin`, `email`, `telefono` y `direccion` son opcionales. `fechaNacimiento` es obligatoria y el trabajador debe tener al menos 18 años. Si se registra teléfono, debe tener exactamente 9 dígitos y empezar con `9`. Las fechas usan `yyyy-MM-dd`. La API valida documentos duplicados, longitud de documento definida por catalogo, catalogos activos, salario no negativo y fechas coherentes. La baja es logica sobre `Trabajadores.DeletedAt`; no desactiva la persona ni afecta su historial.

Respuesta principal:

```json
{
  "trabajadorId": 7,
  "personaId": 12,
  "persona": {
    "nombre": "Ana",
    "apellido": "Paredes",
    "tipoDocumentoNombre": "DNI",
    "numeroDocumento": "12345678"
  },
  "cargoId": 2,
  "cargoNombre": "Vendedora",
  "fechaInicio": "2026-07-16T00:00:00.000Z",
  "salario": 1800.00,
  "deletedAt": null
}
```

Catalogos requeridos por los formularios:

```text
GET /api/catalogos/tipos-documento
GET /api/catalogos/cargos
```

No crear rutas moviles paralelas: el cliente movil debe consumir estos mismos endpoints y enviar el token JWT en todas las solicitudes.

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
