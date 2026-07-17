# Contratos RMI

`PanaderiaRMIInterface` es la libreria contractual compartida entre servidor RMI y API REST.

## Estructura

```text
PanaderiaRMIInterface/src/
├── dto/
│   ├── catalogo/
│   ├── caja/
│   ├── persona/
│   ├── producto/
│   ├── reporte/
│   ├── seguridad/
│   └── venta/
└── rmi/
    ├── ICatalogoService.java
    ├── ICajaService.java
    ├── IProductoService.java
    ├── IPersonaService.java
    ├── IVentaService.java
    ├── ISeguridadService.java
    └── IReporteService.java
```

## Reglas

- Todos los DTO deben implementar `Serializable`.
- Toda interfaz RMI debe extender `Remote`.
- Todo metodo RMI debe declarar `throws RemoteException`.
- No agregar JDBC, SQL, JWT ni controladores REST en este proyecto.
- Si se cambia una firma RMI, se debe actualizar servidor y API.

## Interfaces

### `ICatalogoService`

Usado para combos y catalogos comunes:

```text
listarCategorias
listarUnidadesMedida
listarMetodosPago
listarComprobantes
listarTiposDocumento
listarCargos
listarNombresPrecio
```

### `ICajaService`

Usado para apertura, cierre, movimientos y resumen de caja:

```text
listarCajas
buscarCajaPorId
abrirCaja
cerrarCaja
obtenerSesionAbierta
listarSesionesCaja
registrarMovimientoCaja
anularMovimientoCaja
listarMovimientosCaja
obtenerResumenCaja
```

### `IProductoService`

Usado para productos, stock, precios y surtidos:

```text
listarProductos
buscarProductoPorId
registrarProducto
actualizarProducto
eliminarProducto
consultarStock
actualizarStock
listarPreciosPorProducto
guardarPrecio
listarSurtidos
listarSurtidosPaginado
buscarSurtidoPorId
registrarSurtido
actualizarSurtido
desactivarSurtido
activarSurtido
sugerirSurtido
```

### `ISeguridadService`

Usado por la API para login y permisos:

```text
login
buscarUsuarioPorNombre
listarPermisosPorUsuario
listarRolesPorUsuario
listarUsuarios
listarRoles
listarUsuariosPaginado
buscarUsuarioPorId
registrarUsuario
actualizarUsuario
desactivarUsuario
activarUsuario
listarRolesPaginado
buscarRolPorId
registrarRol
actualizarRol
desactivarRol
activarRol
listarPermisosPorRol
listarPermisosPaginado
listarPersonasDisponibles
```

### `IPersonaService`

Clientes y trabajadores:

```text
listarClientes
buscarClientePorId
registrarCliente
actualizarCliente
eliminarCliente
listarTrabajadores
listarTrabajadoresPaginado
buscarTrabajadorPorId
registrarTrabajador
actualizarTrabajador
desactivarTrabajador
activarTrabajador
obtenerTrabajadorIdPorUsuarioId
```

### `IVentaService`

Ventas y detalle:

```text
registrarVenta
listarVentas
buscarVentaPorId
listarDetalleVenta
```

### `IReporteService`

Reportes e indicadores:

```text
obtenerDashboard
obtenerReporteVentas(fecha opcional yyyy-MM-dd)
reporteVentasPorRango(fechaInicio, fechaFin yyyy-MM-dd)
reporteVentas(Date fechaInicio, Date fechaFin) [compatibilidad]
```

## Servicios Publicados Por RMI

```text
catalogoService
cajaService
productoService
personaService
ventaService
seguridadService
reporteService
```

La API los localiza desde `PanaderiaAPIREST/src/rmi/RMIServiceLocator.java`.
