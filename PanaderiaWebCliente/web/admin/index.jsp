<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <title>Administración | Don Andrés</title>
    <%@ include file="../WEB-INF/fragments/head.jspf" %>
</head>
<body class="min-h-screen bg-stone-50">
    <%@ include file="../WEB-INF/fragments/sidebar.jspf" %>
    
    <div class="lg:pl-72 p-8">
        <header class="mb-6">
            <h1 class="text-3xl font-black text-stone-900">Panel de Administración</h1>
            <p class="text-stone-500">Gestión de usuarios, roles y seguridad del sistema.</p>
        </header>

        <!-- Tarjetas de resumen rápido -->
        <div class="grid grid-cols-1 md:grid-cols-2 gap-6 mb-8">
            <div class="card p-6 bg-white rounded-xl shadow-sm border border-stone-100">
                <h3 class="text-stone-500 text-sm font-bold uppercase">Total Usuarios</h3>
                <p id="txtTotalUsuarios" class="text-4xl font-black mt-2 text-stone-800">...</p>
            </div>
            <div class="card p-6 bg-white rounded-xl shadow-sm border border-stone-100">
                <h3 class="text-stone-500 text-sm font-bold uppercase">Roles Activos</h3>
                <p id="txtTotalRoles" class="text-4xl font-black mt-2 text-stone-800">...</p>
            </div>
        </div>

        <!-- Sección de tablas/gestiones -->
        <div class="card p-6 bg-white rounded-xl shadow-sm border border-stone-100 overflow-x-auto">
            <h2 class="text-xl font-bold mb-4 text-stone-800">Lista de Usuarios Registrados</h2>
            <table class="w-full text-left border-collapse">
                <thead>
                    <tr class="border-b border-stone-200 text-stone-500 uppercase text-xs tracking-wider">
                        <th class="py-3 px-4">Usuario</th>
                        <th class="py-3 px-4">Persona</th>
                        <th class="py-3 px-4">Rol Asignado</th>
                        <th class="py-3 px-4">Estado</th>
                    </tr>
                </thead>
                <tbody id="adminUsersTableBody" class="divide-y divide-stone-100">
                    <!-- Dinámico con admin.js -->
                </tbody>
            </table>
        </div>
    </div>

    <script type="module" src="<%= request.getContextPath() %>/assets/js/modules/admin.js"></script>
</body>
</html>