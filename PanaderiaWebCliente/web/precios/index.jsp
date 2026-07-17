<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <% request.setAttribute("pageTitle", "Precios"); %>
    <%@ include file="../WEB-INF/fragments/head.jspf" %>
</head>
<body class="min-h-screen text-stone-900">
    <%@ include file="../WEB-INF/fragments/sidebar.jspf" %>
    <div class="min-h-screen lg:pl-72">
        <%@ include file="../WEB-INF/fragments/topbar.jspf" %>
        <main class="mx-auto w-full max-w-7xl p-4 lg:p-8" data-permission="precios.listar">
            <header class="mb-5 flex flex-col gap-4 border-b border-slate-200/80 pb-4 md:flex-row md:items-end md:justify-between">
                <div class="flex items-center gap-3">
                    <div class="flex h-10 w-10 items-center justify-center rounded-lg bg-orange-50 text-pan-600 ring-1 ring-orange-100"><i class="bi bi-cash-coin text-lg"></i></div>
                    <div>
                        <p class="text-xs font-semibold uppercase tracking-[0.08em] text-pan-600">Operacion comercial</p>
                        <h1 class="mt-1 text-2xl font-semibold tracking-[-0.02em] text-stone-900">Precios por producto</h1>
                        <p class="mt-1 text-sm text-slate-500">Crea, actualiza o desactiva los importes segun cada tipo de precio.</p>
                    </div>
                </div>
            </header>

            <section class="overflow-hidden rounded-lg border border-slate-200/80 bg-white shadow-sm">
                <div class="flex flex-col gap-3 border-b border-slate-200/80 p-3 sm:flex-row sm:items-center sm:justify-between">
                    <div class="relative w-full sm:max-w-md"><i class="bi bi-search pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-slate-400"></i><input id="searchInput" class="h-10 w-full rounded-md border border-slate-200 bg-slate-50/80 py-2 pl-9 pr-3 text-sm text-stone-900 outline-none transition hover:bg-white focus:border-pan-500/40 focus:bg-white focus:ring-2 focus:ring-pan-500/10" type="search" placeholder="Buscar producto"></div>
                    <button id="reloadButton" class="inline-flex h-10 items-center justify-center gap-2 rounded-md border border-slate-200 bg-white px-3 text-sm font-medium text-slate-600 transition hover:border-pan-500/20 hover:bg-orange-50/60 hover:text-pan-600" type="button"><i class="bi bi-arrow-clockwise"></i> Actualizar</button>
                </div>
                <div class="overflow-x-auto">
                    <table class="w-full min-w-[800px] text-left text-sm">
                        <thead><tr class="border-b border-slate-200/80 bg-slate-50/70 text-[11px] font-semibold uppercase tracking-[0.08em] text-slate-500"><th class="px-4 py-3">Producto</th><th class="px-4 py-3">Categoria</th><th class="px-4 py-3">Precios activos</th><th class="px-4 py-3">Importes</th><th class="w-12 px-2 py-3 text-right"><span class="sr-only">Gestionar</span></th></tr></thead>
                        <tbody id="pricesTable" class="divide-y divide-slate-100 bg-white"></tbody>
                    </table>
                </div>
            </section>
        </main>
    </div>

    <div id="priceModal" class="fixed inset-0 z-50 hidden items-center justify-center bg-slate-950/45 p-4 backdrop-blur-sm">
        <section class="max-h-[90vh] w-full max-w-3xl overflow-hidden rounded-lg border border-slate-200 bg-white shadow-xl">
            <div class="flex items-start justify-between gap-4 border-b border-slate-200/80 p-5 sm:p-6"><div><p class="text-xs font-semibold uppercase tracking-[0.08em] text-pan-600">Gestion de precios</p><h2 id="priceModalTitle" class="mt-1 text-xl font-semibold text-stone-900"></h2><p id="priceModalMeta" class="mt-1 text-sm text-slate-500"></p></div><button id="closePriceModalButton" class="inline-flex h-8 w-8 items-center justify-center rounded-md text-slate-500 transition hover:bg-slate-100" type="button" aria-label="Cerrar"><i class="bi bi-x-lg"></i></button></div>
            <div class="max-h-[calc(90vh-10rem)] overflow-y-auto p-5 sm:p-6"><div class="mb-4 flex items-center justify-between gap-3"><p class="text-sm text-slate-500">Cada tipo de precio solo puede registrarse una vez por producto.</p><button id="addPriceButton" class="inline-flex h-9 shrink-0 items-center gap-2 rounded-md border border-pan-500/20 bg-orange-50/70 px-3 text-xs font-semibold text-pan-600 transition hover:bg-orange-100" type="button" data-permission="precios.crear"><i class="bi bi-plus-lg"></i> Agregar</button></div><div id="priceRows" class="space-y-2"></div></div>
            <div class="flex flex-col-reverse gap-2 border-t border-slate-200/80 p-4 sm:flex-row sm:justify-end"><button id="cancelPriceButton" class="inline-flex h-10 items-center justify-center rounded-md border border-slate-200 bg-white px-4 text-sm font-semibold text-slate-600 transition hover:bg-slate-50" type="button">Cancelar</button><button id="savePricesButton" class="inline-flex h-10 items-center justify-center gap-2 rounded-md bg-pan-600 px-5 text-sm font-semibold text-white transition hover:bg-pan-500 disabled:cursor-not-allowed disabled:opacity-60" type="button"><i class="bi bi-check-circle"></i> Guardar precios</button></div>
        </section>
    </div>
    <%@ include file="../WEB-INF/fragments/scripts.jspf" %>
    <script type="module" src="<%= request.getContextPath() %>/assets/js/modules/precios.js"></script>
</body>
</html>
