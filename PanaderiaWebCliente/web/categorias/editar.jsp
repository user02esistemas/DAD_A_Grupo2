<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <% request.setAttribute("pageTitle", "Editar categoría"); %>
    <%@ include file="../WEB-INF/fragments/head.jspf" %>
</head>

<body class="min-h-screen text-stone-900">

    <%@ include file="../WEB-INF/fragments/sidebar.jspf" %>

    <div class="min-h-screen lg:pl-72">

        <%@ include file="../WEB-INF/fragments/topbar.jspf" %>

        <main class="p-4 lg:p-8">

            <section class="mb-6">

                <p class="text-sm font-bold uppercase tracking-wide text-pan-600">
                    Módulo categorías
                </p>

                <h1 class="text-3xl font-black">
                    Editar categoría
                </h1>

            </section>


            <section class="card p-6">


                <!-- Id oculto -->
                <input
                    id="categoriaId"
                    type="hidden">



                <div class="grid gap-5">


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
                            Descripción
                        </label>


                        <textarea
                            id="descripcion"
                            rows="4"
                            class="form-input"></textarea>


                    </div>


                </div>



                <div class="mt-8 flex justify-end gap-3">


                    <a
                        href="<%=request.getContextPath()%>/categorias/"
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
        src="<%=request.getContextPath()%>/assets/js/modules/categorias/editar.js">
    </script>


</body>
</html>