# Guia De Diseno Web Reutilizable

Esta guia define el patron visual y los modulos JavaScript que todo integrante debe reutilizar en `PanaderiaWebCliente`.

## Regla Principal

No copiar controles de paginacion, ordenamiento, imagen, precios, llamadas HTTP o mensajes de error dentro de cada modulo. Primero revisar `web/assets/js/core/` y reutilizar el componente existente.

```text
JSP estructura la pantalla
  -> modules/modulo.js coordina interacciones
     -> core/*.js resuelve comportamiento compartido
        -> api.js consume PanaderiaAPIREST
```

## Modulos Core Obligatorios

| Archivo | Uso |
|---|---|
| `api.js` | Todas las solicitudes HTTP autenticadas. |
| `toast.js` | Mensajes temporales de exito, error, advertencia e informacion. |
| `permissions.js` | Mostrar u ocultar acciones visuales por permiso. |
| `pagination.js` | Paginacion de cualquier listado administrativo. |
| `sortable-table.js` | Ordenamiento desde cabeceras de tablas. |
| `image-input.js` | Seleccion, previsualizacion y eliminacion de imagenes. |
| `product-prices.js` | Lista dinamica de precios sin tipos duplicados. Solo productos. |

No usar `fetch` directamente en modulos de pantalla. Usar `apiGet`, `apiPost`, `apiPut` o `apiDelete` desde `api.js`.

## Lenguaje Visual

Usar Tailwind y Bootstrap Icons ya cargados en `WEB-INF/fragments/head.jspf`.

### Contenedores

Pantalla:

```html
<main class="mx-auto w-full max-w-6xl p-4 lg:p-8">
```

Seccion principal o tabla:

```html
<section class="overflow-hidden rounded-lg border border-slate-200/80 bg-white shadow-sm">
```

Seccion de formulario:

```html
<section class="rounded-lg border border-slate-200/80 bg-white p-4">
```

Seccion secundaria de formulario:

```html
<section class="rounded-lg border border-slate-200/80 bg-slate-50/50 p-4">
```

No crear tarjetas con radios, sombras o colores distintos sin una necesidad funcional.

### Encabezado De Pantalla

```html
<header class="mb-5 flex flex-col gap-4 border-b border-slate-200/80 pb-4 md:flex-row md:items-end md:justify-between">
    <div>
        <p class="text-xs font-semibold uppercase tracking-[0.08em] text-pan-600">Modulo</p>
        <h1 class="mt-1 text-2xl font-semibold tracking-[-0.02em] text-stone-900">Listado</h1>
    </div>
</header>
```

### Campos Y Botones

Campo de filtro o formulario:

```html
<input class="h-10 w-full rounded-md border border-slate-200 bg-white px-3 text-sm text-stone-900 outline-none transition focus:border-pan-500/40 focus:ring-2 focus:ring-pan-500/10">
```

Boton secundario:

```html
<button class="inline-flex h-10 items-center justify-center gap-2 rounded-md border border-slate-200 bg-white px-3 text-sm font-medium text-slate-600 transition hover:border-pan-500/20 hover:bg-orange-50/60 hover:text-pan-600">
```

Boton principal:

```html
<button class="inline-flex h-10 items-center justify-center gap-2 rounded-md bg-pan-600 px-5 text-sm font-semibold text-white transition hover:bg-pan-500">
```

Usar `rounded-md`, no `rounded-xl`, para nuevos controles administrativos.

## Listados Administrativos

Todo listado que pueda crecer debe paginarse en backend y debe enviar:

```text
page
size
texto
sort
dir
```

Aplicar solo filtros funcionales del modulo. No agregar filtros por cada columna sin necesidad.

### Estructura De Filtros

```html
<div class="grid gap-3 border-b border-slate-200/80 p-3 xl:grid-cols-[minmax(18rem,1fr)_auto] xl:items-center">
    <div class="relative">
        <!-- busqueda -->
    </div>
    <div class="grid grid-cols-2 gap-2 sm:grid-cols-3 xl:flex xl:items-center">
        <!-- filtros del modulo, actualizar y limpiar filtros -->
    </div>
</div>
```

Siempre incluir un boton `Filtros` que limpie busqueda, filtros propios, orden por defecto y vuelva a pagina 1.

### Tabla Y Ordenamiento

La tabla usa este patron:

```html
<div class="overflow-x-auto">
    <table class="w-full min-w-[760px] text-left text-sm">
        <thead>
            <tr class="border-b border-slate-200/80 bg-slate-50/70 text-[11px] font-semibold uppercase tracking-[0.08em] text-slate-500">
                <th class="px-4 py-3">
                    <button type="button" data-sort-field="nombre" class="inline-flex cursor-pointer items-center gap-1.5 transition-colors hover:text-pan-600">
                        Nombre <i data-sort-icon class="bi bi-arrow-down-up text-[13px]"></i>
                    </button>
                </th>
            </tr>
        </thead>
        <tbody class="divide-y divide-slate-100 bg-white"></tbody>
    </table>
</div>
```

