<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <% request.setAttribute("pageTitle", "Usuarios"); %>
    <%@ include file="../WEB-INF/fragments/head.jspf" %>
</head>
<body class="min-h-screen text-stone-900">
    <%@ include file="../WEB-INF/fragments/sidebar.jspf" %>
    <div class="min-h-screen lg:pl-72">
        <%@ include file="../WEB-INF/fragments/topbar.jspf" %>
        <main class="mx-auto w-full max-w-7xl p-4 lg:p-8" data-permission="usuarios.listar">
            <header class="mb-5 flex flex-col gap-4 border-b border-slate-200/80 pb-4 md:flex-row md:items-end md:justify-between">
                <div class="flex items-center gap-3"><div class="flex h-10 w-10 items-center justify-center rounded-lg bg-orange-50 text-pan-600 ring-1 ring-orange-100"><i class="bi bi-person-gear text-lg"></i></div><div><p class="text-xs font-semibold uppercase tracking-[0.08em] text-pan-600">Administraci&oacute;n</p><h1 class="mt-1 text-2xl font-semibold tracking-[-0.02em] text-stone-900">Usuarios</h1><p class="mt-1 text-sm text-slate-500">Gestiona las cuentas de acceso y los roles asignados.</p></div></div>
                <a href="<%= request.getContextPath() %>/usuarios/nuevo.jsp" class="inline-flex h-10 items-center justify-center gap-2 rounded-md bg-pan-600 px-4 text-sm font-semibold text-white transition hover:bg-pan-500" data-permission="usuarios.crear"><i class="bi bi-person-plus"></i> Nuevo usuario</a>
            </header>
            <section class="overflow-hidden rounded-lg border border-slate-200/80 bg-white shadow-sm">
                <div class="grid gap-3 border-b border-slate-200/80 p-3 xl:grid-cols-[minmax(18rem,1fr)_auto] xl:items-center">
                    <div class="relative w-full md:max-w-md"><i class="bi bi-search pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-slate-400"></i><input id="searchInput" class="h-10 w-full rounded-md border border-slate-200 bg-slate-50/80 py-2 pl-9 pr-3 text-sm text-stone-900 outline-none transition hover:bg-white focus:border-pan-500/40 focus:bg-white focus:ring-2 focus:ring-pan-500/10" type="search" placeholder="Buscar por usuario o persona"></div>
                    <div class="grid grid-cols-2 gap-2 sm:grid-cols-3 xl:flex xl:items-center"><select id="statusFilter" class="h-10 cursor-pointer rounded-md border border-slate-200 bg-white px-3 text-sm text-stone-900 outline-none transition focus:border-pan-500/40 focus:ring-2 focus:ring-pan-500/10"><option value="activos">Activos</option><option value="inactivos">Inactivos</option><option value="todos">Todos</option></select><button id="reloadButton" class="inline-flex h-10 items-center justify-center gap-2 rounded-md border border-slate-200 bg-white px-3 text-sm font-medium text-slate-600 transition hover:border-pan-500/20 hover:bg-orange-50/60 hover:text-pan-600" type="button"><i class="bi bi-arrow-clockwise"></i> Actualizar</button><button id="resetFiltersButton" class="inline-flex h-10 items-center justify-center gap-2 rounded-md border border-slate-200 bg-white px-3 text-sm font-medium text-slate-600 transition hover:border-pan-500/20 hover:bg-orange-50/60 hover:text-pan-600" type="button"><i class="bi bi-funnel"></i><span class="hidden sm:inline"> Filtros</span></button></div>
                </div>
                <div class="overflow-x-auto"><table class="w-full min-w-[900px] text-left text-sm"><thead><tr class="border-b border-slate-200/80 bg-slate-50/70 text-[11px] font-semibold uppercase tracking-[0.08em] text-slate-500"><th class="px-4 py-3"><button type="button" data-sort-field="personaNombre" class="inline-flex items-center gap-1.5 transition hover:text-pan-600">Persona <i data-sort-icon class="bi bi-arrow-down-up text-[13px]"></i></button></th><th class="px-4 py-3"><button type="button" data-sort-field="nombreUsuario" class="inline-flex items-center gap-1.5 transition hover:text-pan-600">Usuario <i data-sort-icon class="bi bi-arrow-down-up text-[13px]"></i></button></th><th class="px-4 py-3">Roles</th><th class="px-4 py-3">Estado</th><th class="w-24 px-2 py-3 text-right"><span class="sr-only">Acciones</span></th></tr></thead><tbody id="usersTable" class="divide-y divide-slate-100 bg-white"></tbody></table></div>
                <div id="usersPagination"></div>
            </section>
        </main>
    </div>
    <%@ include file="../WEB-INF/fragments/scripts.jspf" %>
    <script type="module" src="<%= request.getContextPath() %>/assets/js/modules/usuarios.js"></script>
</body>
</html>
