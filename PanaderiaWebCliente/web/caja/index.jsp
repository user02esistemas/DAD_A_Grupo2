<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <% request.setAttribute("pageTitle", "Caja"); %>
    <%@ include file="../WEB-INF/fragments/head.jspf" %>
</head>
<body class="min-h-screen text-stone-900">
    <%@ include file="../WEB-INF/fragments/sidebar.jspf" %>
    <div class="min-h-screen lg:pl-72">
        <%@ include file="../WEB-INF/fragments/topbar.jspf" %>

        <main class="mx-auto w-full max-w-6xl p-4 lg:p-8">
            <header class="mb-5 flex flex-col gap-4 border-b border-slate-200/80 pb-4 md:flex-row md:items-end md:justify-between">
                <div class="flex items-center gap-3">
                    <div class="flex h-10 w-10 items-center justify-center rounded-lg bg-orange-50 text-pan-600 ring-1 ring-orange-100">
                        <i class="bi bi-cash-register text-lg"></i>
                    </div>
                    <div>
                        <p class="text-xs font-semibold uppercase tracking-[0.08em] text-pan-600">Operación diaria</p>
                        <h1 class="mt-1 text-2xl font-semibold tracking-[-0.02em] text-stone-900">Caja</h1>
                        <p id="cashPageSubtitle" class="mt-1 text-sm text-slate-500">Validando estado actual de caja...</p>
                    </div>
                </div>
                <div class="flex flex-wrap gap-2">
                    <a class="inline-flex h-10 items-center justify-center gap-2 rounded-md border border-slate-200 bg-white px-3 text-sm font-medium text-slate-600 transition hover:border-pan-500/20 hover:bg-orange-50/60 hover:text-pan-600" data-permission="caja.reportes.listar" href="<%= request.getContextPath() %>/caja/historial.jsp">
                        <i class="bi bi-clock-history"></i> Historial
                    </a>
                    <button id="refreshCashButton" class="inline-flex h-10 items-center justify-center gap-2 rounded-md border border-slate-200 bg-white px-3 text-sm font-medium text-slate-600 transition hover:border-pan-500/20 hover:bg-orange-50/60 hover:text-pan-600" type="button">
                        <i class="bi bi-arrow-clockwise"></i> Actualizar
                    </button>
                </div>
            </header>

            <section id="cashLoadingState" class="rounded-lg border border-slate-200/80 bg-white p-8 text-center text-sm text-slate-500 shadow-sm">
                <i class="bi bi-arrow-repeat mr-2 animate-spin"></i> Consultando caja abierta...
            </section>

            <section id="openCashSection" class="hidden">
                <div class="rounded-lg border border-slate-200/80 bg-white p-5 shadow-sm sm:p-6">
                    <div class="grid gap-6 lg:grid-cols-[0.8fr_1.2fr]">
                        <section class="flex min-h-60 flex-col justify-center rounded-lg border border-slate-200/80 bg-slate-50/50 p-5">
                            <div class="flex h-12 w-12 items-center justify-center rounded-lg bg-emerald-50 text-emerald-700 ring-1 ring-emerald-100">
                                <i class="bi bi-unlock text-xl"></i>
                            </div>
                            <h2 class="mt-4 text-xl font-semibold text-stone-900">Abrir caja</h2>
                            <p class="mt-2 text-sm leading-6 text-slate-600">No existe una sesión abierta. Registra el saldo inicial para iniciar el turno.</p>
                        </section>

                        <form id="cashOpenForm" class="space-y-4 rounded-lg border border-slate-200/80 bg-white p-4" data-permission="caja.abrir">
                            <div class="flex items-center justify-between border-b border-slate-200/80 pb-3">
                                <h2 class="text-xs font-semibold uppercase tracking-[0.08em] text-slate-500">Datos de apertura</h2>
                            </div>
                            <div>
                                <label for="cashBoxSelect" class="mb-1.5 block text-sm font-medium text-stone-900">Caja disponible</label>
                                <select id="cashBoxSelect" class="h-10 w-full cursor-pointer rounded-md border border-slate-200 bg-white px-3 text-sm text-stone-900 outline-none transition focus:border-pan-500/40 focus:ring-2 focus:ring-pan-500/10" required>
                                    <option value="">Cargando cajas...</option>
                                </select>
                            </div>
                            <div class="grid gap-4 md:grid-cols-2">
                                <div>
                                    <label for="initialAmountInput" class="mb-1.5 block text-sm font-medium text-stone-900">Saldo inicial</label>
                                    <input id="initialAmountInput" class="h-10 w-full rounded-md border border-slate-200 bg-white px-3 font-mono text-lg font-semibold text-stone-900 outline-none transition focus:border-pan-500/40 focus:ring-2 focus:ring-pan-500/10" type="number" min="0" step="0.01" value="0.00" required>
                                </div>
                                <div class="rounded-md border border-emerald-100 bg-emerald-50/70 p-3 text-sm text-emerald-900">
                                    <p class="font-semibold">Sesión nueva</p>
                                    <p class="mt-1 text-xs leading-5">Los movimientos y el cierre se gestionarán desde esta pantalla.</p>
                                </div>
                            </div>
                            <div>
                                <label for="openObservationInput" class="mb-1.5 block text-sm font-medium text-stone-900">Notas de apertura</label>
                                <textarea id="openObservationInput" rows="3" class="w-full rounded-md border border-slate-200 bg-white px-3 py-2 text-sm text-stone-900 outline-none transition focus:border-pan-500/40 focus:ring-2 focus:ring-pan-500/10" placeholder="Agregar notas u observaciones"></textarea>
                            </div>
                            <div class="flex justify-end border-t border-slate-200/80 pt-4">
                                <button class="inline-flex h-10 items-center justify-center gap-2 rounded-md bg-pan-600 px-5 text-sm font-semibold text-white transition hover:bg-pan-500" type="submit">
                                    <i class="bi bi-check-circle"></i> Abrir caja
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            </section>

            <section id="cashDetailSection" class="hidden space-y-6">
                <section class="grid gap-4 md:grid-cols-2 xl:grid-cols-4" id="cashSummaryCards"></section>

                <section class="overflow-hidden rounded-lg border border-slate-200/80 bg-white shadow-sm">
                    <div class="flex flex-col gap-4 border-b border-slate-200/80 p-4 xl:flex-row xl:items-center xl:justify-between">
                        <div>
                            <p class="text-xs font-semibold uppercase tracking-[0.08em] text-pan-600">Sesión activa</p>
                            <h2 id="openSessionTitle" class="mt-1 text-xl font-semibold text-stone-900">Turno activo</h2>
                            <p id="openSessionMeta" class="mt-1 text-sm text-slate-500"></p>
                        </div>
                        <div class="flex flex-wrap gap-2">
                            <button id="refreshMovementsButton" class="inline-flex h-10 items-center justify-center gap-2 rounded-md border border-slate-200 bg-white px-3 text-sm font-medium text-slate-600 transition hover:border-pan-500/20 hover:bg-orange-50/60 hover:text-pan-600" type="button">
                                <i class="bi bi-arrow-clockwise"></i> Actualizar
                            </button>
                            <button id="openCloseModalButton" class="inline-flex h-10 items-center justify-center gap-2 rounded-md bg-slate-900 px-4 text-sm font-semibold text-white transition hover:bg-slate-800" type="button" data-permission="caja.cerrar">
                                <i class="bi bi-lock"></i> Cerrar caja
                            </button>
                        </div>
                    </div>

                    <div data-permission="caja.reportes.listar" class="overflow-x-auto">
                        <table class="w-full min-w-[900px] text-left text-sm">
                            <thead>
                                <tr class="border-b border-slate-200/80 bg-slate-50/70 text-[11px] font-semibold uppercase tracking-[0.08em] text-slate-500">
                                    <th class="px-4 py-3">Fecha / hora</th>
                                    <th class="px-4 py-3">Tipo</th>
                                    <th class="px-4 py-3">Origen</th>
                                    <th class="px-4 py-3">Descripción</th>
                                    <th class="px-4 py-3">Método de pago</th>
                                    <th class="px-4 py-3 text-right">Monto</th>
                                </tr>
                            </thead>
                            <tbody id="cashMovementsTable" class="divide-y divide-slate-100 bg-white"></tbody>
                        </table>
                    </div>
                </section>
            </section>
        </main>
    </div>

    <div id="closeCashModal" class="fixed inset-0 z-50 hidden items-center justify-center bg-slate-950/45 p-4 backdrop-blur-sm">
        <form id="cashCloseForm" class="w-full max-w-xl rounded-lg border border-slate-200 bg-white p-5 shadow-xl sm:p-6" data-permission="caja.cerrar">
            <div class="flex items-start justify-between gap-4 border-b border-slate-200/80 pb-4">
                <div>
                    <p class="text-xs font-semibold uppercase tracking-[0.08em] text-pan-600">Arqueo</p>
                    <h2 class="mt-1 text-xl font-semibold text-stone-900">Cierre de caja</h2>
                    <p class="mt-1 text-sm text-slate-500">Confirma el efectivo físico contado para cerrar el turno.</p>
                </div>
                <button id="cancelCloseModalButton" class="inline-flex h-8 w-8 items-center justify-center rounded-md text-slate-500 transition hover:bg-slate-100" type="button" aria-label="Cerrar"><i class="bi bi-x-lg"></i></button>
            </div>

            <div id="closeSystemPanel" class="mt-5 rounded-lg border border-slate-200/80 bg-slate-50/50 p-4"></div>

            <div class="mt-5">
                <label for="countedAmountInput" class="mb-1.5 block text-sm font-medium text-stone-900">Efectivo contado</label>
                <input id="countedAmountInput" class="h-12 w-full rounded-md border border-slate-200 bg-white px-3 text-center font-mono text-2xl font-semibold text-stone-900 outline-none transition focus:border-pan-500/40 focus:ring-2 focus:ring-pan-500/10" type="number" min="0" step="0.01" placeholder="0.00" required>
                <p class="mt-2 text-xs text-slate-500">Cuente únicamente billetes y monedas físicas.</p>
            </div>

            <div class="mt-5">
                <label for="closeObservationInput" class="mb-1.5 block text-sm font-medium text-stone-900">Notas u observaciones</label>
                <textarea id="closeObservationInput" rows="3" class="w-full rounded-md border border-slate-200 bg-white px-3 py-2 text-sm text-stone-900 outline-none transition focus:border-pan-500/40 focus:ring-2 focus:ring-pan-500/10" placeholder="Agregar notas u observaciones"></textarea>
            </div>

            <div class="mt-6 flex flex-col-reverse gap-2 border-t border-slate-200/80 pt-4 sm:flex-row sm:justify-end">
                <button id="cancelCloseModalButtonFooter" class="inline-flex h-10 items-center justify-center rounded-md border border-slate-200 bg-white px-4 text-sm font-semibold text-slate-600 transition hover:bg-slate-50" type="button">Cancelar</button>
                <button class="inline-flex h-10 items-center justify-center gap-2 rounded-md bg-slate-900 px-5 text-sm font-semibold text-white transition hover:bg-slate-800" type="submit"><i class="bi bi-lock"></i> Confirmar cierre</button>
            </div>
        </form>
    </div>

    <%@ include file="../WEB-INF/fragments/scripts.jspf" %>
    <script type="module" src="<%= request.getContextPath() %>/assets/js/modules/caja.js"></script>
</body>
</html>
