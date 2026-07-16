<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <title>Reportes | Don Andrés</title>
    <%@ include file="../WEB-INF/fragments/head.jspf" %>
</head>
<body class="min-h-screen bg-stone-50">
    <%@ include file="../WEB-INF/fragments/sidebar.jspf" %>
    <div class="lg:pl-72 p-8">
        <h1 class="text-3xl font-black">Reportes de Ventas</h1>
        <div class="card p-6 mt-6">
            <table class="w-full text-left border-collapse">
                <thead>
                    <tr class="border-b">
                        <th class="py-3">Fecha</th>
                        <th class="py-3">Total</th>
                    </tr>
                </thead>
                <tbody id="reportTableBody"></tbody>
            </table>
        </div>
    </div>
    <script type="module" src="<%= request.getContextPath() %>/assets/js/modules/reportes.js"></script>
</body>
</html>