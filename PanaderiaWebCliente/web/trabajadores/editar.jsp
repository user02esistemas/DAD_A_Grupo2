<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head><% request.setAttribute("pageTitle", "Editar empleado"); request.setAttribute("trabajadorFormMode", "edit"); %><%@ include file="../WEB-INF/fragments/head.jspf" %></head>
<body class="min-h-screen text-stone-900">
    <%@ include file="../WEB-INF/fragments/sidebar.jspf" %>
    <div class="min-h-screen lg:pl-72"><%@ include file="../WEB-INF/fragments/topbar.jspf" %>
        <main class="mx-auto w-full max-w-6xl p-4 lg:p-8" data-permission="trabajadores.editar">
            <header class="mb-5 border-b border-slate-200/80 pb-4"><p class="text-xs font-semibold uppercase tracking-[0.08em] text-pan-600">Administraci&oacute;n / Empleados</p><h1 class="mt-1 text-2xl font-semibold tracking-[-0.02em] text-stone-900">Editar empleado</h1><p class="mt-1 text-sm text-slate-500">Actualiza informaci&oacute;n personal y condiciones laborales vigentes.</p></header>
            <%@ include file="../WEB-INF/fragments/trabajador-form.jspf" %>
        </main>
    </div>
    <%@ include file="../WEB-INF/fragments/scripts.jspf" %>
    <script type="module" src="<%= request.getContextPath() %>/assets/js/modules/trabajadores-form.js"></script>
</body>
</html>
