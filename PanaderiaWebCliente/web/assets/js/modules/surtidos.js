import { apiDelete, apiGet, apiPut } from '../core/api.js';
import { confirmAction } from '../core/confirm-dialog.js';
import { hasPermission } from '../core/permissions.js';
import { renderPagination } from '../core/pagination.js';
import { nextSort, updateSortHeaders } from '../core/sortable-table.js';
import { toastError, toastSuccess } from '../core/toast.js';

let currentPage = 1;
let currentSort = 'surtidoId';
let currentDir = 'desc';

document.addEventListener('DOMContentLoaded', () => {
    document.getElementById('reloadButton').addEventListener('click', () => loadBundles(1));
    document.getElementById('resetFiltersButton').addEventListener('click', resetFilters);
    document.getElementById('statusFilter').addEventListener('change', () => loadBundles(1));
    document.getElementById('searchInput').addEventListener('keydown', (event) => { if (event.key === 'Enter') loadBundles(1); });
    document.querySelectorAll('[data-sort-field]').forEach((button) => button.addEventListener('click', () => {
        const next = nextSort(currentSort, currentDir, button.dataset.sortField);
        currentSort = next.sort;
        currentDir = next.dir;
        loadBundles(1);
    }));
    document.getElementById('bundlesTable').addEventListener('click', handleActions);
    loadBundles();
});

async function loadBundles(page = currentPage) {
    currentPage = page;
    const table = document.getElementById('bundlesTable');
    table.innerHTML = loadingRow();
    try {
        const params = new URLSearchParams({ page: currentPage, size: 10, estado: document.getElementById('statusFilter').value, sort: currentSort, dir: currentDir });
        const texto = document.getElementById('searchInput').value.trim();
        if (texto) params.set('texto', texto);
        const pageData = await apiGet(`/api/surtidos?${params.toString()}`);
        renderBundles(pageData.items || []);
        updateSortHeaders(document, currentSort, currentDir);
        renderPagination({ container: document.getElementById('bundlesPagination'), pageData, onPageChange: loadBundles });
    } catch (error) {
        table.innerHTML = emptyRow('No se pudieron cargar los surtidos.');
        toastError(error.message || 'No se pudieron cargar los surtidos.');
    }
}

function renderBundles(items) {
    const table = document.getElementById('bundlesTable');
    if (!items.length) { table.innerHTML = emptyRow('No hay surtidos para los filtros seleccionados.'); return; }
    table.innerHTML = items.map((bundle) => `<tr class="group transition-colors duration-150 hover:bg-orange-50/35"><td class="px-4 py-3.5"><div class="font-semibold text-stone-900">${escapeHtml(bundle.nombre)}</div><div class="mt-1 text-xs text-slate-500">ID ${bundle.surtidoId}</div></td><td class="px-4 py-3.5"><span class="inline-flex rounded-full bg-slate-100 px-2.5 py-1 text-xs font-medium text-slate-700">${bundle.cantidadItems} item${Number(bundle.cantidadItems) === 1 ? '' : 's'}</span></td><td class="px-4 py-3.5">${bundle.deletedAt ? '<span class="inline-flex rounded-full bg-red-50 px-2.5 py-1 text-xs font-medium text-red-700 ring-1 ring-red-200">Inactivo</span>' : '<span class="inline-flex rounded-full bg-emerald-50 px-2.5 py-1 text-xs font-medium text-emerald-700 ring-1 ring-emerald-200">Activo</span>'}</td><td class="w-12 px-2 py-3.5 text-right">${actions(bundle)}</td></tr>`).join('');
}

function actions(bundle) {
    if (bundle.deletedAt) return hasPermission('surtidos.activar') ? `<button data-action="activate" data-id="${bundle.surtidoId}" class="inline-flex h-8 w-8 items-center justify-center rounded-md text-emerald-600 transition hover:bg-emerald-50" type="button" title="Activar"><i class="bi bi-check-circle"></i></button>` : '';
    const items = [];
    if (hasPermission('surtidos.editar')) items.push(`<button data-action="edit" data-id="${bundle.surtidoId}" class="inline-flex h-8 w-8 items-center justify-center rounded-md text-slate-500 transition hover:bg-slate-100 hover:text-pan-600" type="button" title="Editar"><i class="bi bi-pencil"></i></button>`);
    if (hasPermission('surtidos.desactivar')) items.push(`<button data-action="deactivate" data-id="${bundle.surtidoId}" class="inline-flex h-8 w-8 items-center justify-center rounded-md text-red-600 transition hover:bg-red-50" type="button" title="Desactivar"><i class="bi bi-ban"></i></button>`);
    return `<div class="flex justify-end gap-1">${items.join('')}</div>`;
}

async function handleActions(event) {
    const button = event.target.closest('[data-action]');
    if (!button) return;
    const id = button.dataset.id;
    if (button.dataset.action === 'edit') window.location.href = `editar.jsp?id=${encodeURIComponent(id)}`;
    if (button.dataset.action === 'deactivate') await deactivateBundle(id);
    if (button.dataset.action === 'activate') await activateBundle(id);
}

async function deactivateBundle(id) {
    if (!await confirmAction({ title: 'Desactivar surtido', message: 'El surtido dejará de estar disponible en la administración y POS.', confirmLabel: 'Desactivar', variant: 'danger' })) return;
    try { await apiDelete(`/api/surtidos/${id}`); toastSuccess('Surtido desactivado correctamente.'); loadBundles(currentPage); } catch (error) { toastError(error.message || 'No se pudo desactivar el surtido.'); }
}

async function activateBundle(id) {
    if (!await confirmAction({ title: 'Activar surtido', message: 'El surtido volverá a estar disponible para el POS.', confirmLabel: 'Activar', variant: 'success' })) return;
    try { await apiPut(`/api/surtidos/${id}/activar`, {}); toastSuccess('Surtido activado correctamente.'); loadBundles(currentPage); } catch (error) { toastError(error.message || 'No se pudo activar el surtido.'); }
}

function resetFilters() { document.getElementById('searchInput').value = ''; document.getElementById('statusFilter').value = 'activos'; currentSort = 'surtidoId'; currentDir = 'desc'; loadBundles(1); }
function loadingRow() { return '<tr><td colspan="4" class="px-4 py-10 text-center text-slate-500"><i class="bi bi-arrow-repeat animate-spin mr-2"></i>Cargando surtidos...</td></tr>'; }
function emptyRow(message) { return `<tr><td colspan="4" class="px-4 py-10 text-center text-slate-500">${escapeHtml(message)}</td></tr>`; }
function escapeHtml(value) { return String(value ?? '').replaceAll('&', '&amp;').replaceAll('<', '&lt;').replaceAll('>', '&gt;').replaceAll('"', '&quot;').replaceAll("'", '&#039;'); }
