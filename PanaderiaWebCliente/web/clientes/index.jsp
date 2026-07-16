<%-- 
    Document   : index
    Created on : 16 jul. 2026, 12:21:37 a. m.
    Author     : LENOVO
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>\
<!DOCTYPE html>
<html lang="es">
    <head>
        <% request.setAttribute("pageTitle", "Gestión de Clientes");%>
        <%@ include file="../WEB-INF/fragments/head.jspf" %>
    </head>
    <body class="bg-gray-50 font-sans">
        <%@ include file="../WEB-INF/fragments/sidebar.jspf" %>

        <div class="min-h-screen lg:pl-72">
            <%@ include file="../WEB-INF/fragments/topbar.jspf" %>

            <main class="p-4 lg:p-8">
                <div class="flex flex-col md:flex-row md:items-center md:justify-between gap-4 mb-6">
                    <div>
                        <h1 class="text-2xl font-bold text-gray-900">Clientes</h1>
                        <p class="text-sm text-gray-500">Mantenimiento y registro de clientes de la panadería</p>
                    </div>
                    <button id="btnNuevoCliente" 
                            data-permission="clientes.crear" 
                            class="hidden inline-flex items-center gap-2 bg-amber-600 hover:bg-amber-700 text-white px-4 py-2 rounded-lg font-medium transition shadow-sm">
                        <i class="bi bi-person-plus-fill"></i>
                        Nuevo Cliente
                    </button>
                </div>

                <div class="bg-white p-4 rounded-xl shadow-sm border border-gray-100 mb-6">
                    <form id="formBusqueda" class="flex flex-col sm:flex-row gap-3">
                        <div class="relative flex-1">
                            <i class="bi bi-search absolute left-3 top-1/2 -translate-y-1/2 text-gray-400"></i>
                            <input type="text" id="inputBuscar" 
                                   placeholder="Buscar por nombre, apellido o número de documento..." 
                                   class="w-full pl-10 pr-4 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-amber-500 focus:border-amber-500">
                        </div>
                        <button type="submit" class="bg-gray-900 hover:bg-gray-800 text-white px-5 py-2 rounded-lg font-medium transition">
                            Buscar
                        </button>
                    </form>
                </div>

                <div class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
                    <div class="overflow-x-auto">
                        <table class="w-full text-left border-collapse">
                            <thead>
                                <tr class="bg-gray-50 border-b border-gray-100 text-xs font-semibold text-gray-500 uppercase tracking-wider">
                                    <th class="p-4">Cliente</th>
                                    <th class="p-4">Documento</th>
                                    <th class="p-4">Contacto</th>
                                    <th class="p-4">Dirección</th>
                                    <th class="p-4 text-right">Acciones</th>
                                </tr>
                            </thead>
                            <tbody id="tablaClientesBody" class="divide-y divide-gray-100 text-sm text-gray-700">
                                <tr>
                                    <td colspan="5" class="p-8 text-center text-gray-400">
                                        <div class="flex flex-col items-center gap-2">
                                            <div class="animate-spin rounded-full h-8 w-8 border-b-2 border-amber-600"></div>
                                            <span>Cargando listado de clientes...</span>
                                        </div>
                                    </td>
                                </tr>
                            </tbody>
                        </table>
                        <!-- Paginación -->
                        <div class="flex flex-col sm:flex-row items-center justify-between gap-3 px-4 py-3 border-t border-gray-100 bg-gray-50/50">
                            <div class="text-sm text-gray-500">
                                Mostrando <span id="inicioRegistros">0</span> - <span id="finRegistros">0</span> de <span id="totalRegistros">0</span>
                            </div>
                            <div class="flex items-center gap-2">
                                <button id="btnAnterior" 
                                        class="px-3 py-1 border border-gray-200 rounded-lg text-sm hover:bg-gray-100 disabled:opacity-50 disabled:cursor-not-allowed transition" 
                                        disabled>
                                    Anterior
                                </button>
                                <span id="paginaActual" class="px-3 py-1 bg-amber-100 text-amber-700 rounded-lg text-sm font-medium">1</span>
                                <button id="btnSiguiente" 
                                        class="px-3 py-1 border border-gray-200 rounded-lg text-sm hover:bg-gray-100 disabled:opacity-50 disabled:cursor-not-allowed transition" 
                                        disabled>
                                    Siguiente
                                </button>
                            </div>
                        </div>
                    </div>
                </div>
            </main>
        </div>

        <div id="modalCliente" class="fixed inset-0 bg-black/50 z-50 flex items-center justify-center p-4 hidden">
            <div class="bg-white rounded-xl shadow-xl border border-gray-100 w-full max-w-lg overflow-hidden transform transition">
                <div class="px-6 py-4 bg-gray-50 border-b border-gray-100 flex items-center justify-between">
                    <h3 id="modalTitulo" class="text-lg font-bold text-gray-900">Registrar Cliente</h3>
                    <button type="button" id="btnCerrarModal" class="text-gray-400 hover:text-gray-600 text-xl">
                        <i class="bi bi-x"></i>
                    </button>
                </div>
                <form id="formCliente" class="p-6 space-y-4">
                    <input type="hidden" id="clienteId" name="clienteId">
                    <input type="hidden" id="personaId" name="personaId">

                    <div class="grid grid-cols-2 gap-4">
                        <div>
                            <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">Nombres *</label>
                            <input type="text" id="nombre" name="nombre" required
                                   class="w-full px-3 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-amber-500">
                        </div>
                        <div>
                            <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">Apellidos *</label>
                            <input type="text" id="apellido" name="apellido" required
                                   class="w-full px-3 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-amber-500">
                        </div>
                    </div>

                    <div class="grid grid-cols-2 gap-4">
                        <div>
                            <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">Tipo de Documento *</label>
                            <select id="tipoDocumentoId" name="tipoDocumentoId" required
                                    class="w-full px-3 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-amber-500">
                                <option value="">Seleccione...</option>
                            </select>
                        </div>
                        <div>
                            <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">N° de Documento *</label>
                            <input type="text" id="numeroDocumento" name="numeroDocumento" required
                                   pattern="[0-9]+" maxlength="11"
                                   class="w-full px-3 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-amber-500"
                                   title="Solo números, máximo 11 dígitos">
                        </div>
                    </div>

                    <div class="grid grid-cols-2 gap-4">
                        <div>
                            <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">Email</label>
                            <input type="email" id="email" name="email"
                                   class="w-full px-3 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-amber-500">
                        </div>
                        <div>
                            <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">Teléfono</label>
                            <input type="text" id="telefono" name="telefono"
                                   pattern="9[0-9]{8}" maxlength="9"
                                   class="w-full px-3 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-amber-500"
                                   placeholder="9XXXXXXXX"
                                   title="9 dígitos, debe empezar con 9">
                        </div>
                    </div>

                    <div>
                        <label class="block text-xs font-semibold text-gray-600 uppercase mb-1">Dirección</label>
                        <input type="text" id="direccion" name="direccion"
                               class="w-full px-3 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-amber-500">
                    </div>

                    <div class="pt-4 border-t border-gray-100 flex justify-end gap-3">
                        <button type="button" id="btnCancelarForm" class="px-4 py-2 border border-gray-200 text-gray-600 rounded-lg hover:bg-gray-50 transition">
                            Cancelar
                        </button>
                        <button type="submit" class="px-4 py-2 bg-amber-600 hover:bg-amber-700 text-white rounded-lg transition font-medium">
                            Guardar
                        </button>
                    </div>
                </form>
            </div>
        </div>

        <%@ include file="../WEB-INF/fragments/scripts.jspf" %>
        <script type="module" src="<%= request.getContextPath()%>/assets/js/modules/clientes.js"></script>
    </body>
</html>
