import { ApiError, apiDelete, apiGet, apiPut } from '../core/api.js';
import { confirmAction } from '../core/confirm-dialog.js';
import { hasPermission } from '../core/permissions.js';
import { renderPagination } from '../core/pagination.js';
import { nextSort, updateSortHeaders } from '../core/sortable-table.js';
import { toastError, toastSuccess } from '../core/toast.js';

let currentPage = 1;
let currentSort = 'rolId';
let currentDir = 'desc';
const pageSize = 10;

document.addEventListener('DOMContentLoaded', () => {
    document.getElementById('reloadButton').addEventListener('click', () => loadRoles(1));
    document.getElementById('resetFiltersButton').addEventListener('click', resetFilters);
    document.getElementById('statusFilter').addEventListener('change', () => loadRoles(1));
    document.getElementById('searchInput').addEventListener('keydown', (event) => { if (event.key === 'Enter') loadRoles(1); });
    document.querySelectorAll('[data-sort-field]').forEach((button) => button.addEventListener('click', () => {
        ({ sort: currentSort, dir: currentDir } = nextSort(currentSort, currentDir, button.dataset.sortField));
        loadRoles(1);
    }));
    document.getElementById('rolesTable').addEventListener('click', handleTableClick);
    loadRoles();
});

function resetFilters() {
    document.getElementById('searchInput').value = '';
    document.getElementById('statusFilter').value = 'activos';
    currentSort = 'rolId';
    currentDir = 'desc';
    loadRoles(1);
}

async function loadRoles(page = currentPage) {
    const table = document.getElementById('rolesTable');
    currentPage = page;
    table.innerHTML = loadingRow();
    try {
        const params = new URLSearchParams({ page: currentPage, size: pageSize, sort: currentSort, dir: currentDir, estado: document.getElementById('statusFilter').value });
        const texto = document.getElementById('searchInput').value.trim();
        if (texto) params.set('texto', texto);
        const pageData = await apiGet(`/api/roles?${params.toString()}`);
        renderRoles(pageData.items || []);
        updateSortHeaders(document, currentSort, currentDir);
        renderPagination({ container: document.getElementById('rolesPagination'), pageData, onPageChange: loadRoles });
    } catch (error) {
        table.innerHTML = emptyRow('No se pudieron cargar los roles.');
        toastError(error instanceof ApiError && error.status === 403 ? 'No tienes permiso roles.listar para ver este modulo.' : error.message || 'No se pudieron cargar los roles.');
    }
}

function renderRoles(roles) {
    const table = document.getElementById('rolesTable');
    if (!roles.length) { table.innerHTML = emptyRow('No hay roles para los filtros seleccionados.'); return; }
    table.innerHTML = roles.map((role) => `<tr class="group transition-colors duration-150 hover:bg-orange-50/35">
        <td class="px-4 py-3.5 align-middle font-semibold text-stone-900">${escapeHtml(role.nombre)}</td>
        <td class="px-4 py-3.5 align-middle text-slate-700">${escapeHtml(role.descripcion || 'Sin descripcion')}</td>
        <td class="px-4 py-3.5 align-middle"><span class="badge">${Array.isArray(role.permisoIds) ? role.permisoIds.length : Array.isArray(role.permisos) ? role.permisos.length : 0}</span></td>
        <td class="px-4 py-3.5 align-middle">${statusBadge(role)}</td><td class="w-24 px-2 py-3.5 align-middle text-right">${actions(role)}</td></tr>`).join('');
}

function actions(role) {
    const id = Number(role.rolId);
    if (!Number.isInteger(id) || id <= 0) return '';
    if (role.deletedAt) return hasPermission('roles.activar') ? button('activate', id, 'bi-check-circle', 'text-emerald-600 transition hover:bg-emerald-50', 'Activar') : '';
    const buttons = [];
    if (hasPermission('roles.editar')) buttons.push(button('edit', id, 'bi-pencil', 'text-slate-500 transition hover:bg-slate-100 hover:text-pan-600', 'Editar'));
    if (hasPermission('roles.eliminar')) buttons.push(button('deactivate', id, 'bi-ban', 'text-red-600 transition hover:bg-red-50', 'Desactivar'));
    return `<div class="flex justify-end gap-1">${buttons.join('')}</div>`;
}

function button(action, id, icon, classes, title) { return `<button class="inline-flex h-8 w-8 items-center justify-center rounded-md ${classes}" data-action="${action}" data-id="${id}" type="button" title="${title}"><i class="bi ${icon}"></i></button>`; }
async function handleTableClick(event) {
    const target = event.target.closest('[data-action]');
    if (!target) return;
    const id = Number(target.dataset.id);
    if (!Number.isInteger(id) || id <= 0) return;
    if (target.dataset.action === 'edit') window.location.href = `editar.jsp?id=${encodeURIComponent(id)}`;
    if (target.dataset.action === 'deactivate') await deactivateRole(id);
    if (target.dataset.action === 'activate') await activateRole(id);
}
async function deactivateRole(id) {
    if (!await confirmAction({ title: 'Desactivar rol', message: 'El rol dejara de estar disponible para asignar a usuarios.', confirmLabel: 'Desactivar', variant: 'danger' })) return;
    try { await apiDelete(`/api/roles/${id}`); toastSuccess('Rol desactivado correctamente.'); loadRoles(currentPage); } catch (error) { toastError(error.message || 'No se pudo desactivar el rol.'); }
}
async function activateRole(id) {
    if (!await confirmAction({ title: 'Activar rol', message: 'El rol volvera a estar disponible para asignar a usuarios.', confirmLabel: 'Activar', variant: 'success' })) return;
    try { await apiPut(`/api/roles/${id}/activar`, {}); toastSuccess('Rol activado correctamente.'); loadRoles(currentPage); } catch (error) { toastError(error.message || 'No se pudo activar el rol.'); }
}
function statusBadge(role) { return role.deletedAt ? '<span class="inline-flex rounded-full bg-red-50 px-2.5 py-1 text-xs font-medium text-red-700 ring-1 ring-red-200">Inactivo</span>' : '<span class="inline-flex rounded-full bg-emerald-50 px-2.5 py-1 text-xs font-medium text-emerald-700 ring-1 ring-emerald-200">Activo</span>'; }
function loadingRow() { return '<tr><td colspan="5" class="px-4 py-10 text-center text-slate-500"><i class="bi bi-arrow-repeat animate-spin mr-2"></i>Cargando roles...</td></tr>'; }
function emptyRow(message) { return `<tr><td colspan="5" class="px-4 py-10 text-center text-slate-500">${escapeHtml(message)}</td></tr>`; }
function escapeHtml(value) { return String(value ?? '').replaceAll('&', '&amp;').replaceAll('<', '&lt;').replaceAll('>', '&gt;').replaceAll('"', '&quot;').replaceAll("'", '&#039;'); }
