<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <% request.setAttribute("pageTitle", "Sesi&oacute;n requerida"); %>
    <%@ include file="../WEB-INF/fragments/head.jspf" %>
</head>
<body class="grid min-h-screen place-items-center bg-stone-50 p-6">
    <section class="card max-w-md p-8 text-center">
        <i class="bi bi-lock text-5xl text-pan-600"></i>
        <h1 class="mt-4 text-3xl font-black">Sesi&oacute;n requerida</h1>
        <p class="mt-2 text-stone-500">Debes iniciar sesi&oacute;n para acceder a esta p&aacute;gina.</p>
        <a class="btn-primary mt-6" href="<%= request.getContextPath() %>/login.jsp">Ir al login</a>
    </section>
</body>
</html>
