<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <% request.setAttribute("pageTitle", "Sin permiso"); %>
    <%@ include file="../WEB-INF/fragments/head.jspf" %>
</head>
<body class="grid min-h-screen place-items-center bg-stone-50 p-6">
    <section class="card max-w-md p-8 text-center">
        <i class="bi bi-shield-exclamation text-5xl text-red-600"></i>
        <h1 class="mt-4 text-3xl font-black">Sin permiso</h1>
        <p class="mt-2 text-stone-500">Tu usuario no tiene permiso para realizar esta acci&oacute;n.</p>
        <a class="btn-primary mt-6" href="<%= request.getContextPath() %>/dashboard.jsp">Volver al dashboard</a>
    </section>
</body>
</html>
