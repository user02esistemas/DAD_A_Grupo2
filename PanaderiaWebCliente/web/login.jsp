<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <% request.setAttribute("pageTitle", "Iniciar sesi&oacute;n"); %>
    <%@ include file="WEB-INF/fragments/head.jspf" %>
</head>
<body class="min-h-screen bg-stone-950 text-stone-900">
    <main class="grid min-h-screen lg:grid-cols-[1.05fr_0.95fr]">
        <section class="relative hidden overflow-hidden bg-gradient-to-br from-pan-900 via-stone-900 to-black p-12 text-white lg:block">
            <div class="absolute -left-24 top-20 h-72 w-72 rounded-full bg-pan-500/20 blur-3xl"></div>
            <div class="absolute bottom-10 right-10 h-96 w-96 rounded-full bg-amber-200/10 blur-3xl"></div>
            <div class="relative z-10 flex h-full flex-col justify-between">
                <div class="flex items-center gap-3">
                    <div class="grid h-12 w-12 place-items-center rounded-2xl bg-pan-500 shadow-lg shadow-pan-500/30">
                        <i class="bi bi-basket2-fill text-2xl"></i>
                    </div>
                    <div>
                        <p class="text-sm font-semibold uppercase tracking-[0.28em] text-amber-200">Panader&iacute;a</p>
                        <h1 class="text-2xl font-black">Don Andr&eacute;s</h1>
                    </div>
                </div>
                <div class="max-w-xl">
                    <p class="mb-4 text-sm font-bold uppercase tracking-[0.28em] text-amber-200">Sistema distribuido</p>
                    <h2 class="text-5xl font-black leading-tight">Gestion comercial </h2>
                    <p class="mt-6 text-lg text-stone-300">Accede a productos, ventas, clientes y reportes segun tus permisos de usuario.</p>
                </div>
            </div>
        </section>

        <section class="grid place-items-center bg-stone-50 px-6 py-10">
            <div class="w-full max-w-md">
                <div class="mb-8 text-center lg:hidden">
                    <div class="mx-auto mb-3 grid h-14 w-14 place-items-center rounded-2xl bg-pan-500 text-white">
                        <i class="bi bi-basket2-fill text-2xl"></i>
                    </div>
                    <h1 class="text-2xl font-black text-stone-900">Panader&iacute;a Don Andr&eacute;s</h1>
                </div>

                <div class="card p-8">
                    <p class="text-sm font-bold uppercase tracking-wide text-pan-600">Bienvenido</p>
                    <h2 class="mt-2 text-3xl font-black text-stone-900">Iniciar sesi&oacute;n</h2>
                    <p class="mt-2 text-sm text-stone-500">Usa tus credenciales del sistema para ingresar.</p>

                    <form id="loginForm" class="mt-8 space-y-5">
                        <div>
                            <label class="mb-2 block text-sm font-bold text-stone-700" for="nombreUsuario">Usuario</label>
                            <input id="nombreUsuario" class="form-input" name="nombreUsuario" autocomplete="username" required>
                        </div>
                        <div>
                            <label class="mb-2 block text-sm font-bold text-stone-700" for="password">Contrase&ntilde;a</label>
                            <input id="password" class="form-input" name="password" type="password" autocomplete="current-password" required>
                        </div>
                        <button id="loginButton" class="btn-primary w-full" type="submit">
                            <i class="bi bi-box-arrow-in-right"></i>
                            Ingresar
                        </button>
                    </form>
                </div>
            </div>
        </section>
    </main>

    <script>
        window.PANADERIA_CONTEXT_PATH = '<%= request.getContextPath() %>';
        window.PANADERIA_API_BASE_URL = window.PANADERIA_API_BASE_URL || 'http://localhost:8082';
    </script>
    <div id="toastContainer" class="toast-container"></div>
    <script type="module" src="<%= request.getContextPath() %>/assets/js/modules/login.js"></script>
</body>
</html>
