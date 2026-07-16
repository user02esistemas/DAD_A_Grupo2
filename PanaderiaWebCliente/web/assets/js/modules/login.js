import { apiPost } from '../core/api.js';
import { routes } from '../core/config.js';
import { toastError, toastSuccess } from '../core/toast.js';
// Importamos tu función centralizada
import { saveSession } from '../core/storage.js'; 

document.addEventListener('DOMContentLoaded', () => {
    const form = document.getElementById('loginForm');
    const button = document.getElementById('loginButton');

    form.addEventListener('submit', async (event) => {
        event.preventDefault();
        setLoading(button, true);

        const formData = new FormData(form);
        const nombreUsuario = String(formData.get('nombreUsuario') || '').trim();
        const password = String(formData.get('password') || '');

        try {
            // 1. Llamamos al login
            const sesion = await apiPost('/api/auth/login', { 
                nombreUsuario: nombreUsuario, 
                password: password 
            });
            
            // 2. Usamos tu función centralizada para guardar la sesión
            // Esto asegura que se usen las mismas llaves que definiste en storage.js
            saveSession(sesion);

            toastSuccess('Ingreso correcto. Redirigiendo...', 'Bienvenido');
            window.location.href = routes.dashboard;
            
        } catch (error) {
            toastError(error.message || 'Credenciales incorrectas');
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