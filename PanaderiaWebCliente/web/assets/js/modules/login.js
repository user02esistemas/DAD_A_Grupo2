import { login, redirectIfAuthenticated } from '../core/auth.js';
import { routes } from '../core/config.js';
import { toastError, toastSuccess } from '../core/toast.js';

document.addEventListener('DOMContentLoaded', () => {
    redirectIfAuthenticated();

    const form = document.getElementById('loginForm');
    const button = document.getElementById('loginButton');

    form.addEventListener('submit', async (event) => {
        event.preventDefault();
        setLoading(button, true);

        const formData = new FormData(form);
        const nombreUsuario = String(formData.get('nombreUsuario') || '').trim();
        const password = String(formData.get('password') || '');

        try {
            await login(nombreUsuario, password);
            toastSuccess('Ingreso correcto. Redirigiendo al panel...', 'Bienvenido');
            window.location.href = routes.dashboard;
        } catch (error) {
            toastError(error.message || 'No se pudo iniciar sesi\u00f3n.');
        } finally {
            setLoading(button, false);
        }
    });
});

function setLoading(button, loading) {
    button.disabled = loading;
    button.innerHTML = loading
        ? '<i class="bi bi-arrow-repeat animate-spin"></i> Validando...'
        : '<i class="bi bi-box-arrow-in-right"></i> Ingresar';
}
