<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <% request.setAttribute("pageTitle", "Redireccionando"); %>
    <%@ include file="WEB-INF/fragments/head.jspf" %>
</head>
<body>
    <script>
        window.PANADERIA_CONTEXT_PATH = '<%= request.getContextPath() %>';
        // AQUÍ ESTÁ EL CAMBIO: Inyectamos la URL de la API explícitamente
        window.PANADERIA_API_BASE_URL = 'http://localhost:8082'; 

        const token = localStorage.getItem('panaderia.token');
        window.location.href = token ? `${window.PANADERIA_CONTEXT_PATH}/dashboard.jsp` : `${window.PANADERIA_CONTEXT_PATH}/login.jsp`;
    </script>
</body>
</html>
