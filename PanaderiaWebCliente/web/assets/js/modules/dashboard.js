import { permissionNames } from '../core/permissions.js';
import { getRoles, getUser } from '../core/storage.js';

document.addEventListener('DOMContentLoaded', () => {
    renderWelcome();
    renderUserSummary();
    renderPermissions();
});

function renderWelcome() {
    const user = getUser();
    const title = document.getElementById('welcomeTitle');
    if (title && user) {
        title.textContent = `Bienvenido, ${user.nombreUsuario}`;
    }
}

function renderUserSummary() {
    const user = getUser();
    const roles = getRoles();
    const container = document.getElementById('userSummary');
    if (!container) {
        return;
    }

    container.innerHTML = `
        <div class="flex justify-between gap-4 border-b border-stone-100 pb-3">
            <span class="font-bold text-stone-500">Usuario</span>
            <span class="font-black text-stone-900">${escapeHtml(user?.nombreUsuario || 'No disponible')}</span>
        </div>
        <div class="flex justify-between gap-4 border-b border-stone-100 pb-3">
            <span class="font-bold text-stone-500">Persona</span>
            <span class="font-black text-stone-900">${escapeHtml(user?.persona?.nombre || '')} ${escapeHtml(user?.persona?.apellido || '')}</span>
        </div>
        <div class="flex justify-between gap-4">
            <span class="font-bold text-stone-500">Roles</span>
            <span class="font-black text-stone-900">${escapeHtml(roles.map((role) => role.nombre).join(', ') || 'Sin roles')}</span>
        </div>
    `;
}

function renderPermissions() {
    const container = document.getElementById('permissionsSummary');
    if (!container) {
        return;
    }

    const names = permissionNames();
    if (names.length === 0) {
        container.innerHTML = '<span class="text-sm text-stone-500">No hay permisos cargados en la sesi\u00f3n.</span>';
        return;
    }

    container.innerHTML = names
        .map((name) => `<span class="badge">${escapeHtml(name)}</span>`)
        .join('');
}

function escapeHtml(value) {
    return String(value)
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#039;');
}
