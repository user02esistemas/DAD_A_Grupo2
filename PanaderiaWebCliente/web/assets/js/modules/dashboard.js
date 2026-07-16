import { apiGet } from '../core/api.js';
import { permissionNames } from '../core/permissions.js';
import { getUser, getRoles } from '../core/storage.js';

document.addEventListener('DOMContentLoaded', async () => {
    // 1. Intentamos obtener los datos frescos del servidor
    await cargarDatosUsuario(); 
    
    // 2. Cargamos los datos desde el storage (o lo que quedó en memoria)
    const user = getUser();
    const roles = getRoles();

    // 3. Ejecutamos los renderizados
    renderWelcome(user);
    renderUserSummary(user, roles);
    renderPermissions();
    renderAdminModules();
});

async function cargarDatosUsuario() {
    try {
        const usuario = await apiGet('/api/auth/me');
        if (usuario) {
            // Guardamos los datos actualizados en el storage para que el render los use
            localStorage.setItem('panaderia.user', JSON.stringify(usuario));
            // Nota: Si el backend también devuelve roles en este endpoint, actualízalos aquí también
        }
    } catch (e) {
        console.error("No se pudo cargar el perfil del servidor", e);
    }
}

function renderWelcome(user) {
    const title = document.getElementById('welcomeTitle');
    if (title && user) {
        title.textContent = `Bienvenido, ${user.nombreUsuario}`;
    }
}

function renderUserSummary(user, roles) {
    const container = document.getElementById('userSummary');
    if (!container) return;

    const nombrePersona = user?.persona ? `${user.persona.nombre} ${user.persona.apellido}` : 'Sin datos de persona';
    const nombreRoles = roles.length > 0 ? roles.map(r => r.nombre).join(', ') : 'Sin roles asignados';

    container.innerHTML = `
        <div class="flex justify-between gap-4 border-b border-stone-100 pb-3">
            <span class="font-bold text-stone-500">Usuario</span>
            <span class="font-black text-stone-900">${escapeHtml(user?.nombreUsuario || 'No disponible')}</span>
        </div>
        <div class="flex justify-between gap-4 border-b border-stone-100 pb-3">
            <span class="font-bold text-stone-500">Persona</span>
            <span class="font-black text-stone-900">${escapeHtml(nombrePersona)}</span>
        </div>
        <div class="flex justify-between gap-4">
            <span class="font-bold text-stone-500">Roles</span>
            <span class="font-black text-stone-900">${escapeHtml(nombreRoles)}</span>
        </div>
    `;
}

function renderPermissions() {
    const container = document.getElementById('permissionsSummary');
    if (!container) return;

    const names = permissionNames();
    if (names.length === 0) {
        container.innerHTML = '<span class="text-sm text-stone-500">No hay permisos cargados en la sesión.</span>';
        return;
    }

    container.innerHTML = names
        .map((name) => `<span class="badge bg-amber-100 text-amber-800 px-2 py-1 rounded text-xs font-bold">${escapeHtml(name)}</span>`)
        .join('');
}

function renderAdminModules() {
    const container = document.querySelector('main');
    if (!container) return;

    const names = permissionNames();
    const hasReportPerm = names.includes('VER_REPORTES');
    const hasUserPerm = names.includes('GESTIONAR_USUARIOS');

    if (hasReportPerm || hasUserPerm) {
        const section = document.createElement('section');
        section.className = 'mt-8 grid gap-5 md:grid-cols-2';
        section.innerHTML = `
            ${hasReportPerm ? `
                <a href="${window.PANADERIA_CONTEXT_PATH}/reportes/index.jsp" class="card p-6 border-l-4 border-pan-600 hover:bg-stone-100 transition shadow-sm">
                    <h2 class="text-lg font-black"><i class="bi bi-graph-up"></i> Módulo de Reportes</h2>
                    <p class="text-sm text-stone-500">Acceso a métricas de ventas y auditoría.</p>
                </a>
            ` : ''}
            ${hasUserPerm ? `
                <a href="${window.PANADERIA_CONTEXT_PATH}/usuarios/index.jsp" class="card p-6 border-l-4 border-blue-600 hover:bg-stone-100 transition shadow-sm">
                    <h2 class="text-lg font-black"><i class="bi bi-people"></i> Gestión de Usuarios</h2>
                    <p class="text-sm text-stone-500">Administración de accesos del sistema.</p>
                </a>
            ` : ''}
        `;
        container.appendChild(section);
    }
}

function escapeHtml(value) {
    return String(value)
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#039;');
}