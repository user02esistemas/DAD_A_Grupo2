# Permisos De Base De Datos

Los permisos reales estan en la tabla `Permisos`, columna `Nombre`.

Estos nombres deben coincidir con `PanaderiaAPIREST/src/security/Permisos.java`.

## Productos

```text
productos.listar
productos.ver
productos.crear
productos.editar
productos.eliminar
productos.activar
productos.desactivar
```

## Categorias

```text
categorias.listar
categorias.crear
categorias.editar
categorias.eliminar
categorias.activar
categorias.desactivar
```

## Unidades

```text
unidades.listar
unidades.crear
unidades.editar
unidades.eliminar
unidades.activar
unidades.desactivar
```

## Precios

```text
precios.listar
precios.crear
precios.editar
precios.eliminar
precios.activar
precios.desactivar
```

## Ventas

```text
ventas.listar
ventas.crear
ventas.ver
ventas.detalle
ventas.anular
```

## Clientes

```text
clientes.listar
clientes.crear
clientes.editar
clientes.eliminar
clientes.activar
clientes.desactivar
```

## Usuarios

```text
usuarios.listar
usuarios.crear
usuarios.editar
usuarios.eliminar
usuarios.roles
usuarios.permisos
```

## Reportes

```text
reportes.ventas
reportes.productos
reportes.clientes
reportes.listar
reportes.crear
reportes.editar
```

## Trabajadores

```text
trabajadores.listar
trabajadores.crear
trabajadores.editar
trabajadores.eliminar
trabajadores.activar
trabajadores.desactivar
```

## Permisos

```text
permisos.listar
permisos.crear
permisos.editar
permisos.eliminar
permisos.activar
permisos.desactivar
```

## Surtidos

```text
surtidos.listar
surtidos.crear
surtidos.editar
surtidos.eliminar
surtidos.activar
surtidos.desactivar
```

## Roles

```text
roles.listar
roles.crear
roles.editar
roles.eliminar
roles.activar
roles.desactivar
```

## Permisos Usados Actualmente Por La API

| Endpoint | Permiso |
|---|---|
| `GET /api/productos` | `productos.listar` |
| `GET /api/productos/{id}` | `productos.ver` |
| `GET /api/productos/{id}/stock` | `productos.ver` |
| `GET /api/catalogos/categorias` | `categorias.listar` |
| `GET /api/catalogos/unidades-medida` | `unidades.listar` |

Los demas endpoints de catalogos actuales requieren token valido, pero aun no tienen permiso especifico definido en esta lista.
