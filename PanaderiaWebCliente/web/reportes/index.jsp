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
        <header class="flex justify-between items-center mb-6">
            <h1 class="text-3xl font-black text-stone-900">Reportes de Ventas</h1>
        </header>

        <!-- Filtros de fecha -->
        <div class="flex gap-4 mb-6 bg-white p-4 rounded-lg shadow-sm border border-stone-200">
            <div>
                <label class="block text-xs font-bold text-stone-500 uppercase">Inicio</label>
                <input type="date" id="fechaInicio" class="border rounded px-2 py-1">
            </div>
            <div>
                <label class="block text-xs font-bold text-stone-500 uppercase">Fin</label>
                <input type="date" id="fechaFin" class="border rounded px-2 py-1">
            </div>
            <div class="flex items-end">
                <button id="btnFiltrar" class="bg-stone-800 text-white px-4 py-1.5 rounded font-bold hover:bg-stone-900 transition">
                    Filtrar
                </button>
            </div>
        </div>

        <div class="card p-6 bg-white rounded-xl shadow-sm border border-stone-100 overflow-x-auto">
            <table class="w-full text-left border-collapse">
                <thead>
                    <tr class="border-b border-stone-200 text-stone-500 uppercase text-xs tracking-wider">
                        <th class="py-3 px-4">Fecha</th>
                        <th class="py-3 px-4">Cliente</th>
                        <th class="py-3 px-4">Trabajador</th>
                        <th class="py-3 px-4">Método Pago</th>
                        <th class="py-3 px-4">Comprobante</th>
                        <th class="py-3 px-4 text-right">Total</th>
                    </tr>
                </thead>
                <tbody id="reportTableBody" class="divide-y divide-stone-100">
                    <!-- Los datos se inyectarán aquí -->
                </tbody>
            </table>
        </div>
    </div>

    <script>window.PANADERIA_CONTEXT_PATH = '<%= request.getContextPath() %>';</script>
    <script type="module" src="<%= request.getContextPath() %>/assets/js/modules/reportes.js"></script>
</body>
</html>