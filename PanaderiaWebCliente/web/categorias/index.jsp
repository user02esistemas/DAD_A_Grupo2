<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <% request.setAttribute("pageTitle", "Categorías"); %>
    <%@ include file="../WEB-INF/fragments/head.jspf" %>
</head>
<body class="min-h-screen text-stone-900">

    <%@ include file="../WEB-INF/fragments/sidebar.jspf" %>

    <div class="min-h-screen lg:pl-72">

        <%@ include file="../WEB-INF/fragments/topbar.jspf" %>

        <main class="p-4 lg:p-8">

            <section class="mb-6 flex flex-col justify-between gap-4 md:flex-row md:items-center">

                <div>
                    <p class="text-sm font-bold uppercase tracking-wide text-pan-600">
                        Módulo categorías
                    </p>

                    <h1 class="text-3xl font-black text-stone-900">
                        Listado de categorías
                    </h1>
                </div>

                <a
                    href="<%=request.getContextPath()%>/categorias/nuevo.jsp"
                    class="btn-primary"
                    data-permission="categorias.crear">

                    <i class="bi bi-plus-circle"></i>
                    Nueva categoría

                </a>

            </section>

            <section class="overflow-hidden rounded-lg border border-slate-200/80 bg-white shadow-sm">

                <div class="grid gap-3 border-b border-slate-200/80 p-3 xl:grid-cols-[minmax(18rem,1fr)_auto] xl:items-center">

                    <div class="relative w-full md:max-w-md">

                        <i class="bi bi-search pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-slate-400"></i>

                        <input
                            id="searchInput"
                            class="h-10 w-full rounded-md border border-slate-200 bg-slate-50/80 py-2 pl-9 pr-3 text-sm text-stone-900 outline-none transition hover:bg-white focus:border-pan-500/40 focus:bg-white focus:ring-2 focus:ring-pan-500/10"
                            placeholder="Buscar categoría">

                    </div>

                    <div class="flex flex-col gap-3 md:flex-row md:items-center">
                        <select id="statusFilter" class="h-10 cursor-pointer rounded-md border border-slate-200 bg-white px-3 text-sm text-stone-900 outline-none transition focus:border-pan-500/40 focus:ring-2 focus:ring-pan-500/10">
                            <option value="activos">Activos</option>
                            <option value="inactivos">Inactivos</option>
                            <option value="todos">Todos</option>
                        </select>
                        <button
                            id="reloadButton"
                            class="inline-flex h-10 items-center justify-center gap-2 rounded-md border border-slate-200 bg-white px-3 text-sm font-medium text-slate-600 transition hover:border-pan-500/20 hover:bg-orange-50/60 hover:text-pan-600"
                            type="button">

                            <i class="bi bi-arrow-clockwise"></i>
                            Actualizar

                        </button>
                        <button
                            id="resetFiltersButton"
                            class="inline-flex h-10 items-center justify-center gap-2 rounded-md border border-slate-200 bg-white px-3 text-sm font-medium text-slate-600 transition hover:border-pan-500/20 hover:bg-orange-50/60 hover:text-pan-600"
                            type="button">

                            <i class="bi bi-funnel"></i>
                            <span class="hidden sm:inline">Filtros</span>

                        </button>
                    </div>

                </div>

                <div class="overflow-x-auto">

                    <table class="w-full min-w-[760px] text-left text-sm">

                        <thead>

                            <tr class="border-b border-slate-200/80 bg-slate-50/70 text-[11px] font-semibold uppercase tracking-[0.08em] text-slate-500">

                                <th class="px-4 py-3 text-left">
                                    <button type="button" data-sort-field="nombre" class="inline-flex cursor-pointer items-center gap-1.5 transition-colors hover:text-pan-600 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-pan-500">
                                        Nombre <i data-sort-icon class="bi bi-arrow-down-up text-[13px]"></i>
                                    </button>
                                </th>

                                <th class="px-4 py-3 text-left">
                                    Descripción
                                </th>

                                <th class="px-4 py-3 text-left">
                                    Estado
                                </th>

                                <th class="px-4 py-3 text-right">
                                    Acciones
                                </th>

                            </tr>

                        </thead>

                        <tbody
                            id="categoriesTable"
                            class="divide-y divide-slate-100 bg-white">

                        </tbody>

                    </table>

                </div>

                <div id="categoriesPagination"></div>

            </section>

        </main>

    </div>

    <!-- Modal Ver Categoría -->

    <div id="categoryModal"
         class="fixed inset-0 z-50 hidden items-center justify-center bg-black/50">

        <div class="w-full max-w-lg rounded-2xl bg-white shadow-2xl">

            <div class="flex items-center justify-between border-b px-6 py-4">

                <h2 class="text-xl font-black">
                    Información de la categoría
                </h2>

                <button
                    id="closeCategoryModal"
                    class="text-2xl text-stone-500 hover:text-black"
                    type="button">

                    &times;

                </button>

            </div>

            <div class="grid gap-4 p-6">

                <div>

                    <label class="text-xs text-stone-500">
                        Nombre
                    </label>

                    <div id="modalNombre" class="font-bold"></div>

                </div>

                <div>

                    <label class="text-xs text-stone-500">
                        Descripción
                    </label>

                    <div id="modalDescripcion"></div>

                </div>

            </div>

            <div class="flex justify-end border-t px-6 py-4">

                <button
                    id="closeCategoryButton"
                    class="btn-secondary"
                    type="button">

                    Cerrar

                </button>

            </div>

        </div>

    </div>

    <%@ include file="../WEB-INF/fragments/scripts.jspf" %>

    <script
        type="module"
        src="<%=request.getContextPath()%>/assets/js/modules/categorias.js">
    </script>

</body>
</html>
