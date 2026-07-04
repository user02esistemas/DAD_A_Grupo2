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
            <section class="mb-8 rounded-[2rem] bg-gradient-to-br from-pan-600 to-stone-900 p-8 text-white shadow-xl shadow-pan-500/10">
                <p class="text-sm font-bold uppercase tracking-[0.24em] text-amber-100">Panel administrativo</p>
                <h1 id="welcomeTitle" class="mt-3 text-4xl font-black">Bienvenido</h1>
                <p class="mt-3 max-w-2xl text-amber-50/90">Esta base web consume la API REST, guarda JWT y muestra m&oacute;dulos seg&uacute;n permisos.</p>
            </section>

            <section class="grid gap-5 md:grid-cols-3">
                <article class="card p-6">
                    <div class="mb-4 grid h-12 w-12 place-items-center rounded-2xl bg-amber-100 text-pan-600">
                        <i class="bi bi-shield-check text-2xl"></i>
                    </div>
                    <h2 class="text-lg font-black">Sesi&oacute;n segura</h2>
                    <p class="mt-2 text-sm text-stone-500">JWT activo con permisos cargados desde la base de datos.</p>
                </article>
                <article class="card p-6">
                    <div class="mb-4 grid h-12 w-12 place-items-center rounded-2xl bg-green-100 text-green-700">
                        <i class="bi bi-diagram-3 text-2xl"></i>
                    </div>
                    <h2 class="text-lg font-black">Arquitectura limpia</h2>
                    <p class="mt-2 text-sm text-stone-500">La web solo consume API REST. No accede a RMI ni SQL Server.</p>
                </article>
                <article class="card p-6">
                    <div class="mb-4 grid h-12 w-12 place-items-center rounded-2xl bg-blue-100 text-blue-700">
                        <i class="bi bi-code-slash text-2xl"></i>
                    </div>
                    <h2 class="text-lg font-black">Base modular</h2>
                    <p class="mt-2 text-sm text-stone-500">Cada dev debe crear su JS en `assets/js/modules`.</p>
                </article>
            </section>

            <section class="mt-8 grid gap-5 lg:grid-cols-[1fr_1.2fr]">
                <article class="card p-6">
                    <h2 class="text-lg font-black">Usuario actual</h2>
                    <div id="userSummary" class="mt-4 space-y-3 text-sm text-stone-600"></div>
                </article>
                <article class="card p-6">
                    <h2 class="text-lg font-black">Permisos cargados</h2>
                    <div id="permissionsSummary" class="mt-4 flex flex-wrap gap-2"></div>
                </article>
            </section>
        </main>
    </div>

    <%@ include file="WEB-INF/fragments/scripts.jspf" %>
    <script type="module" src="<%= request.getContextPath() %>/assets/js/modules/dashboard.js"></script>
</body>
</html>
