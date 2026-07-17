<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head><% request.setAttribute("pageTitle", "Nuevo empleado"); request.setAttribute("trabajadorFormMode", "create"); %><%@ include file="../WEB-INF/fragments/head.jspf" %></head>
<body class="min-h-screen text-stone-900">
    <%@ include file="../WEB-INF/fragments/sidebar.jspf" %>
    <div class="min-h-screen lg:pl-72"><%@ include file="../WEB-INF/fragments/topbar.jspf" %>
        <main class="mx-auto w-full max-w-6xl p-4 lg:p-8" data-permission="trabajadores.crear">
            <header class="mb-5 border-b border-slate-200/80 pb-4"><p class="text-xs font-semibold uppercase tracking-[0.08em] text-pan-600">Administraci&oacute;n / Empleados</p><h1 class="mt-1 text-2xl font-semibold tracking-[-0.02em] text-stone-900">Registrar empleado</h1><p class="mt-1 text-sm text-slate-500">Crea la ficha laboral. El acceso al sistema se administra desde el m&oacute;dulo de usuarios.</p></header>
            <%@ include file="../WEB-INF/fragments/trabajador-form.jspf" %>
        </main>
    </div>
    <%@ include file="../WEB-INF/fragments/scripts.jspf" %>
    <script type="module" src="<%= request.getContextPath() %>/assets/js/modules/trabajadores-form.js"></script>
</body>
</html>
