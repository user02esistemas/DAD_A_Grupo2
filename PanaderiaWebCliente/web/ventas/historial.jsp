<%-- 
    Document   : historial
    Created on : 16 jul. 2026, 12:22:29 p. m.
    Author     : LENOVO
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <% request.setAttribute("pageTitle", "Historial de Ventas"); %>
    <%@ include file="../WEB-INF/fragments/head.jspf" %>
</head>
<body class="bg-gray-50 font-sans">
    <%@ include file="../WEB-INF/fragments/sidebar.jspf" %>
    
    <div class="min-h-screen lg:pl-72">
        <%@ include file="../WEB-INF/fragments/topbar.jspf" %>
        
        <main class="p-4 lg:p-8">
            <div class="flex flex-col md:flex-row md:items-center md:justify-between gap-4 mb-6">
                <div>
                    <h1 class="text-2xl font-bold text-gray-900">Historial de Ventas</h1>
                    <p class="text-sm text-gray-500">Consulta y detalle de todas las ventas realizadas</p>
                </div>
            </div>

            <div class="bg-white p-4 rounded-xl shadow-sm border border-gray-100 mb-6">
                <form id="formFiltros" class="flex flex-col sm:flex-row gap-3 items-end">
                    <div>
                        <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">Fecha Inicio</label>
                        <input type="date" id="fechaInicio" class="px-3 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-amber-500">
                    </div>
                    <div>
                        <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">Fecha Fin</label>
                        <input type="date" id="fechaFin" class="px-3 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-amber-500">
                    </div>
                    <button type="submit" class="bg-gray-900 hover:bg-gray-800 text-white px-5 py-2 rounded-lg font-medium transition">
                        Filtrar
                    </button>
                    <button type="button" id="btnLimpiarFiltros" class="bg-gray-200 hover:bg-gray-300 text-gray-700 px-4 py-2 rounded-lg font-medium transition">
                        Limpiar
                    </button>
                </form>
            </div>

            <div class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
                <div class="overflow-x-auto">
                    <table class="w-full text-left border-collapse">
                        <thead>
                            <tr class="bg-gray-50 border-b border-gray-100 text-xs font-semibold text-gray-500 uppercase tracking-wider">
                                <th class="p-4">ID</th>
                                <th class="p-4">Fecha</th>
                                <th class="p-4">Cliente</th>
                                <th class="p-4">Trabajador</th>
                                <th class="p-4">Método Pago</th>
                                <th class="p-4 text-right">Total</th>
                                <th class="p-4 text-center">Acciones</th>
                            </tr>
                        </thead>
                        <tbody id="tablaVentasBody" class="divide-y divide-gray-100 text-sm text-gray-700">
                            <tr>
                                <td colspan="7" class="p-8 text-center text-gray-400">
                                    <div class="flex flex-col items-center gap-2">
                                        <div class="animate-spin rounded-full h-8 w-8 border-b-2 border-amber-600"></div>
                                        <span>Cargando ventas...</span>
                                    </div>
                                </td>
                            </tr>
                        </tbody>
                    </table>
                </div>
                <!-- Paginación -->
                <div class="flex flex-col sm:flex-row items-center justify-between gap-3 px-4 py-3 border-t border-gray-100 bg-gray-50/50">
                    <div class="text-sm text-gray-500">
                        Mostrando <span id="inicioRegistros">0</span> - <span id="finRegistros">0</span> de <span id="totalRegistros">0</span>
                    </div>
                    <div class="flex items-center gap-2">
                        <button id="btnAnterior" class="px-3 py-1 border border-gray-200 rounded-lg text-sm hover:bg-gray-100 disabled:opacity-50 disabled:cursor-not-allowed transition" disabled>Anterior</button>
                        <span id="paginaActual" class="px-3 py-1 bg-amber-100 text-amber-700 rounded-lg text-sm font-medium">1</span>
                        <button id="btnSiguiente" class="px-3 py-1 border border-gray-200 rounded-lg text-sm hover:bg-gray-100 disabled:opacity-50 disabled:cursor-not-allowed transition" disabled>Siguiente</button>
                    </div>
                </div>
            </div>
        </main>
    </div>

    <!-- Modal Detalle Venta -->
    <div id="modalDetalleVenta" class="fixed inset-0 bg-black/50 z-50 flex items-center justify-center p-4 hidden">
        <div class="bg-white rounded-xl shadow-xl w-full max-w-2xl max-h-[90vh] overflow-hidden">
            <div class="px-6 py-4 bg-gray-50 border-b border-gray-100 flex items-center justify-between">
                <h3 class="text-lg font-bold text-gray-900">Detalle de Venta #<span id="detalleVentaId"></span></h3>
                <button type="button" id="btnCerrarDetalle" class="text-gray-400 hover:text-gray-600 text-xl"><i class="bi bi-x"></i></button>
            </div>
            <div class="p-6 overflow-y-auto max-h-[70vh]">
                <div class="grid grid-cols-2 gap-4 mb-4 text-sm">
                    <div><span class="font-semibold">Fecha:</span> <span id="detalleFecha"></span></div>
                    <div><span class="font-semibold">Total:</span> <span id="detalleTotal" class="font-bold text-amber-700"></span></div>
                    <div><span class="font-semibold">Cliente:</span> <span id="detalleCliente"></span></div>
                    <div><span class="font-semibold">Trabajador:</span> <span id="detalleTrabajador"></span></div>
                    <div><span class="font-semibold">Método Pago:</span> <span id="detalleMetodoPago"></span></div>
                    <div><span class="font-semibold">Comprobante:</span> <span id="detalleComprobante"></span></div>
                    <div class="col-span-2"><span class="font-semibold">Caja:</span> <span id="detalleCaja"></span></div>
                </div>
                <h4 class="font-bold text-gray-700 mb-2">Productos</h4>
                <div class="border rounded-lg overflow-hidden">
                    <table class="w-full text-sm">
                        <thead class="bg-gray-50 text-xs text-gray-500 uppercase">
                            <tr><th class="p-2 text-left">Producto</th><th class="p-2 text-right">Cant.</th><th class="p-2 text-right">Precio</th><th class="p-2 text-right">Subtotal</th></tr>
                        </thead>
                        <tbody id="detalleProductosBody" class="divide-y"></tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>

    <%@ include file="../WEB-INF/fragments/scripts.jspf" %>
    <script type="module" src="<%= request.getContextPath() %>/assets/js/modules/historial.js"></script>
</body>
</html>
