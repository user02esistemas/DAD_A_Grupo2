<%-- 
    Document   : pos
    Created on : 16 jul. 2026, 12:22:18 p. m.
    Author     : LENOVO
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
    <head>
        <% request.setAttribute("pageTitle", "Punto de Venta POS");%>
        <%@ include file="../WEB-INF/fragments/head.jspf" %>
    </head>
    <body class="bg-gray-50 font-sans">
        <%@ include file="../WEB-INF/fragments/sidebar.jspf" %>

        <div class="min-h-screen lg:pl-72">
            <%@ include file="../WEB-INF/fragments/topbar.jspf" %>

            <main class="p-4 lg:p-8">
                <div class="flex flex-col md:flex-row md:items-center md:justify-between gap-4 mb-6">
                    <div>
                        <h1 class="text-2xl font-bold text-gray-900">Punto de Venta</h1>
                        <p class="text-sm text-gray-500" id="posSubtitle">Cargando estado de caja...</p>
                    </div>
                    <div id="sessionInfo" class="hidden">
                        <span class="inline-flex items-center gap-2 bg-emerald-100 text-emerald-800 px-3 py-1 rounded-full text-sm font-medium">
                            <i class="bi bi-check-circle-fill"></i>
                            Caja: <span id="sessionCajaNombre">-</span> | Sesión #<span id="sessionIdDisplay">-</span>
                        </span>
                    </div>
                </div>
                <!-- Selector de Lista de Precios -->
                <div class="bg-white p-4 rounded-xl shadow-sm border border-gray-100 mb-6 flex flex-col sm:flex-row items-start sm:items-center gap-4">
                    <div class="flex items-center gap-3">
                        <label for="listaPreciosSelect" class="text-sm font-semibold text-gray-700 whitespace-nowrap">
                            <i class="bi bi-tags mr-1"></i> Lista de Precios:
                        </label>
                        <select id="listaPreciosSelect" class="px-4 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-amber-500 bg-white font-medium text-gray-800 min-w-[180px]">
                            <option value="">Cargando...</option>
                        </select>
                    </div>
                    <div class="text-xs text-gray-400" id="precioInfo">
                        <i class="bi bi-info-circle"></i> Selecciona una lista para ver los precios
                    </div>
                </div>

                <div class="bg-white p-4 rounded-xl shadow-sm border border-gray-100 mb-6" data-permission="ventas.crear">
                    <div class="flex flex-col gap-3 lg:flex-row lg:items-end">
                        <div class="flex-1"><label for="surtidoSelect" class="mb-1 block text-sm font-semibold text-gray-700"><i class="bi bi-grid-3x3-gap mr-1"></i> Surtido r&aacute;pido</label><select id="surtidoSelect" class="w-full rounded-lg border border-gray-200 bg-white px-3 py-2 text-sm text-gray-800 focus:outline-none focus:ring-2 focus:ring-amber-500"><option value="">Seleccione un surtido...</option></select></div>
                        <div class="w-full lg:w-44"><label for="surtidoBudgetInput" class="mb-1 block text-sm font-semibold text-gray-700">Presupuesto (S/)</label><input id="surtidoBudgetInput" type="number" min="0.01" step="0.01" placeholder="0.00" class="w-full rounded-lg border border-gray-200 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-amber-500"></div>
                        <button id="suggestBundleButton" type="button" class="inline-flex h-10 items-center justify-center gap-2 rounded-lg bg-amber-600 px-4 text-sm font-semibold text-white transition hover:bg-amber-700"><i class="bi bi-magic"></i> Sugerir</button>
                    </div>
                    <div id="bundleSuggestionPanel" class="mt-4 hidden rounded-lg border border-amber-100 bg-amber-50/50 p-3"></div>
                </div>

                <!-- Mensaje de caja cerrada -->
                <div id="cashClosedAlert" class="hidden bg-amber-50 border border-amber-200 text-amber-800 px-4 py-3 rounded-lg mb-6 flex items-center justify-between">
                    <div>
                        <i class="bi bi-exclamation-triangle-fill mr-2"></i>
                        No hay una caja abierta. <a href="<%= request.getContextPath()%>/caja/index.jsp" class="font-bold underline hover:no-underline">Abrir caja</a> para comenzar a vender.
                    </div>
                </div>

                <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
                    <!-- Columna Izquierda: Buscador y Productos -->
                    <div class="lg:col-span-2 space-y-4">
                        <div class="bg-white p-4 rounded-xl shadow-sm border border-gray-100">
                            <div class="flex gap-3">
                                <div class="relative flex-1">
                                    <i class="bi bi-search absolute left-3 top-1/2 -translate-y-1/2 text-gray-400"></i>
                                    <input type="text" id="inputBuscarProducto" 
                                           placeholder="Buscar producto por nombre..." 
                                           class="w-full pl-10 pr-4 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-amber-500">
                                </div>
                                <button id="btnBuscarProducto" class="bg-gray-900 hover:bg-gray-800 text-white px-5 py-2 rounded-lg font-medium transition">
                                    Buscar
                                </button>
                                <button id="btnLimpiarBusqueda" class="bg-gray-200 hover:bg-gray-300 text-gray-700 px-4 py-2 rounded-lg font-medium transition">
                                    <i class="bi bi-arrow-counterclockwise"></i>
                                </button>
                            </div>
                        </div>

                        <div id="productosContainer" class="bg-white rounded-xl shadow-sm border border-gray-100 p-4 max-h-[480px] overflow-y-auto">
                            <div id="productosLista" class="grid grid-cols-1 sm:grid-cols-2 gap-3">
                                <div class="col-span-2 text-center text-gray-400 py-10">
                                    <i class="bi bi-box-seam text-3xl mb-2 block"></i>
                                    Busca productos para agregar al carrito.
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- Columna Derecha: Carrito y Checkout -->
                    <div class="lg:col-span-1 space-y-4">
                        <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-4 sticky top-4">
                            <h3 class="font-bold text-gray-900 text-lg mb-3 flex items-center gap-2">
                                <i class="bi bi-cart3"></i> Carrito
                                <span id="carritoCount" class="bg-amber-100 text-amber-800 text-xs font-bold px-2 py-0.5 rounded-full ml-auto">0</span>
                            </h3>

                            <div id="carritoLista" class="max-h-60 overflow-y-auto space-y-2 mb-4">
                                <div class="text-center text-gray-400 text-sm py-6">Carrito vacío</div>
                            </div>

                            <!-- Resumen -->
                            <div class="border-t border-gray-100 pt-3 space-y-2">
                                <div class="flex justify-between text-sm">
                                    <span class="text-gray-500">Subtotal:</span>
                                    <span id="subtotalDisplay" class="font-mono font-bold text-gray-900">S/ 0.00</span>
                                </div>
                                <div class="flex justify-between text-xl font-black border-t border-gray-100 pt-2">
                                    <span>Total:</span>
                                    <span id="totalDisplay" class="font-mono text-amber-700">S/ 0.00</span>
                                </div>
                            </div>

                            <!-- Cliente, Método de Pago, Comprobante -->
                            <div class="mt-4 space-y-3">
                                <!-- Cliente -->
                                <div>
                                    <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">Cliente</label>
                                    <div class="flex gap-2">
                                        <div class="relative flex-1">
                                            <input type="text" id="inputBuscarCliente" 
                                                   placeholder="Buscar cliente por nombre o documento..." 
                                                   class="w-full px-3 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-amber-500 text-sm">
                                            <!-- Lista de resultados de búsqueda -->
                                            <div id="clienteResultados" class="absolute z-10 w-full mt-1 bg-white border border-gray-200 rounded-lg shadow-lg max-h-48 overflow-y-auto hidden">
                                                <!-- Los resultados se llenan dinámicamente desde JavaScript -->
                                            </div>
                                        </div>
                                        <button id="btnVentaSinCliente" 
                                                class="px-3 py-2 bg-gray-200 hover:bg-gray-300 rounded-lg text-sm font-medium transition whitespace-nowrap" 
                                                title="Venta sin cliente registrado">
                                            <i class="bi bi-person-x mr-1"></i> Sin Cliente
                                        </button>
                                    </div>
                                    <!-- Cliente seleccionado -->
                                    <div id="clienteSeleccionado" class="text-sm mt-1 hidden">
                                        <span class="inline-flex items-center gap-1 bg-emerald-100 text-emerald-800 px-3 py-1 rounded-full text-xs font-medium">
                                            <i class="bi bi-check-circle-fill"></i>
                                            <span id="clienteNombreDisplay"></span>
                                        </span>
                                        <button id="btnQuitarCliente" class="text-gray-400 hover:text-red-500 ml-1 text-xs">
                                            <i class="bi bi-x"></i>
                                        </button>
                                    </div>
                                    <!-- Cliente sin registrar (modo "Sin Cliente") -->
                                    <div id="clienteSinRegistro" class="text-sm mt-1 hidden">
                                        <span class="inline-flex items-center gap-1 bg-gray-200 text-gray-700 px-3 py-1 rounded-full text-xs font-medium">
                                            <i class="bi bi-person"></i>
                                            Venta sin cliente (General)
                                        </span>
                                        <button id="btnQuitarSinCliente" class="text-gray-400 hover:text-red-500 ml-1 text-xs">
                                            <i class="bi bi-x"></i>
                                        </button>
                                    </div>
                                    <input type="hidden" id="clienteIdSeleccionado" value="">
                                </div>

                                <!-- Método de Pago -->
                                <div>
                                    <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">Método de Pago *</label>
                                    <select id="metodoPagoSelect" class="w-full px-3 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-amber-500">
                                        <option value="">Cargando...</option>
                                    </select>
                                </div>
                                <!-- Pago con (solo para efectivo) -->
                                <div id="divPagoEfectivo" class="hidden">
                                    <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">Pago con (S/)</label>
                                    <input type="number" id="inputPagoCon" 
                                           placeholder="0.00" 
                                           min="0" step="0.01"
                                           class="w-full px-3 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-amber-500 text-sm">
                                    <div id="vueltoDisplay" class="text-sm mt-1 hidden">
                                        <span class="inline-flex items-center gap-1 bg-green-100 text-green-800 px-3 py-1 rounded-full text-xs font-medium">
                                            <i class="bi bi-cash-coin"></i> Vuelto: <span id="vueltoMonto">S/ 0.00</span>
                                        </span>
                                    </div>
                                </div>

                                <!-- Comprobante -->
                                <div>
                                    <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">Comprobante *</label>
                                    <select id="comprobanteSelect" class="w-full px-3 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-amber-500">
                                        <option value="">Cargando...</option>
                                    </select>
                                </div>
                            </div>

                            <button id="btnRegistrarVenta" 
                                    class="w-full mt-5 bg-amber-600 hover:bg-amber-700 text-white font-bold py-3 rounded-lg transition disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center gap-2">
                                <i class="bi bi-cash-coin"></i> Registrar Venta
                            </button>
                        </div>
                    </div>
                </div>
            </main>
        </div>

        <!-- Modal de Detalle (para mostrar venta registrada) -->
        <div id="modalVentaRegistrada" class="fixed inset-0 bg-black/50 z-50 flex items-center justify-center p-4 hidden">
            <div class="bg-white rounded-xl shadow-xl w-full max-w-md overflow-hidden">
                <div class="px-6 py-4 bg-emerald-50 border-b border-emerald-100 flex items-center gap-3">
                    <i class="bi bi-check-circle-fill text-2xl text-emerald-600"></i>
                    <h3 class="text-lg font-bold text-gray-900">¡Venta Registrada!</h3>
                </div>
                <div class="p-6 text-center">
                    <p class="text-gray-600 mb-2">Venta #<span id="ventaConfirmadaId" class="font-bold text-gray-900"></span></p>
                    <p class="text-2xl font-black text-amber-700 mb-4">Total: <span id="ventaConfirmadaTotal"></span></p>
                    <!-- Dentro del modal, después de "Total:" -->
                    <div id="divVueltoConfirmacion" class="hidden mt-2">
                        <p class="text-gray-600 mb-1">Vuelto: <span id="vueltoConfirmacionMonto" class="font-bold text-green-600"></span></p>
                    </div>
                    <button id="btnCerrarModalVenta" class="bg-gray-900 hover:bg-gray-800 text-white px-6 py-2 rounded-lg font-medium transition">
                        Aceptar
                    </button>
                </div>
            </div>
        </div>

        <%@ include file="../WEB-INF/fragments/scripts.jspf" %>
        <script type="module" src="<%= request.getContextPath()%>/assets/js/modules/pos.js"></script>
    </body>
</html>
