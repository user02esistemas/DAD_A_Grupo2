import { ApiError, apiDelete, apiGet, apiPut } from '../core/api.js';
import { confirmAction } from '../core/confirm-dialog.js';
import { hasPermission } from '../core/permissions.js';
import { renderPagination } from '../core/pagination.js';
import { nextSort, updateSortHeaders } from '../core/sortable-table.js';
import { toastError, toastSuccess } from '../core/toast.js';

let currentPage = 1;
let currentSort = 'usuarioId';
let currentDir = 'desc';
const pageSize = 10;

document.addEventListener('DOMContentLoaded', () => {
    document.getElementById('reloadButton').addEventListener('click', () => loadUsers(1));
    document.getElementById('resetFiltersButton').addEventListener('click', resetFilters);
    document.getElementById('statusFilter').addEventListener('change', () => loadUsers(1));
    document.getElementById('searchInput').addEventListener('keydown', (event) => {
        if (event.key === 'Enter') loadUsers(1);
    });
    document.querySelectorAll('[data-sort-field]').forEach((button) => button.addEventListener('click', () => {
        ({ sort: currentSort, dir: currentDir } = nextSort(currentSort, currentDir, button.dataset.sortField));
        loadUsers(1);
    }));
    document.getElementById('usersTable').addEventListener('click', handleTableClick);
    loadUsers();
});

function resetFilters() {
    document.getElementById('searchInput').value = '';
    document.getElementById('statusFilter').value = 'activos';
    currentSort = 'usuarioId';
    currentDir = 'desc';
    loadUsers(1);
}

async function loadUsers(page = currentPage) {
    const table = document.getElementById('usersTable');
    currentPage = page;
    table.innerHTML = loadingRow();
    try {
        const params = new URLSearchParams({ page: currentPage, size: pageSize, sort: currentSort, dir: currentDir, estado: document.getElementById('statusFilter').value });
        const texto = document.getElementById('searchInput').value.trim();
        if (texto) params.set('texto', texto);
        const pageData = await apiGet(`/api/usuarios?${params.toString()}`);
        renderUsers(pageData.items || []);
        updateSortHeaders(document, currentSort, currentDir);
        renderPagination({ container: document.getElementById('usersPagination'), pageData, onPageChange: loadUsers });
    } catch (error) {
        table.innerHTML = emptyRow('No se pudieron cargar los usuarios.');
        toastError(error instanceof ApiError && error.status === 403 ? 'No tienes permiso usuarios.listar para ver este modulo.' : error.message || 'No se pudieron cargar los usuarios.');
    }
}

function renderUsers(users) {
    const table = document.getElementById('usersTable');
    if (!users.length) {
        table.innerHTML = emptyRow('No hay usuarios para los filtros seleccionados.');
        return;
    }
    table.innerHTML = users.map((user) => {
        const roles = Array.isArray(user.roles) && user.roles.length ? user.roles.map(escapeHtml).join(', ') : 'Sin roles';
        return `<tr class="group transition-colors duration-150 hover:bg-orange-50/35">
            <td class="px-4 py-3.5 align-middle"><div class="font-semibold text-stone-900">${escapeHtml(user.personaNombre || personName(user.persona))}</div><div class="mt-1 text-xs text-slate-500">${escapeHtml(user.persona && user.persona.numeroDocumento || '')}</div></td>
            <td class="px-4 py-3.5 align-middle font-medium text-stone-900">${escapeHtml(user.nombreUsuario)}</td>
            <td class="px-4 py-3.5 align-middle text-slate-700">${roles}</td>
            <td class="px-4 py-3.5 align-middle">${statusBadge(user)}</td>
            <td class="w-24 px-2 py-3.5 align-middle text-right">${actions(user)}</td>
        </tr>`;
    }).join('');
}

function actions(user) {
    const id = Number(user.usuarioId);
    if (!Number.isInteger(id) || id <= 0) return '';
    if (user.deletedAt) {
        return hasPermission('usuarios.eliminar') ? actionButton('activate', id, 'bi-check-circle', 'text-emerald-600 transition hover:bg-emerald-50', 'Activar') : '';
    }
    const buttons = [];
    if (hasPermission('usuarios.editar')) buttons.push(actionButton('edit', id, 'bi-pencil', 'text-slate-500 transition hover:bg-slate-100 hover:text-pan-600', 'Editar'));
    if (hasPermission('usuarios.eliminar')) buttons.push(actionButton('deactivate', id, 'bi-person-dash', 'text-red-600 transition hover:bg-red-50', 'Desactivar'));
    return `<div class="flex justify-end gap-1">${buttons.join('')}</div>`;
}

function actionButton(action, id, icon, classes, label) {
    return `<button class="inline-flex h-8 w-8 items-center justify-center rounded-md ${classes}" data-action="${action}" data-id="${id}" type="button" title="${label}"><i class="bi ${icon}"></i></button>`;
}

async function handleTableClick(event) {
    const button = event.target.closest('[data-action]');
    if (!button) return;
    const id = Number(button.dataset.id);
    if (!Number.isInteger(id) || id <= 0) return;
    if (button.dataset.action === 'edit') window.location.href = `editar.jsp?id=${encodeURIComponent(id)}`;
    if (button.dataset.action === 'deactivate') await deactivateUser(id);
    if (button.dataset.action === 'activate') await activateUser(id);
}

async function deactivateUser(id) {
    if (!await confirmAction({ title: 'Desactivar usuario', message: 'La cuenta no podra iniciar sesion hasta que sea activada nuevamente.', confirmLabel: 'Desactivar', variant: 'danger' })) return;
    try {
        await apiDelete(`/api/usuarios/${id}`);
        toastSuccess('Usuario desactivado correctamente.');
        loadUsers(currentPage);
    } catch (error) { toastError(error.message || 'No se pudo desactivar el usuario.'); }
}

async function activateUser(id) {
    if (!await confirmAction({ title: 'Activar usuario', message: 'La cuenta volvera a estar disponible para iniciar sesion.', confirmLabel: 'Activar', variant: 'success' })) return;
    try {
        await apiPut(`/api/usuarios/${id}/activar`, {});
        toastSuccess('Usuario activado correctamente.');
        loadUsers(currentPage);
    } catch (error) { toastError(error.message || 'No se pudo activar el usuario.'); }
}

function personName(person) { return `${person && person.nombre || ''} ${person && person.apellido || ''}`.trim() || 'Sin vincular'; }
function statusBadge(user) { return user.deletedAt ? '<span class="inline-flex rounded-full bg-red-50 px-2.5 py-1 text-xs font-medium text-red-700 ring-1 ring-red-200">Inactivo</span>' : '<span class="inline-flex rounded-full bg-emerald-50 px-2.5 py-1 text-xs font-medium text-emerald-700 ring-1 ring-emerald-200">Activo</span>'; }
function loadingRow() { return '<tr><td colspan="5" class="px-4 py-10 text-center text-slate-500"><i class="bi bi-arrow-repeat animate-spin mr-2"></i>Cargando usuarios...</td></tr>'; }
function emptyRow(message) { return `<tr><td colspan="5" class="px-4 py-10 text-center text-slate-500">${escapeHtml(message)}</td></tr>`; }
function escapeHtml(value) { return String(value ?? '').replaceAll('&', '&amp;').replaceAll('<', '&lt;').replaceAll('>', '&gt;').replaceAll('"', '&quot;').replaceAll("'", '&#039;'); }
