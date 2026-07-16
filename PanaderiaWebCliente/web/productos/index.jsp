<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <% request.setAttribute("pageTitle", "Productos"); %>
    <%@ include file="../WEB-INF/fragments/head.jspf" %>
</head>
<body class="min-h-screen text-stone-900">
    <%@ include file="../WEB-INF/fragments/sidebar.jspf" %>
    <div class="min-h-screen lg:pl-72">
        <%@ include file="../WEB-INF/fragments/topbar.jspf" %>

        <main class="p-4 lg:p-8">
            <section class="mb-6 flex flex-col justify-between gap-4 md:flex-row md:items-center">
                <div>
                    <p class="text-sm font-bold uppercase tracking-wide text-pan-600">Modulo productos</p>
                    <h1 class="text-3xl font-black text-stone-900">Listado de productos</h1>
                </div>
                <a
                    href="<%=request.getContextPath()%>/productos/nuevo.jsp"
                    class="btn-primary"
                    data-permission="productos.crear">

                    <i class="bi bi-plus-circle"></i>
                    Nuevo producto

                </a>
            </section>

            <section class="overflow-hidden rounded-lg border border-slate-200/80 bg-white shadow-sm">
                <div class="grid gap-3 border-b border-slate-200/80 p-3 xl:grid-cols-[minmax(18rem,1fr)_auto] xl:items-center">
                    <div class="relative w-full md:max-w-md">
                        <i class="bi bi-search pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-slate-400"></i>
                        <input id="searchInput" class="h-10 w-full rounded-md border border-slate-200 bg-slate-50/80 py-2 pl-9 pr-3 text-sm text-stone-900 outline-none transition hover:bg-white focus:border-pan-500/40 focus:bg-white focus:ring-2 focus:ring-pan-500/10" placeholder="Buscar por nombre, descripci&oacute;n o categor&iacute;a">
                    </div>
                    <div class="grid grid-cols-2 gap-2 sm:grid-cols-3 xl:flex xl:items-center">
                        <select id="categoryFilter" class="h-10 cursor-pointer rounded-md border border-slate-200 bg-white px-3 text-sm text-stone-900 outline-none transition focus:border-pan-500/40 focus:ring-2 focus:ring-pan-500/10"></select>
                        <select id="statusFilter" class="h-10 cursor-pointer rounded-md border border-slate-200 bg-white px-3 text-sm text-stone-900 outline-none transition focus:border-pan-500/40 focus:ring-2 focus:ring-pan-500/10">
                            <option value="activos">Activos</option>
                            <option value="inactivos">Inactivos</option>
                            <option value="todos">Todos</option>
                        </select>
                        <label class="flex h-10 cursor-pointer items-center gap-2 rounded-md border border-slate-200 bg-white px-3 text-sm font-medium text-slate-600 transition hover:bg-slate-50">
                            <input id="lowStockFilter" type="checkbox">
                            Stock bajo
                        </label>
                        <button id="reloadButton" class="inline-flex h-10 items-center justify-center gap-2 rounded-md border border-slate-200 bg-white px-3 text-sm font-medium text-slate-600 transition hover:border-pan-500/20 hover:bg-orange-50/60 hover:text-pan-600" type="button">
                            <i class="bi bi-arrow-clockwise"></i>
                            Actualizar
                        </button>
                        <button id="resetFiltersButton" class="inline-flex h-10 items-center justify-center gap-2 rounded-md border border-slate-200 bg-white px-3 text-sm font-medium text-slate-600 transition hover:border-pan-500/20 hover:bg-orange-50/60 hover:text-pan-600" type="button">
                            <i class="bi bi-funnel"></i>
                            <span class="hidden sm:inline">Filtros</span>
                        </button>
                    </div>
                </div>

                <div class="overflow-x-auto">
                    <table class="w-full min-w-[900px] text-left text-sm">
                        <thead>
                            <tr class="border-b border-slate-200/80 bg-slate-50/70 text-[11px] font-semibold uppercase tracking-[0.08em] text-slate-500">
                                <th class="px-4 py-3">
                                    <button type="button" data-sort-field="nombre" class="inline-flex cursor-pointer items-center gap-1.5 transition-colors hover:text-pan-600 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-pan-500">
                                        Producto <i data-sort-icon class="bi bi-arrow-down-up text-[13px]"></i>
                                    </button>
                                </th>
                                <th class="px-4 py-3">
                                    <button type="button" data-sort-field="categoriaNombre" class="inline-flex cursor-pointer items-center gap-1.5 transition-colors hover:text-pan-600 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-pan-500">
                                        Categor&iacute;a <i data-sort-icon class="bi bi-arrow-down-up text-[13px]"></i>
                                    </button>
                                </th>
                                <th class="px-4 py-3">Unidad</th>
                                <th class="px-4 py-3 text-right">
                                    <button type="button" data-sort-field="stock" class="inline-flex cursor-pointer items-center gap-1.5 transition-colors hover:text-pan-600 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-pan-500">
                                        Stock <i data-sort-icon class="bi bi-arrow-down-up text-[13px]"></i>
                                    </button>
                                </th>
                                <th class="px-4 py-3">Estado</th>
                                <th class="w-12 px-2 py-3 text-right"><span class="sr-only">Acciones</span></th>
                            </tr>
                        </thead>
                        <tbody id="productsTable" class="divide-y divide-slate-100 bg-white"></tbody>
                    </table>
                </div>
                <div id="productsPagination"></div>
            </section>
        </main>
    </div>
        
        <!-- Modal Ver Producto -->
<div id="productModal"
     class="fixed inset-0 z-50 hidden items-center justify-center bg-black/50">

    <div class="w-full max-w-2xl rounded-2xl bg-white shadow-2xl">

        <div class="flex items-center justify-between border-b px-6 py-4">

            <h2 class="text-xl font-black">
                Información del producto
            </h2>

            <button id="closeProductModal"
                    class="text-2xl text-stone-500 hover:text-black"
                    type="button">
                &times;
            </button>

        </div>

        <div class="grid grid-cols-2 gap-4 p-6">

            <div>
                <label class="text-xs text-stone-500">Nombre</label>
                <div id="modalNombre" class="font-bold"></div>
            </div>

            <div>
                <label class="text-xs text-stone-500">Categoría</label>
                <div id="modalCategoria"></div>
            </div>

            <div>
                <label class="text-xs text-stone-500">Unidad</label>
                <div id="modalUnidad"></div>
            </div>

            <div>
                <label class="text-xs text-stone-500">Stock</label>
                <div id="modalStock"></div>
            </div>

            <div class="col-span-2">
                <label class="text-xs text-stone-500">Descripción</label>
                <div id="modalDescripcion"></div>
            </div>

            <div class="col-span-2">
                <label class="text-xs text-stone-500">Precios</label>
                <div id="modalPrecios"></div>
            </div>

        </div>

        <div class="flex justify-end border-t px-6 py-4">

            <button id="closeProductButton"
                    class="btn-secondary"
                    type="button">
                Cerrar
            </button>

        </div>

    </div>

</div>

    <%@ include file="../WEB-INF/fragments/scripts.jspf" %>
    <script type="module" src="<%= request.getContextPath() %>/assets/js/modules/productos.js"></script>
</body>
</html>
