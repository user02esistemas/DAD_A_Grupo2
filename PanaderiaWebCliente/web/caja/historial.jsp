<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <% request.setAttribute("pageTitle", "Historial de cajas"); %>
    <%@ include file="../WEB-INF/fragments/head.jspf" %>
</head>
<body class="min-h-screen text-stone-900">
    <%@ include file="../WEB-INF/fragments/sidebar.jspf" %>
    <div class="min-h-screen lg:pl-72">
        <%@ include file="../WEB-INF/fragments/topbar.jspf" %>

        <main class="mx-auto w-full max-w-6xl p-4 lg:p-8" data-permission="caja.reportes.listar">
            <header class="mb-5 flex flex-col gap-4 border-b border-slate-200/80 pb-4 md:flex-row md:items-end md:justify-between">
                <div class="flex items-center gap-3">
                    <div class="flex h-10 w-10 items-center justify-center rounded-lg bg-orange-50 text-pan-600 ring-1 ring-orange-100"><i class="bi bi-clock-history text-lg"></i></div>
                    <div>
                        <p class="text-xs font-semibold uppercase tracking-[0.08em] text-pan-600">Reportes de caja</p>
                        <h1 class="mt-1 text-2xl font-semibold tracking-[-0.02em] text-stone-900">Historial de sesiones</h1>
                        <p class="mt-1 text-sm text-slate-500">Revisa turnos, cierres, diferencias y movimientos registrados.</p>
                    </div>
                </div>
                <a class="inline-flex h-10 items-center justify-center gap-2 rounded-md border border-slate-200 bg-white px-3 text-sm font-medium text-slate-600 transition hover:border-pan-500/20 hover:bg-orange-50/60 hover:text-pan-600" href="<%= request.getContextPath() %>/caja/"><i class="bi bi-cash-register"></i> Caja actual</a>
            </header>

            <section class="overflow-hidden rounded-lg border border-slate-200/80 bg-white shadow-sm">
                <div class="grid gap-3 border-b border-slate-200/80 p-3 xl:grid-cols-[minmax(18rem,1fr)_auto] xl:items-center">
                    <div class="text-sm text-slate-500">Filtre las sesiones por rango de fechas y estado.</div>
                    <div class="grid grid-cols-2 gap-2 sm:grid-cols-3 xl:flex xl:items-center">
                        <select id="statusFilter" class="h-10 cursor-pointer rounded-md border border-slate-200 bg-white px-3 text-sm text-stone-900 outline-none transition focus:border-pan-500/40 focus:ring-2 focus:ring-pan-500/10">
                            <option value="">Todos los turnos</option>
                            <option value="ABIERTA">Abiertas</option>
                            <option value="CERRADA">Cerradas</option>
                        </select>
                        <input id="startDateInput" class="h-10 rounded-md border border-slate-200 bg-white px-3 text-sm text-stone-900 outline-none transition focus:border-pan-500/40 focus:ring-2 focus:ring-pan-500/10" type="date" aria-label="Fecha inicial">
                        <input id="endDateInput" class="h-10 rounded-md border border-slate-200 bg-white px-3 text-sm text-stone-900 outline-none transition focus:border-pan-500/40 focus:ring-2 focus:ring-pan-500/10" type="date" aria-label="Fecha final">
                        <select id="pageSizeSelect" class="h-10 cursor-pointer rounded-md border border-slate-200 bg-white px-3 text-sm text-stone-900 outline-none transition focus:border-pan-500/40 focus:ring-2 focus:ring-pan-500/10" aria-label="Registros por página">
                            <option value="10">10 registros</option>
                            <option value="25">25 registros</option>
                            <option value="50">50 registros</option>
                        </select>
                        <button id="refreshHistoryButton" class="inline-flex h-10 items-center justify-center gap-2 rounded-md border border-slate-200 bg-white px-3 text-sm font-medium text-slate-600 transition hover:border-pan-500/20 hover:bg-orange-50/60 hover:text-pan-600" type="button"><i class="bi bi-arrow-clockwise"></i> Actualizar</button>
                        <button id="resetFiltersButton" class="inline-flex h-10 items-center justify-center gap-2 rounded-md border border-slate-200 bg-white px-3 text-sm font-medium text-slate-600 transition hover:border-pan-500/20 hover:bg-orange-50/60 hover:text-pan-600" type="button"><i class="bi bi-funnel"></i><span class="hidden sm:inline">Filtros</span></button>
                    </div>
                </div>

                <div class="overflow-x-auto">
                    <table class="w-full min-w-[950px] text-left text-sm">
                        <thead>
                            <tr class="border-b border-slate-200/80 bg-slate-50/70 text-[11px] font-semibold uppercase tracking-[0.08em] text-slate-500">
                                <th class="px-4 py-3">Apertura</th>
                                <th class="px-4 py-3">Caja</th>
                                <th class="px-4 py-3 text-center">Movimientos</th>
                                <th class="px-4 py-3">Esperado</th>
                                <th class="px-4 py-3">Diferencia</th>
                                <th class="px-4 py-3">Cierre</th>
                                <th class="w-12 px-2 py-3 text-right"><span class="sr-only">Ver detalle</span></th>
                            </tr>
                        </thead>
                        <tbody id="cashHistoryTable" class="divide-y divide-slate-100 bg-white">
                            <tr><td colspan="7" class="px-4 py-10 text-center text-slate-500">Cargando historial...</td></tr>
                        </tbody>
                    </table>
                </div>
                <div id="cashHistoryPagination"></div>
            </section>
        </main>
    </div>

    <div id="historyDetailModal" class="fixed inset-0 z-50 hidden items-center justify-center bg-slate-950/45 p-4 backdrop-blur-sm">
        <section class="max-h-[90vh] w-full max-w-5xl overflow-hidden rounded-lg border border-slate-200 bg-white shadow-xl">
            <div class="flex items-start justify-between gap-4 border-b border-slate-200/80 p-5 sm:p-6">
                <div>
                    <p class="text-xs font-semibold uppercase tracking-[0.08em] text-pan-600">Detalle de sesión</p>
                    <h2 id="historyDetailTitle" class="mt-1 text-xl font-semibold text-stone-900">Detalle de caja</h2>
                    <p id="historyDetailMeta" class="mt-1 text-sm text-slate-500"></p>
                </div>
                <button id="closeHistoryModalButton" class="inline-flex h-8 w-8 items-center justify-center rounded-md text-slate-500 transition hover:bg-slate-100" type="button" aria-label="Cerrar"><i class="bi bi-x-lg"></i></button>
            </div>
            <div class="max-h-[calc(90vh-6rem)] overflow-y-auto p-5 sm:p-6">
                <div id="historySummaryPanel" class="grid gap-4 md:grid-cols-2 xl:grid-cols-4"></div>
                <div class="mt-6 overflow-x-auto rounded-lg border border-slate-200/80">
                    <table class="w-full min-w-[760px] text-left text-sm">
                        <thead><tr class="border-b border-slate-200/80 bg-slate-50/70 text-[11px] font-semibold uppercase tracking-[0.08em] text-slate-500"><th class="px-4 py-3">Fecha / hora</th><th class="px-4 py-3">Tipo</th><th class="px-4 py-3">Método</th><th class="px-4 py-3">Descripción</th><th class="px-4 py-3 text-right">Monto</th></tr></thead>
                        <tbody id="historyMovementsTable" class="divide-y divide-slate-100 bg-white"><tr><td colspan="5" class="px-4 py-10 text-center text-slate-500">Sin sesión seleccionada.</td></tr></tbody>
                    </table>
                </div>
            </div>
        </section>
    </div>

    <%@ include file="../WEB-INF/fragments/scripts.jspf" %>
    <script type="module" src="<%= request.getContextPath() %>/assets/js/modules/caja-historial.js"></script>
</body>
</html>
