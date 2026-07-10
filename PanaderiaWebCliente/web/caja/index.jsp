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

        <main class="p-4 lg:p-8">
            <section class="mb-8 border-b border-stone-800 bg-[#f7f1ea] px-5 py-6 lg:px-8">
                <div class="flex flex-col gap-5 xl:flex-row xl:items-center xl:justify-between">
                    <div class="flex items-start gap-3">
                        <i class="bi bi-cash-register mt-1 text-3xl text-[#08285c]"></i>
                        <div>
                            <h1 class="text-3xl font-black text-[#08285c]">Caja</h1>
                            <p id="cashPageSubtitle" class="mt-2 text-sm font-semibold text-stone-500">Validando estado actual de caja...</p>
                        </div>
                    </div>
                    <div class="flex flex-wrap gap-3">
                        <a class="btn-secondary" data-permission="caja.reportes.listar" href="<%= request.getContextPath() %>/caja/historial.jsp">
                            <i class="bi bi-clock-history"></i>
                            Historial
                        </a>
                        <button id="refreshCashButton" class="btn-secondary" type="button">
                            <i class="bi bi-arrow-clockwise"></i>
                            Actualizar
                        </button>
                    </div>
                </div>
            </section>

            <section id="cashLoadingState" class="rounded-2xl border border-stone-200 bg-white p-8 text-center text-stone-500 shadow-sm">
                <i class="bi bi-arrow-repeat mr-2 animate-spin"></i>
                Consultando caja abierta...
            </section>

            <section id="openCashSection" class="hidden mx-auto max-w-4xl">
                <div class="rounded-[1.4rem] border border-stone-200 bg-white shadow-sm">
                    <div class="border-b border-stone-200 px-6 py-5">
                        <div class="flex items-center gap-3">
                            <div class="grid h-12 w-12 place-items-center rounded-2xl bg-emerald-50 text-emerald-700">
                                <i class="bi bi-unlock-fill text-xl"></i>
                            </div>
                            <div>
                                <h2 class="text-2xl font-black text-stone-900">Abrir caja</h2>
                                <p class="text-sm text-stone-500">No hay ninguna caja abierta. Registra el saldo inicial para empezar el turno.</p>
                            </div>
                        </div>
                    </div>
                    <form id="cashOpenForm" class="grid gap-5 p-6 md:grid-cols-2" data-permission="caja.abrir">
                        <label class="block md:col-span-2">
                            <span class="mb-2 block text-sm font-black text-stone-700">Caja disponible</span>
                            <select id="cashBoxSelect" class="form-input" required>
                                <option value="">Cargando cajas...</option>
                            </select>
                        </label>
                        <label class="block">
                            <span class="mb-2 block text-sm font-black text-stone-700">Saldo inicial</span>
                            <input id="initialAmountInput" class="form-input text-2xl font-black" type="number" min="0" step="0.01" value="0.00" required>
                        </label>
                        <div class="rounded-2xl border border-emerald-200 bg-emerald-50 p-4 text-sm text-emerald-950">
                            <p class="font-black">Caja lista para apertura</p>
                            <p class="mt-1">Al abrir, se mostraran resumen, movimientos y cierre en esta misma pantalla.</p>
                        </div>
                        <label class="block md:col-span-2">
                            <span class="mb-2 block text-sm font-black text-stone-700">Notas de apertura</span>
                            <textarea id="openObservationInput" class="form-input min-h-24" placeholder="Agregar notas u observaciones"></textarea>
                        </label>
                        <div class="flex justify-end md:col-span-2">
                            <button class="btn-primary px-6" type="submit">
                                <i class="bi bi-check-circle"></i>
                                Abrir caja
                            </button>
                        </div>
                    </form>
                </div>
            </section>

            <section id="cashDetailSection" class="hidden space-y-8">
                <section class="grid gap-5 md:grid-cols-2 xl:grid-cols-4" id="cashSummaryCards"></section>

                <section class="rounded-[1.4rem] border border-stone-200 bg-white shadow-sm">
                    <div class="border-b border-stone-200 px-5 py-4">
                        <div class="flex flex-col gap-4 xl:flex-row xl:items-center xl:justify-between">
                            <div class="flex items-start gap-3">
                                <div class="grid h-11 w-11 place-items-center rounded-2xl bg-amber-50 text-amber-700">
                                    <i class="bi bi-unlock text-xl"></i>
                                </div>
                                <div>
                                    <h2 id="openSessionTitle" class="text-2xl font-black text-[#08285c]">Sesion activa</h2>
                                    <p id="openSessionMeta" class="mt-1 text-sm font-semibold text-stone-500"></p>
                                </div>
                            </div>
                            <div class="flex flex-wrap gap-3">
                                <button id="refreshMovementsButton" class="btn-secondary" type="button">
                                    <i class="bi bi-arrow-clockwise"></i>
                                    Refrescar
                                </button>
                                <button id="openCloseModalButton" class="btn-primary bg-[#08285c] hover:bg-[#061d42]" type="button" data-permission="caja.cerrar">
                                    <i class="bi bi-lock"></i>
                                    Cerrar caja
                                </button>
                            </div>
                        </div>
                    </div>

                    <div data-permission="caja.reportes.listar">
                        <div class="overflow-x-auto">
                            <table class="min-w-full divide-y divide-stone-200 text-sm">
                                <thead class="table-header">
                                    <tr>
                                        <th class="px-5 py-4 text-left">Fecha/Hora</th>
                                        <th class="px-5 py-4 text-left">Tipo</th>
                                        <th class="px-5 py-4 text-left">Origen</th>
                                        <th class="px-5 py-4 text-left">Descripcion</th>
                                        <th class="px-5 py-4 text-left">Metodo pago</th>
                                        <th class="px-5 py-4 text-right">Monto</th>
                                    </tr>
                                </thead>
                                <tbody id="cashMovementsTable" class="divide-y divide-stone-100 bg-white"></tbody>
                            </table>
                        </div>
                    </div>
                </section>
            </section>
        </main>
    </div>

    <div id="closeCashModal" class="fixed inset-0 z-50 hidden items-center justify-center bg-stone-950/50 p-4 backdrop-blur-sm">
        <form id="cashCloseForm" class="w-full max-w-xl rounded-[1.4rem] bg-white p-6 shadow-2xl" data-permission="caja.cerrar">
            <div class="mb-6 flex items-start justify-between gap-4">
                <div>
                    <h2 class="text-2xl font-black text-stone-800">Cierre de Caja y Arqueo</h2>
                    <p class="mt-1 text-sm text-stone-500">Confirma el efectivo fisico contado para cerrar el turno.</p>
                </div>
                <button id="cancelCloseModalButton" class="grid h-9 w-9 place-items-center rounded-xl text-stone-500 hover:bg-stone-100" type="button">
                    <i class="bi bi-x-lg text-xl"></i>
                </button>
            </div>

            <div id="closeSystemPanel" class="rounded-2xl border border-amber-100 bg-[#fbf7f2] p-5"></div>

            <label class="mt-6 block text-center">
                <span class="mb-3 block text-sm font-black uppercase tracking-wide text-stone-700">Ingrese efectivo contado</span>
                <input id="countedAmountInput" class="form-input text-center text-4xl font-black tracking-wide" type="number" min="0" step="0.01" placeholder="0.00" required>
                <span class="mt-2 block text-sm text-stone-400">Cuente unicamente billetes y monedas fisicas.</span>
            </label>

            <label class="mt-6 block">
                <span class="mb-2 block text-sm font-black text-stone-700">Notas u observaciones</span>
                <textarea id="closeObservationInput" class="form-input min-h-24" placeholder="Agregar notas u observaciones"></textarea>
            </label>

            <div class="mt-7 flex justify-end gap-3 border-t border-stone-100 pt-5">
                <button id="cancelCloseModalButtonFooter" class="btn-secondary" type="button">Cancelar</button>
                <button class="btn-primary bg-[#08285c] hover:bg-[#061d42]" type="submit">
                    <i class="bi bi-lock"></i>
                    Confirmar cierre
                </button>
            </div>
        </form>
    </div>

    <%@ include file="../WEB-INF/fragments/scripts.jspf" %>
    <script type="module" src="<%= request.getContextPath() %>/assets/js/modules/caja.js"></script>
</body>
</html>