Fila:

```html
<tr class="group transition-colors duration-150 hover:bg-orange-50/35">
```

No agregar selects externos para ordenar cuando la columna ya puede ordenar desde la cabecera.

En el modulo JavaScript:

```javascript
import { nextSort, updateSortHeaders } from '../core/sortable-table.js';

let currentSort = 'idDelModulo';
let currentDir = 'desc';

document.querySelectorAll('[data-sort-field]').forEach((button) => {
    button.addEventListener('click', () => {
        const next = nextSort(currentSort, currentDir, button.dataset.sortField);
        currentSort = next.sort;
        currentDir = next.dir;
        loadRecords(1);
    });
});

updateSortHeaders(document, currentSort, currentDir);
```

Solo declarar `data-sort-field` para campos que la API permite ordenar.

El orden por defecto de un listado administrativo debe ser el identificador descendente (`id DESC`) para mostrar primero los registros creados mas recientemente. El boton de limpiar filtros debe restaurar ese orden.

### Paginacion

Agregar un contenedor vacio despues de la tabla:

```html
<div id="recordsPagination"></div>
```

Usar siempre el componente compartido:

```javascript
import { renderPagination } from '../core/pagination.js';

renderPagination({
    container: document.getElementById('recordsPagination'),
    pageData,
    onPageChange: loadRecords
});
```

`pageData` debe incluir `items`, `page`, `size`, `total` y `totalPages`.

El componente ya muestra rango de registros, pagina actual, inicio, anterior, numeros con elipsis, siguiente y final. No crear otro paginador en el modulo.

## Formularios

Separar formularios largos en bloques con titulo:

```text
Imagen
Datos
Inventario
Precios o datos comerciales
Acciones
```

Para formularios con imagen y datos principales usar dos columnas en escritorio:

```html
<div class="grid gap-6 lg:grid-cols-[0.8fr_1.2fr]">
    <!-- imagen -->
    <!-- datos -->
</div>
```

En movil el grid se convierte en una columna automaticamente.

### Imagen De Producto

Nunca pedir una URL manual de imagen. Usar:

```html
<input id="fotoArchivo" type="file" accept="image/jpeg,image/png,image/webp,image/gif" class="sr-only">
```

Inicializar el componente:

```javascript
import { setupImageInput } from '../../core/image-input.js';

const imageInput = setupImageInput({
    fileInputId: 'fotoArchivo',
    previewId: 'fotoPreview',
    placeholderId: 'fotoPlaceholder',
    removeButtonId: 'removePhotoButton',
    onError: toastError
});
```

Reglas:

- Aceptar JPG, PNG, WEBP o GIF.
- Limitar el archivo a 2 MB.
- Mostrar la previsualizacion local antes de guardar.
- Para productos, enviar la imagen a `POST /api/productos/{id}/imagen` despues de crear o actualizar el producto.
- Usar `DELETE /api/productos/{id}/imagen` al quitar una imagen existente.
- No guardar imagenes en `localStorage` ni como Data URL en la base de datos.

### Precios De Producto

Usar `product-prices.js`, no un unico campo de precio fijo:

```javascript
import { setupProductPrices } from '../../core/product-prices.js';

const priceManager = setupProductPrices({
    containerId: 'priceRows',
    addButtonId: 'addPriceButton',
    priceTypes: nombresPrecio,
    onError: toastError
});
```

Reglas:

- Cada fila tiene tipo de precio, monto y accion de quitar.
- No repetir `nombreId`; el componente bloquea los tipos usados y valida antes de guardar.
- Crear: `POST /api/productos/{id}/precios`.
- Editar: `PUT /api/productos/{id}/precios/{precioId}`.
- Eliminar: `DELETE /api/productos/{id}/precios/{precioId}`.

## Acciones Por Permiso

Usar `data-permission` en acciones estaticas y `hasPermission` en acciones generadas desde JavaScript.

```javascript
if (hasPermission('productos.editar')) {
    // renderizar boton editar
}
```

La interfaz solo adapta visibilidad. La API REST debe seguir validando el permiso.

## Checklist Antes De Integrar

- La pantalla incluye fragments de JSP comunes.
- Las solicitudes usan `api.js`.
- Los mensajes usan `toast.js`.
- El listado usa paginacion y ordenamiento desde `core/`.
- El boton de limpiar filtros vuelve a pagina 1 y aplica valores por defecto.
- Los campos y tablas siguen los estilos `slate` definidos en esta guia.
- No se duplicaron componentes existentes.
- La pantalla responde correctamente en movil y escritorio.
- El backend valida permisos y datos, no solo la interfaz.

## Que No Hacer

- No crear un segundo componente de paginacion u ordenamiento.
- No filtrar ni ordenar en memoria un listado que ya es paginado por API.
- No pedir URLs de imagen al usuario.
- No repetir tipos de precio para un producto.
- No usar alertas permanentes para feedback; usar toasts.
- No crear endpoints separados para web y movil cuando la funcionalidad es compartida.
