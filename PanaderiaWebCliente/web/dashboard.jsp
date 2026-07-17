<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <% request.setAttribute("pageTitle", "Dashboard"); %>
    <%@ include file="WEB-INF/fragments/head.jspf" %>
</head>
<body class="min-h-screen text-stone-900">
    <%@ include file="WEB-INF/fragments/sidebar.jspf" %>
    <div class="min-h-screen lg:pl-72">
        <%@ include file="WEB-INF/fragments/topbar.jspf" %>

        <main class="p-4 lg:p-8">
            <header class="mb-5 flex flex-col gap-4 border-b border-slate-200/80 pb-4 md:flex-row md:items-end md:justify-between">
                <div class="flex items-center gap-3">
                    <div class="flex h-10 w-10 items-center justify-center rounded-lg bg-orange-50 text-pan-600 ring-1 ring-orange-100">
                        <i class="bi bi-grid-1x2 text-lg"></i>
                    </div>
                    <div>
                        <p class="text-xs font-semibold uppercase tracking-[0.08em] text-pan-600">Resumen operativo</p>
                        <h1 id="welcomeTitle" class="mt-1 text-2xl font-semibold tracking-[-0.02em] text-stone-900">Dashboard</h1>
                        <p class="mt-1 text-sm text-slate-500">Consulta el estado comercial y los accesos disponibles para tu sesi&oacute;n.</p>
                    </div>
                </div>
                <div id="dashboardShortcuts" class="flex flex-wrap gap-2"></div>
            </header>

            <section id="dashboardReportSection" class="hidden" aria-live="polite">
                <div id="dashboardStatus" class="mb-5 hidden rounded-lg border px-4 py-3 text-sm" role="status"></div>

                <section id="dashboardMetrics" class="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
                    <article class="rounded-lg border border-slate-200/80 bg-white p-5 shadow-sm">
                        <p class="text-xs font-semibold uppercase tracking-[0.08em] text-slate-500">Ventas del d&iacute;a</p>
                        <p id="metricVentasDelDia" class="mt-2 text-2xl font-semibold tracking-[-0.03em] text-pan-600">S/ 0.00</p>
                    </article>
                    <article class="rounded-lg border border-slate-200/80 bg-white p-5 shadow-sm">
                        <p class="text-xs font-semibold uppercase tracking-[0.08em] text-slate-500">Ventas registradas</p>
                        <p id="metricVentasRegistradas" class="mt-2 text-2xl font-semibold tracking-[-0.03em] text-stone-900">0</p>
                    </article>
                    <article class="rounded-lg border border-slate-200/80 bg-white p-5 shadow-sm">
                        <p class="text-xs font-semibold uppercase tracking-[0.08em] text-slate-500">Ticket promedio hoy</p>
                        <p id="metricTicketPromedio" class="mt-2 text-2xl font-semibold tracking-[-0.03em] text-stone-900">S/ 0.00</p>
                    </article>
                    <article class="rounded-lg border border-slate-200/80 bg-white p-5 shadow-sm">
                        <p class="text-xs font-semibold uppercase tracking-[0.08em] text-slate-500">Ventas &uacute;ltimos 7 d&iacute;as</p>
                        <p id="metricVentas7Dias" class="mt-2 text-2xl font-semibold tracking-[-0.03em] text-stone-900">S/ 0.00</p>
                    </article>
                    <article class="rounded-lg border border-slate-200/80 bg-white p-5 shadow-sm">
                        <p class="text-xs font-semibold uppercase tracking-[0.08em] text-slate-500">Productos activos</p>
                        <p id="metricProductosActivos" class="mt-2 text-2xl font-semibold tracking-[-0.03em] text-stone-900">0</p>
                    </article>
                    <article class="rounded-lg border border-slate-200/80 bg-white p-5 shadow-sm">
                        <p class="text-xs font-semibold uppercase tracking-[0.08em] text-slate-500">Productos con bajo stock</p>
                        <p id="metricProductosBajoStock" class="mt-2 text-2xl font-semibold tracking-[-0.03em] text-red-700">0</p>
                    </article>
                </section>

                <section class="mt-5 grid gap-5 xl:grid-cols-[minmax(0,1.5fr)_minmax(18rem,1fr)]">
                    <article class="rounded-lg border border-slate-200/80 bg-white shadow-sm">
                        <header class="flex items-start justify-between gap-4 border-b border-slate-200/80 px-5 py-4">
                            <div>
                                <h2 class="text-base font-semibold text-stone-900">Tendencia de ventas</h2>
                                <p class="mt-1 text-sm text-slate-500">Monto facturado durante los &uacute;ltimos 7 d&iacute;as.</p>
                            </div>
                            <span class="rounded-md bg-slate-100 px-2 py-1 text-xs font-medium text-slate-600">7 d&iacute;as</span>
                        </header>
                        <div id="trendChart" class="flex min-h-64 items-end gap-2 px-5 pb-5 pt-8 sm:gap-4"></div>
                    </article>

                    <article class="rounded-lg border border-slate-200/80 bg-white shadow-sm">
                        <header class="border-b border-slate-200/80 px-5 py-4">
                            <h2 class="text-base font-semibold text-stone-900">Productos m&aacute;s vendidos</h2>
                            <p class="mt-1 text-sm text-slate-500">Por unidades vendidas.</p>
                        </header>
                        <div id="topProducts" class="divide-y divide-slate-100"></div>
                    </article>
                </section>

                <section class="mt-5 grid gap-5 xl:grid-cols-[minmax(18rem,0.8fr)_minmax(0,1.7fr)]">
                    <article class="rounded-lg border border-slate-200/80 bg-white shadow-sm">
                        <header class="border-b border-slate-200/80 px-5 py-4">
                            <h2 class="text-base font-semibold text-stone-900">Trabajadores destacados</h2>
                            <p class="mt-1 text-sm text-slate-500">Mejor desempe&ntilde;o comercial reciente.</p>
                        </header>
                        <div id="topWorkers" class="divide-y divide-slate-100"></div>
                    </article>

                    <article class="overflow-hidden rounded-lg border border-slate-200/80 bg-white shadow-sm">
                        <header class="flex items-center justify-between gap-4 border-b border-slate-200/80 px-5 py-4">
                            <div>
                                <h2 class="text-base font-semibold text-stone-900">&Uacute;ltimas ventas</h2>
                                <p class="mt-1 text-sm text-slate-500">Operaciones registradas recientemente.</p>
                            </div>
                            <a href="<%= request.getContextPath() %>/ventas/historial.jsp" class="text-sm font-medium text-pan-600 transition hover:text-pan-500" data-permission="ventas.listar">Ver historial</a>
                        </header>
                        <div class="overflow-x-auto">
                            <table class="w-full min-w-[760px] text-left text-sm">
                                <thead>
                                    <tr class="border-b border-slate-200/80 bg-slate-50/70 text-[11px] font-semibold uppercase tracking-[0.08em] text-slate-500">
                                        <th class="px-4 py-3">Fecha</th>
                                        <th class="px-4 py-3">Cliente</th>
                                        <th class="px-4 py-3">Trabajador</th>
                                        <th class="px-4 py-3">Pago</th>
                                        <th class="px-4 py-3">Comprobante</th>
                                        <th class="px-4 py-3 text-right">Total</th>
                                    </tr>
                                </thead>
                                <tbody id="recentSales" class="divide-y divide-slate-100 bg-white"></tbody>
                            </table>
                        </div>
                    </article>
                </section>
            </section>

            <section class="mt-5 grid gap-5 lg:grid-cols-[minmax(0,0.9fr)_minmax(0,1.4fr)]">
                <article class="rounded-lg border border-slate-200/80 bg-white p-5 shadow-sm">
                    <h2 class="text-base font-semibold text-stone-900">Usuario actual</h2>
                    <div id="userSummary" class="mt-4 space-y-3 text-sm"></div>
                </article>
                <article class="rounded-lg border border-slate-200/80 bg-white p-5 shadow-sm">
                    <h2 class="text-base font-semibold text-stone-900">Permisos de sesi&oacute;n</h2>
                    <div id="permissionsSummary" class="mt-4 flex flex-wrap gap-2"></div>
                </article>
            </section>
        </main>
    </div>

    <%@ include file="WEB-INF/fragments/scripts.jspf" %>
    <script type="module" src="<%= request.getContextPath() %>/assets/js/modules/dashboard.js"></script>
</body>
</html>
