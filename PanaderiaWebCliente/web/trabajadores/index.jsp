<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <% request.setAttribute("pageTitle", "Empleados"); %>
    <%@ include file="../WEB-INF/fragments/head.jspf" %>
</head>
<body class="min-h-screen text-stone-900">
    <%@ include file="../WEB-INF/fragments/sidebar.jspf" %>
    <div class="min-h-screen lg:pl-72">
        <%@ include file="../WEB-INF/fragments/topbar.jspf" %>
        <main class="mx-auto w-full max-w-7xl p-4 lg:p-8" data-permission="trabajadores.listar">
            <header class="mb-5 flex flex-col gap-4 border-b border-slate-200/80 pb-4 md:flex-row md:items-end md:justify-between">
                <div class="flex items-center gap-3">
                    <div class="flex h-10 w-10 items-center justify-center rounded-lg bg-orange-50 text-pan-600 ring-1 ring-orange-100"><i class="bi bi-person-badge text-lg"></i></div>
                    <div>
                        <p class="text-xs font-semibold uppercase tracking-[0.08em] text-pan-600">Administraci&oacute;n</p>
                        <h1 class="mt-1 text-2xl font-semibold tracking-[-0.02em] text-stone-900">Empleados</h1>
                        <p class="mt-1 text-sm text-slate-500">Gestiona informaci&oacute;n personal, cargos y vigencia laboral.</p>
                    </div>
                </div>
                <a href="<%= request.getContextPath() %>/trabajadores/nuevo.jsp" class="inline-flex h-10 items-center justify-center gap-2 rounded-md bg-pan-600 px-4 text-sm font-semibold text-white transition hover:bg-pan-500" data-permission="trabajadores.crear"><i class="bi bi-person-plus"></i> Nuevo empleado</a>
            </header>

            <section class="overflow-hidden rounded-lg border border-slate-200/80 bg-white shadow-sm">
                <div class="grid gap-3 border-b border-slate-200/80 p-3 xl:grid-cols-[minmax(18rem,1fr)_auto] xl:items-center">
                    <div class="relative w-full md:max-w-md">
                        <i class="bi bi-search pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-slate-400"></i>
                        <input id="searchInput" class="h-10 w-full rounded-md border border-slate-200 bg-slate-50/80 py-2 pl-9 pr-3 text-sm text-stone-900 outline-none transition hover:bg-white focus:border-pan-500/40 focus:bg-white focus:ring-2 focus:ring-pan-500/10" type="search" placeholder="Buscar por nombre, documento o cargo">
                    </div>
                    <div class="grid grid-cols-2 gap-2 sm:grid-cols-3 xl:flex xl:items-center">
                        <select id="cargoFilter" class="h-10 cursor-pointer rounded-md border border-slate-200 bg-white px-3 text-sm text-stone-900 outline-none transition focus:border-pan-500/40 focus:ring-2 focus:ring-pan-500/10"><option value="">Todos los cargos</option></select>
                        <select id="statusFilter" class="h-10 cursor-pointer rounded-md border border-slate-200 bg-white px-3 text-sm text-stone-900 outline-none transition focus:border-pan-500/40 focus:ring-2 focus:ring-pan-500/10"><option value="activos">Activos</option><option value="inactivos">Inactivos</option><option value="todos">Todos</option></select>
                        <button id="reloadButton" class="inline-flex h-10 items-center justify-center gap-2 rounded-md border border-slate-200 bg-white px-3 text-sm font-medium text-slate-600 transition hover:border-pan-500/20 hover:bg-orange-50/60 hover:text-pan-600" type="button"><i class="bi bi-arrow-clockwise"></i> Actualizar</button>
                        <button id="resetFiltersButton" class="inline-flex h-10 items-center justify-center gap-2 rounded-md border border-slate-200 bg-white px-3 text-sm font-medium text-slate-600 transition hover:border-pan-500/20 hover:bg-orange-50/60 hover:text-pan-600" type="button"><i class="bi bi-funnel"></i><span class="hidden sm:inline"> Filtros</span></button>
                    </div>
                </div>
                <div class="overflow-x-auto">
                    <table class="w-full min-w-[980px] text-left text-sm">
                        <thead><tr class="border-b border-slate-200/80 bg-slate-50/70 text-[11px] font-semibold uppercase tracking-[0.08em] text-slate-500">
                            <th class="px-4 py-3"><button type="button" data-sort-field="nombre" class="inline-flex items-center gap-1.5 transition hover:text-pan-600">Empleado <i data-sort-icon class="bi bi-arrow-down-up text-[13px]"></i></button></th>
                            <th class="px-4 py-3"><button type="button" data-sort-field="numeroDocumento" class="inline-flex items-center gap-1.5 transition hover:text-pan-600">Documento <i data-sort-icon class="bi bi-arrow-down-up text-[13px]"></i></button></th>
                            <th class="px-4 py-3"><button type="button" data-sort-field="cargoNombre" class="inline-flex items-center gap-1.5 transition hover:text-pan-600">Cargo <i data-sort-icon class="bi bi-arrow-down-up text-[13px]"></i></button></th>
                            <th class="px-4 py-3"><button type="button" data-sort-field="fechaInicio" class="inline-flex items-center gap-1.5 transition hover:text-pan-600">Inicio <i data-sort-icon class="bi bi-arrow-down-up text-[13px]"></i></button></th>
                            <th class="px-4 py-3 text-right"><button type="button" data-sort-field="salario" class="inline-flex items-center gap-1.5 transition hover:text-pan-600">Salario <i data-sort-icon class="bi bi-arrow-down-up text-[13px]"></i></button></th>
                            <th class="px-4 py-3">Estado</th><th class="w-12 px-2 py-3 text-right"><span class="sr-only">Acciones</span></th>
                        </tr></thead>
                        <tbody id="workersTable" class="divide-y divide-slate-100 bg-white"></tbody>
                    </table>
                </div>
                <div id="workersPagination"></div>
            </section>
        </main>
    </div>

    <div id="workerDetailModal" class="fixed inset-0 z-50 hidden items-center justify-center bg-slate-950/45 p-4 backdrop-blur-sm">
        <section class="w-full max-w-3xl overflow-hidden rounded-lg border border-slate-200 bg-white shadow-xl">
            <div class="flex items-start justify-between gap-4 border-b border-slate-200/80 p-5 sm:p-6"><div><p class="text-xs font-semibold uppercase tracking-[0.08em] text-pan-600">Ficha del empleado</p><h2 id="detailName" class="mt-1 text-xl font-semibold text-stone-900"></h2></div><button id="closeWorkerModalButton" class="inline-flex h-8 w-8 items-center justify-center rounded-md text-slate-500 transition hover:bg-slate-100" type="button" aria-label="Cerrar"><i class="bi bi-x-lg"></i></button></div>
            <dl class="grid gap-x-6 gap-y-4 p-5 text-sm sm:grid-cols-2 sm:p-6">
                <div><dt class="text-xs font-medium uppercase tracking-wide text-slate-500">Documento</dt><dd id="detailDocument" class="mt-1 font-medium text-stone-900"></dd></div><div><dt class="text-xs font-medium uppercase tracking-wide text-slate-500">Cargo</dt><dd id="detailPosition" class="mt-1 font-medium text-stone-900"></dd></div>
                <div><dt class="text-xs font-medium uppercase tracking-wide text-slate-500">Tel&eacute;fono</dt><dd id="detailPhone" class="mt-1 text-stone-900"></dd></div><div><dt class="text-xs font-medium uppercase tracking-wide text-slate-500">Correo</dt><dd id="detailEmail" class="mt-1 text-stone-900"></dd></div>
                <div><dt class="text-xs font-medium uppercase tracking-wide text-slate-500">Inicio laboral</dt><dd id="detailStartDate" class="mt-1 text-stone-900"></dd></div><div><dt class="text-xs font-medium uppercase tracking-wide text-slate-500">Salario</dt><dd id="detailSalary" class="mt-1 font-mono font-medium text-stone-900"></dd></div>
                <div class="sm:col-span-2"><dt class="text-xs font-medium uppercase tracking-wide text-slate-500">Direcci&oacute;n</dt><dd id="detailAddress" class="mt-1 text-stone-900"></dd></div>
            </dl>
        </section>
    </div>
    <%@ include file="../WEB-INF/fragments/scripts.jspf" %>
    <script type="module" src="<%= request.getContextPath() %>/assets/js/modules/trabajadores.js"></script>
</body>
</html>
