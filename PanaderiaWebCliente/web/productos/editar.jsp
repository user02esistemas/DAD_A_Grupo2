<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <% request.setAttribute("pageTitle", "Editar producto"); %>
    <%@ include file="../WEB-INF/fragments/head.jspf" %>
</head>

<body class="min-h-screen text-stone-900">

    <%@ include file="../WEB-INF/fragments/sidebar.jspf" %>

    <div class="min-h-screen lg:pl-72">

        <%@ include file="../WEB-INF/fragments/topbar.jspf" %>

        <main class="p-4 lg:p-8">

            <section class="mb-6">

                <p class="text-sm font-bold uppercase tracking-wide text-pan-600">
                    Módulo productos
                </p>

                <h1 class="text-3xl font-black">
                    Editar producto
                </h1>

            </section>

            <section class="card p-6">

                <!-- Id oculto -->
                <input
                    id="productoId"
                    type="hidden">

                <div class="grid gap-5 md:grid-cols-2">

                    <div>

                        <label class="block mb-2 font-semibold">
                            Nombre
                        </label>

                        <input
                            id="nombre"
                            class="form-input"
                            type="text">

                    </div>

                    <div>

                        <label class="block mb-2 font-semibold">
                            Categoría
                        </label>

                        <select
                            id="categoria"
                            class="form-input">

                        </select>

                    </div>

                    <div class="md:col-span-2">

                        <label class="block mb-2 font-semibold">
                            Descripción
                        </label>

                        <textarea
                            id="descripcion"
                            rows="4"
                            class="form-input"></textarea>

                    </div>

                    <div>

                        <label class="block mb-2 font-semibold">
                            Stock
                        </label>

                        <input
                            id="stock"
                            type="number"
                            class="form-input">

                    </div>

                    <div>

                        <label class="block mb-2 font-semibold">
                            Unidad mínima de venta
                        </label>

                        <input
                            id="unidadVentaMinima"
                            type="number"
                            class="form-input">

                    </div>

                    <div>

                        <label class="block mb-2 font-semibold">
                            Unidad de medida
                        </label>

                        <select
                            id="unidadMedida"
                            class="form-input">

                        </select>

                    </div>

                    <div>

                        <label class="block mb-2 font-semibold">
                            Medida
                        </label>

                        <input
                            id="medida"
                            type="number"
                            step="0.01"
                            class="form-input">

                    </div>

                    <div class="md:col-span-2">

                        <label class="block mb-2 font-semibold">
                            Foto (URL)
                        </label>

                        <input
                            id="foto"
                            class="form-input"
                            type="text">

                    </div>

                    <input
                        id="precioId"
                        type="hidden">

                    <div>

                        <label class="block mb-2 font-semibold">
                            Tipo de precio
                        </label>

                        <select
                            id="nombrePrecio"
                            class="form-input">

                        </select>

                    </div>

                    <div>

                        <label class="block mb-2 font-semibold">
                            Precio principal
                        </label>

                        <input
                            id="precio"
                            type="number"
                            step="0.01"
                            min="0"
                            class="form-input">

                    </div>

                    <div class="md:col-span-2">
                        <label class="block mb-2 font-semibold">
                            Precios actuales
                        </label>
                        <div
                            id="preciosActuales"
                            class="rounded-2xl border border-stone-200 bg-stone-50 p-4 text-sm text-stone-600">
                            Sin precios registrados.
                        </div>
                    </div>

                </div>

                <div class="mt-8 flex justify-end gap-3">

                    <a
                        href="<%=request.getContextPath()%>/productos/"
                        class="btn-secondary">

                        Cancelar

                    </a>

                    <button
                        id="saveButton"
                        class="btn-primary"
                        type="button">

                        <i class="bi bi-pencil-square"></i>

                        Guardar cambios

                    </button>

                </div>

            </section>

        </main>

    </div>

    <%@ include file="../WEB-INF/fragments/scripts.jspf" %>

    <script
        type="module"
        src="<%=request.getContextPath()%>/assets/js/modules/productos/editar.js">
    </script>

</body>
</html>
