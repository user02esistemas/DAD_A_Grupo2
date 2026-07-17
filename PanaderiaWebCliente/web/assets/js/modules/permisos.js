import { ApiError, apiGet } from '../core/api.js';
import { renderPagination } from '../core/pagination.js';
import { nextSort, updateSortHeaders } from '../core/sortable-table.js';
import { toastError } from '../core/toast.js';

let currentPage = 1;
let currentSort = 'permisoId';
let currentDir = 'desc';
const pageSize = 10;

document.addEventListener('DOMContentLoaded', () => {
    document.getElementById('reloadButton').addEventListener('click', () => loadPermissions(1));
    document.getElementById('resetFiltersButton').addEventListener('click', resetFilters);
    document.getElementById('statusFilter').addEventListener('change', () => loadPermissions(1));
    document.getElementById('searchInput').addEventListener('keydown', (event) => { if (event.key === 'Enter') loadPermissions(1); });
    document.querySelectorAll('[data-sort-field]').forEach((button) => button.addEventListener('click', () => {
        ({ sort: currentSort, dir: currentDir } = nextSort(currentSort, currentDir, button.dataset.sortField));
        loadPermissions(1);
    }));
    loadPermissions();
});

function resetFilters() {
    document.getElementById('searchInput').value = '';
    document.getElementById('statusFilter').value = 'activos';
    currentSort = 'permisoId';
    currentDir = 'desc';
    loadPermissions(1);
}

async function loadPermissions(page = currentPage) {
    const table = document.getElementById('permissionsTable');
    currentPage = page;
    table.innerHTML = loadingRow();
    try {
        const params = new URLSearchParams({ page: currentPage, size: pageSize, sort: currentSort, dir: currentDir, estado: document.getElementById('statusFilter').value });
        const texto = document.getElementById('searchInput').value.trim();
        if (texto) params.set('texto', texto);
        const pageData = await apiGet(`/api/permisos?${params.toString()}`);
        const permissions = pageData.items || [];
        table.innerHTML = permissions.length ? permissions.map((permission) => `<tr class="transition-colors duration-150 hover:bg-orange-50/35"><td class="px-4 py-3.5 align-middle font-mono font-medium text-stone-900">${escapeHtml(permission.nombre)}</td><td class="px-4 py-3.5 align-middle text-slate-700">${escapeHtml(permission.descripcion || 'Sin descripcion')}</td><td class="px-4 py-3.5 align-middle">${statusBadge(permission)}</td></tr>`).join('') : emptyRow('No hay permisos para los filtros seleccionados.');
        updateSortHeaders(document, currentSort, currentDir);
        renderPagination({ container: document.getElementById('permissionsPagination'), pageData, onPageChange: loadPermissions });
    } catch (error) {
        table.innerHTML = emptyRow('No se pudieron cargar los permisos.');
        toastError(error instanceof ApiError && error.status === 403 ? 'No tienes permiso permisos.listar para ver este modulo.' : error.message || 'No se pudieron cargar los permisos.');
    }
}

function statusBadge(permission) { return permission.deletedAt ? '<span class="inline-flex rounded-full bg-red-50 px-2.5 py-1 text-xs font-medium text-red-700 ring-1 ring-red-200">Inactivo</span>' : '<span class="inline-flex rounded-full bg-emerald-50 px-2.5 py-1 text-xs font-medium text-emerald-700 ring-1 ring-emerald-200">Activo</span>'; }
function loadingRow() { return '<tr><td colspan="3" class="px-4 py-10 text-center text-slate-500"><i class="bi bi-arrow-repeat animate-spin mr-2"></i>Cargando permisos...</td></tr>'; }
function emptyRow(message) { return `<tr><td colspan="3" class="px-4 py-10 text-center text-slate-500">${escapeHtml(message)}</td></tr>`; }
function escapeHtml(value) { return String(value ?? '').replaceAll('&', '&amp;').replaceAll('<', '&lt;').replaceAll('>', '&gt;').replaceAll('"', '&quot;').replaceAll("'", '&#039;'); }
