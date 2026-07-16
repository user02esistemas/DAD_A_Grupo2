# Frontend Web JSP

`PanaderiaWebCliente` es el cliente administrativo web. Usa JSP para estructura de paginas, Tailwind CSS para estilos, Bootstrap Icons para iconos y JavaScript modular para consumir `PanaderiaAPIREST`.

## Regla Principal

```text
JSP / JS -> PanaderiaAPIREST -> RMI -> SQL Server
```

La web no debe consumir RMI ni SQL Server directamente.

## Estructura Base

```text
PanaderiaWebCliente/web/
├── index.jsp
├── login.jsp
├── dashboard.jsp
├── productos/
│   └── index.jsp
├── errores/
│   ├── 401.jsp
│   └── 403.jsp
├── assets/
│   ├── css/
│   │   └── app.css
│   └── js/
│       ├── core/
│       │   ├── api.js
│       │   ├── auth.js
│       │   ├── config.js
│       │   ├── layout.js
│       │   ├── image-input.js
│       │   ├── pagination.js
│       │   ├── permissions.js
│       │   ├── product-prices.js
│       │   ├── sortable-table.js
│       │   ├── storage.js
│       │   └── toast.js
│       └── modules/
│           ├── dashboard.js
│           ├── login.js
│           ├── productos.js
│           ├── productos/
│           │   ├── nuevo.js
│           │   └── editar.js
│           ├── categorias.js
│           └── unidades.js
└── WEB-INF/
    └── fragments/
        ├── head.jspf
        ├── scripts.jspf
        ├── sidebar.jspf
        └── topbar.jspf
```

## Librerias Frontend

Se usan desde CDN:

```text
Tailwind CSS
Bootstrap Icons
```

No se agrego framework JavaScript. Cada modulo usa JavaScript nativo con `type="module"`.

## Diseno Reutilizable

Todo integrante debe seguir:

```text
Documentacion/diseno-web-reutilizable.md
```

La guia define los estilos de tablas y formularios, filtros, ordenamiento por cabecera, paginacion, carga de imagenes y precios dinamicos. Antes de crear un componente nuevo, revisar `assets/js/core/` y reutilizar el modulo existente.

## Configuracion API

Por defecto la web consume:

```text
http://localhost:8082
```

La configuracion vive en:

```text
assets/js/core/config.js
```

Si se necesita cambiar la URL de API en una pagina, definir antes de cargar los modulos:

```html
<script>
    window.PANADERIA_API_BASE_URL = 'http://localhost:8082';
</script>
```

## Cliente API

Usar siempre:

```text
assets/js/core/api.js
```

Ejemplo:

```javascript
import { apiGet } from '../core/api.js';

const productos = await apiGet('/api/productos');
```

`api.js` agrega automaticamente:

```http
Authorization: Bearer TOKEN
```

## Autenticacion

El login esta en:

```text
login.jsp
assets/js/modules/login.js
```

El token, usuario, roles y permisos se guardan en `localStorage`.

Claves usadas:

```text
panaderia.token
panaderia.usuario
panaderia.roles
panaderia.permisos
```

## Permisos En Pantalla

Para ocultar elementos segun permiso:

```html
<button data-permission="productos.crear">Nuevo producto</button>
```

`layout.js` aplica visibilidad automaticamente usando los permisos guardados en sesion.

Para validar manualmente en JS:

```javascript
import { hasPermission } from '../core/permissions.js';

if (hasPermission('productos.editar')) {
    // mostrar accion
}
```

La seguridad real esta en la API. Ocultar botones en frontend no reemplaza validacion backend.

## Eliminacion Logica

La accion `DELETE` en la interfaz desactiva el registro en backend; no borra la fila de SQL Server. Consultar `Documentacion/eliminacion-logica.md` antes de implementar acciones de eliminar, desactivar o reactivar.

## Mensajes De Feedback

La web usa un componente reutilizable de notificaciones tipo toast. No se deben crear mensajes inline que ocupen espacio permanente en la vista para errores, exitos o advertencias.

Archivo:

```text
PanaderiaWebCliente/web/assets/js/core/toast.js
```

Contenedor global:

```html
<div id="toastContainer" class="toast-container"></div>
```

Este contenedor ya esta incluido en:

```text
WEB-INF/fragments/scripts.jspf
login.jsp
```

Tipos disponibles:

```javascript
toastSuccess(message, title)
toastError(message, title)
toastWarning(message, title)
toastInfo(message, title)
showToast({ type, title, message, duration })
```

Ejemplo:

```javascript
import { toastSuccess, toastError, toastWarning } from '../core/toast.js';

toastSuccess('Producto guardado correctamente.');
toastError('No se pudo cargar la informacion.');
toastWarning('La sesion esta por expirar.');
```

Reglas de uso:

- Usar toasts para errores, exitos, advertencias e informacion temporal.
- No agregar bloques de alerta dentro del layout salvo que el mensaje deba permanecer visible por una razon funcional.
- Los toasts aparecen en la esquina superior derecha y no modifican el flujo visual de la pagina.
- Los errores `401` y respuestas de API ya pueden mostrarse desde `api.js` usando este componente.
- Mantener los mensajes cortos y accionables.

## Crear Un Nuevo Modulo Web

Ejemplo para clientes:

1. Crear `web/clientes/index.jsp`.
2. Incluir fragments `head`, `sidebar`, `topbar` y `scripts`.
3. Crear `web/assets/js/modules/clientes.js`.
4. Consumir API con `apiGet`, `apiPost`, `apiPut` o `apiDelete`.
5. Usar `data-permission` en botones y enlaces.
6. Agregar entrada al sidebar con el permiso correcto.

## Patron JSP Recomendado

```jsp
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <% request.setAttribute("pageTitle", "Clientes"); %>
    <%@ include file="../WEB-INF/fragments/head.jspf" %>
</head>
<body>
    <%@ include file="../WEB-INF/fragments/sidebar.jspf" %>
    <div class="min-h-screen lg:pl-72">
        <%@ include file="../WEB-INF/fragments/topbar.jspf" %>
        <main class="p-4 lg:p-8">
            <!-- contenido -->
        </main>
    </div>
    <%@ include file="../WEB-INF/fragments/scripts.jspf" %>
    <script type="module" src="<%= request.getContextPath() %>/assets/js/modules/clientes.js"></script>
</body>
</html>
```

## Que No Hacer

- No llamar RMI desde JSP o JS.
- No conectarse a SQL Server desde la web.
- No duplicar `fetch` manual si puede usarse `api.js`.
- No guardar contrasenas en localStorage.
- No confiar solo en ocultar botones; la API debe validar permisos.
