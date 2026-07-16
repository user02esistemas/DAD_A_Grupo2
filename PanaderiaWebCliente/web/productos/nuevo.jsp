<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <% request.setAttribute("pageTitle", "Nuevo producto"); %>
    <%@ include file="../WEB-INF/fragments/head.jspf" %>
</head>
<body class="min-h-screen text-stone-900">
    <%@ include file="../WEB-INF/fragments/sidebar.jspf" %>

    <div class="min-h-screen lg:pl-72">
        <%@ include file="../WEB-INF/fragments/topbar.jspf" %>

        <main class="mx-auto w-full max-w-6xl p-4 lg:p-8">
            <header class="mb-5 flex flex-col gap-4 border-b border-slate-200/80 pb-4 md:flex-row md:items-end md:justify-between">
                <div>
                    <p class="text-xs font-semibold uppercase tracking-[0.08em] text-pan-600">Módulo productos</p>
                    <h1 class="mt-1 text-2xl font-semibold tracking-[-0.02em] text-stone-900">Nuevo producto</h1>
                </div>
            </header>

            <section class="rounded-lg border border-slate-200/80 bg-white p-5 shadow-sm sm:p-6">
                <div class="grid gap-6 lg:grid-cols-[0.8fr_1.2fr]">
                    <section class="space-y-4 rounded-lg border border-slate-200/80 bg-slate-50/50 p-4">
                        <div class="flex items-center justify-between border-b border-slate-200/80 pb-3">
                            <h2 class="text-xs font-semibold uppercase tracking-[0.08em] text-slate-500">Imagen</h2>
                            <button id="removePhotoButton" class="inline-flex h-8 items-center gap-1 rounded-md px-2 text-xs font-semibold text-slate-500 transition hover:bg-slate-100 hover:text-red-600" type="button">
                                <i class="bi bi-trash"></i> Quitar
                            </button>
                        </div>

                        <div class="relative aspect-square overflow-hidden rounded-lg border border-dashed border-slate-300 bg-white">
                            <img id="fotoPreview" class="hidden h-full w-full object-cover" alt="Vista previa del producto">
                            <div id="fotoPlaceholder" class="flex h-full flex-col items-center justify-center text-slate-400">
                                <i class="bi bi-image mb-2 text-4xl"></i>
                                <span class="text-xs font-medium">Sin imagen</span>
                            </div>
                            <label class="absolute inset-0 flex cursor-pointer items-center justify-center bg-slate-950/45 text-sm font-semibold text-white opacity-0 transition-opacity hover:opacity-100 focus-within:opacity-100">
                                <span class="inline-flex items-center gap-2 rounded-md bg-slate-950/35 px-3 py-2 backdrop-blur-sm">
                                    <i class="bi bi-upload"></i> Seleccionar imagen
                                </span>
                                <input id="fotoArchivo" type="file" accept="image/jpeg,image/png,image/webp,image/gif" class="sr-only">
                            </label>
                        </div>
                        <p class="text-xs text-slate-500">JPG, PNG, WEBP o GIF. Máximo 2 MB.</p>
                    </section>

                    <section class="space-y-4 rounded-lg border border-slate-200/80 bg-white p-4">
                        <div class="flex items-center justify-between border-b border-slate-200/80 pb-3">
                            <h2 class="text-xs font-semibold uppercase tracking-[0.08em] text-slate-500">Datos</h2>
                        </div>

                        <div>
                            <label for="nombre" class="mb-1.5 block text-sm font-medium text-stone-900">Nombre del producto</label>
                            <input id="nombre" class="h-10 w-full rounded-md border border-slate-200 bg-white px-3 text-sm text-stone-900 outline-none transition focus:border-pan-500/40 focus:ring-2 focus:ring-pan-500/10" type="text" placeholder="Ej: Pan francés">
                        </div>

                        <div class="grid gap-4 md:grid-cols-2">
                            <div>
                                <label for="categoria" class="mb-1.5 block text-sm font-medium text-stone-900">Categoría</label>
                                <select id="categoria" class="h-10 w-full cursor-pointer rounded-md border border-slate-200 bg-white px-3 text-sm text-stone-900 outline-none transition focus:border-pan-500/40 focus:ring-2 focus:ring-pan-500/10"></select>
                            </div>
                            <div>
                                <label for="unidadMedida" class="mb-1.5 block text-sm font-medium text-stone-900">Unidad de medida</label>
                                <select id="unidadMedida" class="h-10 w-full cursor-pointer rounded-md border border-slate-200 bg-white px-3 text-sm text-stone-900 outline-none transition focus:border-pan-500/40 focus:ring-2 focus:ring-pan-500/10"></select>
                            </div>
                            <div>
                                <label for="medida" class="mb-1.5 block text-sm font-medium text-stone-900">Medida</label>
                                <input id="medida" type="number" step="0.01" min="0" class="h-10 w-full rounded-md border border-slate-200 bg-white px-3 text-sm text-stone-900 outline-none transition focus:border-pan-500/40 focus:ring-2 focus:ring-pan-500/10" placeholder="Ej: 1.00">
                            </div>
                        </div>

                        <div>
                            <label for="descripcion" class="mb-1.5 block text-sm font-medium text-stone-900">Descripción</label>
                            <textarea id="descripcion" rows="4" class="w-full rounded-md border border-slate-200 bg-white px-3 py-2 text-sm text-stone-900 outline-none transition focus:border-pan-500/40 focus:ring-2 focus:ring-pan-500/10" placeholder="Detalles adicionales del producto"></textarea>
                        </div>
                    </section>
                </div>

                <section class="mt-6 rounded-lg border border-slate-200/80 bg-white p-4">
                    <div class="mb-4 flex items-center justify-between border-b border-slate-200/80 pb-3">
                        <h2 class="text-xs font-semibold uppercase tracking-[0.08em] text-slate-500">Inventario</h2>
                    </div>
                    <div class="grid gap-4 md:grid-cols-2">
                        <div>
                            <label for="stock" class="mb-1.5 block text-sm font-medium text-stone-900">Stock inicial</label>
                            <input id="stock" type="number" min="0" value="0" class="h-10 w-full rounded-md border border-slate-200 bg-white px-3 text-sm text-stone-900 outline-none transition focus:border-pan-500/40 focus:ring-2 focus:ring-pan-500/10">
                        </div>
                        <div>
                            <label for="unidadVentaMinima" class="mb-1.5 block text-sm font-medium text-stone-900">Unidad mínima de venta</label>
                            <input id="unidadVentaMinima" type="number" min="1" value="1" class="h-10 w-full rounded-md border border-slate-200 bg-white px-3 text-sm text-stone-900 outline-none transition focus:border-pan-500/40 focus:ring-2 focus:ring-pan-500/10">
                        </div>
                    </div>
                </section>

                <section class="mt-6 rounded-lg border border-slate-200/80 bg-slate-50/50 p-4">
                    <div class="mb-4 flex items-center justify-between gap-3 border-b border-slate-200/80 pb-3">
                        <h2 class="text-xs font-semibold uppercase tracking-[0.08em] text-slate-500">Precios</h2>
                        <button id="addPriceButton" type="button" class="inline-flex h-9 items-center gap-2 rounded-md border border-pan-500/20 bg-orange-50/70 px-3 text-xs font-semibold text-pan-600 transition hover:bg-orange-100">
                            <i class="bi bi-plus-lg"></i> Agregar precio
                        </button>
                    </div>
                    <div id="priceRows" class="space-y-2"></div>
                    <p id="priceHint" class="mt-3 text-xs text-slate-500">Puede registrar uno o más precios. No se puede repetir un tipo de precio.</p>
                </section>

                <div class="mt-6 flex flex-col-reverse gap-2 border-t border-slate-200/80 pt-4 sm:flex-row sm:justify-end">
                    <a href="<%=request.getContextPath()%>/productos/" class="inline-flex h-10 items-center justify-center rounded-md border border-slate-200 bg-white px-4 text-sm font-semibold text-slate-600 transition hover:bg-slate-50">Cancelar</a>
                    <button id="saveButton" class="inline-flex h-10 items-center justify-center gap-2 rounded-md bg-pan-600 px-5 text-sm font-semibold text-white transition hover:bg-pan-500" type="button">
                        <i class="bi bi-check-circle"></i> Crear producto
                    </button>
                </div>
            </section>
        </main>
    </div>

    <%@ include file="../WEB-INF/fragments/scripts.jspf" %>
    <script type="module" src="<%=request.getContextPath()%>/assets/js/modules/productos/nuevo.js"></script>
</body>
</html>
