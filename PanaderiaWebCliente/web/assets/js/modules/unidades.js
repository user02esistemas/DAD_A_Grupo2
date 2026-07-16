import { ApiError, apiDelete, apiGet, apiPut } from '../core/api.js';
import { confirmAction } from '../core/confirm-dialog.js';
import { hasPermission } from '../core/permissions.js';
import { renderPagination } from '../core/pagination.js';
import { nextSort, updateSortHeaders } from '../core/sortable-table.js';
import { toastError } from '../core/toast.js';

let currentPage = 1;
let currentSort = 'unidadMedidaId';
let currentDir = 'desc';
const pageSize = 10;

document.addEventListener('DOMContentLoaded', () => {
    document.getElementById('reloadButton').addEventListener('click', () => loadUnits(1));
    document.getElementById('resetFiltersButton').addEventListener('click', resetFilters);
    document.getElementById('statusFilter').addEventListener('change', () => loadUnits(1));
    document.querySelectorAll('[data-sort-field]').forEach((button) => {
        button.addEventListener('click', () => {
            const next = nextSort(currentSort, currentDir, button.dataset.sortField);
            currentSort = next.sort;
            currentDir = next.dir;
            loadUnits(1);
        });
    });
    document.getElementById('searchInput').addEventListener('keydown', (event) => {
        if (event.key === 'Enter') loadUnits(1);
    });
    loadUnits();
});

function resetFilters() {
    document.getElementById('searchInput').value = '';
    document.getElementById('statusFilter').value = 'activos';
    currentSort = 'unidadMedidaId';
    currentDir = 'desc';
    loadUnits(1);
}

async function loadUnits(page = currentPage) {
    const table = document.getElementById('unitsTable');
    table.innerHTML = loadingRow();
    currentPage = page;

    try {
        const text = document.getElementById('searchInput').value.trim();
        const estado = document.getElementById('statusFilter').value;
        const params = new URLSearchParams({ page: currentPage, size: pageSize, sort: currentSort, dir: currentDir, estado });
        if (text) params.set('texto', text);

        const pageData = await apiGet(`/api/catalogos/unidades-medida?${params.toString()}`);
        renderUnits(pageData.items || []);
        updateSortHeaders(document, currentSort, currentDir);
        renderPagination({
            container: document.getElementById('unitsPagination'),
            pageData,
            onPageChange: loadUnits
        });
    } catch (error) {
        table.innerHTML = '';
        const message = error instanceof ApiError && error.status === 403
            ? 'No tienes permiso para ver las unidades de medida.'
            : error.message || 'No se pudieron cargar las unidades de medida.';
        toastError(message);
    }
}

function renderUnits(units) {
    const table = document.getElementById('unitsTable');
    if (units.length === 0) {
        table.innerHTML = '<tr><td colspan="4" class="px-4 py-8 text-center text-stone-500">No hay unidades de medida para mostrar.</td></tr>';
        return;
    }

    table.innerHTML = units.map(unit => `
        <tr class="group transition-colors duration-150 hover:bg-orange-50/35">
            <td class="px-4 py-3.5 align-middle font-semibold text-stone-900">${escapeHtml(unit.nombre)}</td>
            <td class="px-4 py-3.5 align-middle text-stone-600">${escapeHtml(unit.abreviatura)}</td>
            <td class="px-4 py-3.5 align-middle">${renderStatus(unit)}</td>
            <td class="w-12 px-2 py-3.5 align-middle text-right">${renderActions(unit)}</td>
        </tr>
    `).join('');
    bindEvents();
}

function renderActions(unit) {
    if (isInactive(unit)) {
        return hasPermission('unidades.activar')
            ? `<button class="btn-activate inline-flex h-8 w-8 items-center justify-center rounded-md text-emerald-600 transition hover:bg-emerald-50" data-id="${unit.unidadMedidaId}" type="button" title="Activar"><i class="bi bi-check-circle"></i></button>`
            : '';
    }
    return hasPermission('unidades.eliminar')
        ? `<button class="btn-delete inline-flex h-8 w-8 items-center justify-center rounded-md text-red-600 transition hover:bg-red-50" data-id="${unit.unidadMedidaId}" type="button" title="Desactivar"><i class="bi bi-ban"></i></button>`
        : '';
}

function bindEvents() {
    document.querySelectorAll('.btn-delete').forEach((button) => button.addEventListener('click', () => deactivateUnit(button.dataset.id)));
    document.querySelectorAll('.btn-activate').forEach((button) => button.addEventListener('click', () => activateUnit(button.dataset.id)));
}

async function deactivateUnit(id) {
    const confirmed = await confirmAction({
        title: 'Desactivar unidad de medida',
        message: 'La unidad dejará de aparecer en los listados activos. Podrá activarla después.',
        confirmLabel: 'Desactivar',
        variant: 'danger'
    });
    if (!confirmed) return;
    try {
        await apiDelete(`/api/catalogos/unidades-medida/${id}`);
        loadUnits(currentPage);
    } catch (error) {
        toastError(error.message);
    }
}

async function activateUnit(id) {
    const confirmed = await confirmAction({
        title: 'Activar unidad de medida',
        message: 'La unidad volverá a estar disponible en los listados activos.',
        confirmLabel: 'Activar',
        variant: 'success'
    });
    if (!confirmed) return;
    try {
        await apiPut(`/api/catalogos/unidades-medida/${id}/activar`, {});
        loadUnits(currentPage);
    } catch (error) {
        toastError(error.message);
    }
}

function renderStatus(unit) {
    if (isInactive(unit)) {
        return '<span class="inline-flex items-center rounded-full bg-red-50 px-2.5 py-1 text-xs font-medium text-red-700 ring-1 ring-red-200">Inactiva</span>';
    }
    return '<span class="inline-flex items-center rounded-full bg-emerald-50 px-2.5 py-1 text-xs font-medium text-emerald-700 ring-1 ring-emerald-200">Activa</span>';
}

function isInactive(unit) {
    return Boolean(unit.deletedAt);
}

function loadingRow() {
    return '<tr><td colspan="4" class="px-4 py-8 text-center text-stone-500"><i class="bi bi-arrow-repeat animate-spin mr-2"></i>Cargando unidades de medida...</td></tr>';
}

function escapeHtml(value) {
    return String(value ?? '').replaceAll('&', '&amp;').replaceAll('<', '&lt;').replaceAll('>', '&gt;').replaceAll('"', '&quot;').replaceAll("'", '&#039;');
}
