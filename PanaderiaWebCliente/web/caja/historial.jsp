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

        <main class="p-4 lg:p-8" data-permission="caja.reportes.listar">
            <section class="mb-8 border-b border-stone-800 bg-[#f7f1ea] px-5 py-6 lg:px-8">
                <div class="flex flex-col gap-5 xl:flex-row xl:items-center xl:justify-between">
                    <div class="flex items-start gap-3">
                        <i class="bi bi-clock-history mt-1 text-3xl text-[#08285c]"></i>
                        <div>
                            <h1 class="text-3xl font-black text-[#08285c]">Historial de Cajas</h1>
                            <p class="mt-2 text-sm font-semibold text-stone-500">Revisa turnos, cierres, diferencias y movimientos registrados.</p>
                        </div>
                    </div>
                    <div class="grid gap-3 sm:grid-cols-2 lg:flex lg:flex-wrap lg:items-center">
                        <label class="block">
                            <span class="mb-1 block text-xs font-black uppercase tracking-wide text-stone-500">Estado</span>
                            <select id="statusFilter" class="form-input w-full lg:w-44">
                            <option value="">Todos los turnos</option>
                            <option value="ABIERTA">Abiertas</option>
                            <option value="CERRADA">Cerradas</option>
                            </select>
                        </label>
                        <label class="block">
                            <span class="mb-1 block text-xs font-black uppercase tracking-wide text-stone-500">Desde</span>
                            <input id="startDateInput" class="form-input w-full lg:w-44" type="date">
                        </label>
                        <label class="block">
                            <span class="mb-1 block text-xs font-black uppercase tracking-wide text-stone-500">Hasta</span>
                            <input id="endDateInput" class="form-input w-full lg:w-44" type="date">
                        </label>
                        <label class="block">
                            <span class="mb-1 block text-xs font-black uppercase tracking-wide text-stone-500">Mostrar</span>
                            <select id="pageSizeSelect" class="form-input w-full lg:w-36">
                            <option value="10">10 registros</option>
                            <option value="25">25 registros</option>
                            <option value="50">50 registros</option>
                            </select>
                        </label>
                    </div>
                </div>
            </section>

            <section class="rounded-[1.4rem] border border-stone-200 bg-white shadow-sm">
                <div class="overflow-x-auto">
                    <table class="min-w-full divide-y divide-stone-200 text-sm">
                        <thead class="table-header">
                            <tr>
                                <th class="px-5 py-4 text-left">Fecha</th>
                                <th class="px-5 py-4 text-left">Caja</th>
                                <th class="px-5 py-4 text-center">Movs.</th>
                                <th class="px-5 py-4 text-left">Esperado</th>
                                <th class="px-5 py-4 text-left">Diferencia</th>
                                <th class="px-5 py-4 text-left">Cerrada</th>
                                <th class="px-5 py-4 text-right">Ver</th>
                            </tr>
                        </thead>
                        <tbody id="cashHistoryTable" class="divide-y divide-stone-100 bg-white">
                            <tr><td colspan="7" class="px-5 py-10 text-center text-stone-500">Cargando historial...</td></tr>
                        </tbody>
                    </table>
                </div>
            </section>
        </main>
    </div>

    <div id="historyDetailModal" class="fixed inset-0 z-50 hidden items-center justify-center bg-stone-950/50 p-4 backdrop-blur-sm">
        <section class="max-h-[90vh] w-full max-w-5xl overflow-hidden rounded-[1.4rem] bg-white shadow-2xl">
            <div class="flex items-start justify-between gap-4 border-b border-stone-200 p-6">
                <div>
                    <h2 id="historyDetailTitle" class="text-2xl font-black text-[#08285c]">Detalle de caja</h2>
                    <p id="historyDetailMeta" class="mt-1 text-sm text-stone-500"></p>
                </div>
                <button id="closeHistoryModalButton" class="grid h-9 w-9 place-items-center rounded-xl text-stone-500 hover:bg-stone-100" type="button">
                    <i class="bi bi-x-lg text-xl"></i>
                </button>
            </div>
            <div class="max-h-[calc(90vh-6rem)] overflow-y-auto p-6">
                <div id="historySummaryPanel" class="grid gap-4 md:grid-cols-2 xl:grid-cols-4"></div>
                <div class="mt-6 overflow-x-auto rounded-2xl border border-stone-200">
                    <table class="min-w-full divide-y divide-stone-200 text-sm">
                        <thead class="table-header">
                            <tr>
                                <th class="px-5 py-4 text-left">Fecha/Hora</th>
                                <th class="px-5 py-4 text-left">Tipo</th>
                                <th class="px-5 py-4 text-left">Metodo</th>
                                <th class="px-5 py-4 text-left">Descripcion</th>
                                <th class="px-5 py-4 text-right">Monto</th>
                            </tr>
                        </thead>
                        <tbody id="historyMovementsTable" class="divide-y divide-stone-100 bg-white">
                            <tr><td colspan="5" class="px-5 py-10 text-center text-stone-500">Sin sesion seleccionada.</td></tr>
                        </tbody>
                    </table>
                </div>
            </div>
        </section>
    </div>

    <%@ include file="../WEB-INF/fragments/scripts.jspf" %>
    <script type="module" src="<%= request.getContextPath() %>/assets/js/modules/caja-historial.js"></script>
</body>
</html>
