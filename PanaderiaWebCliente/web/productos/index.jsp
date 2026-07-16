<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <% request.setAttribute("pageTitle", "Productos"); %>
    <%@ include file="../WEB-INF/fragments/head.jspf" %>
</head>
<body class="min-h-screen text-stone-900">
    <%@ include file="../WEB-INF/fragments/sidebar.jspf" %>
    <div class="min-h-screen lg:pl-72">
        <%@ include file="../WEB-INF/fragments/topbar.jspf" %>

        <main class="p-4 lg:p-8">
            <section class="mb-6 flex flex-col justify-between gap-4 md:flex-row md:items-center">
                <div>
                    <p class="text-sm font-bold uppercase tracking-wide text-pan-600">Modulo productos</p>
                    <h1 class="text-3xl font-black text-stone-900">Listado de productos</h1>
                </div>
                <a
                    href="<%=request.getContextPath()%>/productos/nuevo.jsp"
                    class="btn-primary"
                    data-permission="productos.crear">

                    <i class="bi bi-plus-circle"></i>
                    Nuevo producto

                </a>
            </section>

            <section class="card overflow-hidden">
                <div class="flex flex-col gap-3 border-b border-stone-200 p-4 md:flex-row md:items-center md:justify-between">
                    <div class="relative w-full md:max-w-md">
                        <i class="bi bi-search absolute left-4 top-1/2 -translate-y-1/2 text-stone-400"></i>
                        <input id="searchInput" class="form-input pl-11" placeholder="Buscar por nombre o descripci&oacute;n">
                    </div>
                    <button id="reloadButton" class="btn-secondary" type="button">
                        <i class="bi bi-arrow-clockwise"></i>
                        Actualizar
                    </button>
                </div>

                <div class="overflow-x-auto">
                    <table class="min-w-full divide-y divide-stone-200 text-sm">
                        <thead class="table-header">
                            <tr>
                                <th class="px-4 py-3 text-left">Producto</th>
                                <th class="px-4 py-3 text-left">Categoria</th>
                                <th class="px-4 py-3 text-left">Unidad</th>
                                <th class="px-4 py-3 text-right">Stock</th>
                                <th class="px-4 py-3 text-right">Acciones</th>
                            </tr>
                        </thead>
                        <tbody id="productsTable" class="divide-y divide-stone-100 bg-white"></tbody>
                    </table>
                </div>
            </section>
        </main>
    </div>
        
        <!-- Modal Ver Producto -->
<div id="productModal"
     class="fixed inset-0 z-50 hidden items-center justify-center bg-black/50">

    <div class="w-full max-w-2xl rounded-2xl bg-white shadow-2xl">

        <div class="flex items-center justify-between border-b px-6 py-4">

            <h2 class="text-xl font-black">
                Información del producto
            </h2>

            <button id="closeProductModal"
                    class="text-2xl text-stone-500 hover:text-black"
                    type="button">
                &times;
            </button>

        </div>

        <div class="grid grid-cols-2 gap-4 p-6">

            <div>
                <label class="text-xs text-stone-500">Nombre</label>
                <div id="modalNombre" class="font-bold"></div>
            </div>

            <div>
                <label class="text-xs text-stone-500">Categoría</label>
                <div id="modalCategoria"></div>
            </div>

            <div>
                <label class="text-xs text-stone-500">Unidad</label>
                <div id="modalUnidad"></div>
            </div>

            <div>
                <label class="text-xs text-stone-500">Stock</label>
                <div id="modalStock"></div>
            </div>

            <div class="col-span-2">
                <label class="text-xs text-stone-500">Descripción</label>
                <div id="modalDescripcion"></div>
            </div>

            <div class="col-span-2">
                <label class="text-xs text-stone-500">Precios</label>
                <div id="modalPrecios"></div>
            </div>

        </div>

        <div class="flex justify-end border-t px-6 py-4">

            <button id="closeProductButton"
                    class="btn-secondary"
                    type="button">
                Cerrar
            </button>

        </div>

    </div>

</div>

    <%@ include file="../WEB-INF/fragments/scripts.jspf" %>
    <script type="module" src="<%= request.getContextPath() %>/assets/js/modules/productos.js"></script>
</body>
</html>
