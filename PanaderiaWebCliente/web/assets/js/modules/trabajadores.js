import { ApiError, apiDelete, apiGet, apiPut } from '../core/api.js';
import { confirmAction } from '../core/confirm-dialog.js';
import { hasPermission } from '../core/permissions.js';
import { renderPagination } from '../core/pagination.js';
import { nextSort, updateSortHeaders } from '../core/sortable-table.js';
import { toastError, toastSuccess } from '../core/toast.js';

let currentPage = 1;
let currentSort = 'trabajadorId';
let currentDir = 'desc';
const pageSize = 10;

document.addEventListener('DOMContentLoaded', async () => {
    bindEvents();
    await loadCargoFilter();
    loadWorkers();
});

function bindEvents() {
    document.getElementById('reloadButton').addEventListener('click', () => loadWorkers(1));
    document.getElementById('resetFiltersButton').addEventListener('click', resetFilters);
    document.getElementById('cargoFilter').addEventListener('change', () => loadWorkers(1));
    document.getElementById('statusFilter').addEventListener('change', () => loadWorkers(1));
    document.getElementById('searchInput').addEventListener('keydown', (event) => {
        if (event.key === 'Enter') loadWorkers(1);
    });
    document.querySelectorAll('[data-sort-field]').forEach((button) => {
        button.addEventListener('click', () => {
            const next = nextSort(currentSort, currentDir, button.dataset.sortField);
            currentSort = next.sort;
            currentDir = next.dir;
            loadWorkers(1);
        });
    });
    document.getElementById('workersTable').addEventListener('click', handleTableClick);
    document.getElementById('closeWorkerModalButton').addEventListener('click', closeDetailModal);
    document.getElementById('workerDetailModal').addEventListener('click', (event) => {
        if (event.target.id === 'workerDetailModal') closeDetailModal();
    });
}

async function loadCargoFilter() {
    const select = document.getElementById('cargoFilter');
    try {
        const cargos = await apiGet('/api/catalogos/cargos');
        select.innerHTML = '<option value="">Todos los cargos</option>' + cargos.map((cargo) =>
            `<option value="${cargo.cargoId}">${escapeHtml(cargo.nombre)}</option>`
        ).join('');
    } catch (error) {
        toastError(error.message || 'No se pudieron cargar los cargos.');
    }
}

async function loadWorkers(page = currentPage) {
    const table = document.getElementById('workersTable');
    currentPage = page;
    table.innerHTML = loadingRow();
    try {
        const params = new URLSearchParams({
            page: currentPage,
            size: pageSize,
            estado: document.getElementById('statusFilter').value,
            sort: currentSort,
            dir: currentDir
        });
        const texto = document.getElementById('searchInput').value.trim();
        const cargoId = document.getElementById('cargoFilter').value;
        if (texto) params.set('texto', texto);
        if (cargoId) params.set('cargoId', cargoId);
        const pageData = await apiGet(`/api/trabajadores?${params.toString()}`);
        renderWorkers(pageData.items || []);
        updateSortHeaders(document, currentSort, currentDir);
        renderPagination({
            container: document.getElementById('workersPagination'),
            pageData,
            onPageChange: loadWorkers
        });
    } catch (error) {
        table.innerHTML = emptyRow('No se pudieron cargar los empleados.');
        const message = error instanceof ApiError && error.status === 403
            ? 'No tienes permiso trabajadores.listar para ver este m\u00f3dulo.'
            : error.message || 'No se pudieron cargar los empleados.';
        toastError(message);
    }
}

function resetFilters() {
    document.getElementById('searchInput').value = '';
    document.getElementById('cargoFilter').value = '';
    document.getElementById('statusFilter').value = 'activos';
    currentSort = 'trabajadorId';
    currentDir = 'desc';
    loadWorkers(1);
}

function renderWorkers(workers) {
    const table = document.getElementById('workersTable');
    if (!workers.length) {
        table.innerHTML = emptyRow('No hay empleados para los filtros seleccionados.');
        return;
    }
    table.innerHTML = workers.map((worker) => {
        const person = worker.persona || {};
        return `
            <tr class="group transition-colors duration-150 hover:bg-orange-50/35">
                <td class="px-4 py-3.5 align-middle"><div class="font-semibold text-stone-900">${escapeHtml(fullName(person))}</div></td>
                <td class="px-4 py-3.5 align-middle"><div class="text-stone-700">${escapeHtml(person.numeroDocumento || '-')}</div><div class="mt-1 text-xs text-slate-500">${escapeHtml(person.tipoDocumentoNombre || 'Documento')}</div></td>
                <td class="px-4 py-3.5 align-middle text-slate-700">${escapeHtml(worker.cargoNombre || '-')}</td>
                <td class="px-4 py-3.5 align-middle text-slate-700">${formatDate(worker.fechaInicio)}</td>
                <td class="px-4 py-3.5 align-middle text-right font-mono font-medium text-stone-900">${formatCurrency(worker.salario)}</td>
                <td class="px-4 py-3.5 align-middle">${statusBadge(worker)}</td>
                <td class="w-12 px-2 py-3.5 align-middle text-right">${renderActions(worker)}</td>
            </tr>`;
    }).join('');
}

function renderActions(worker) {
    const id = worker.trabajadorId;
    if (worker.deletedAt) {
        return hasPermission('trabajadores.activar')
            ? `<button class="inline-flex h-8 w-8 items-center justify-center rounded-md text-emerald-600 transition hover:bg-emerald-50" type="button" data-action="activate" data-id="${id}" title="Activar"><i class="bi bi-check-circle"></i></button>`
            : '';
    }
    const actions = [];
    actions.push(`<button class="inline-flex h-8 w-8 items-center justify-center rounded-md text-slate-500 transition hover:bg-slate-100 hover:text-pan-600" type="button" data-action="view" data-id="${id}" title="Ver detalle"><i class="bi bi-eye"></i></button>`);
    if (hasPermission('trabajadores.editar')) actions.push(`<button class="inline-flex h-8 w-8 items-center justify-center rounded-md text-slate-500 transition hover:bg-slate-100 hover:text-pan-600" type="button" data-action="edit" data-id="${id}" title="Editar"><i class="bi bi-pencil"></i></button>`);
    if (hasPermission('trabajadores.desactivar')) actions.push(`<button class="inline-flex h-8 w-8 items-center justify-center rounded-md text-red-600 transition hover:bg-red-50" type="button" data-action="deactivate" data-id="${id}" title="Desactivar"><i class="bi bi-person-dash"></i></button>`);
    return `<div class="flex justify-end gap-1">${actions.join('')}</div>`;
}

async function handleTableClick(event) {
    const button = event.target.closest('[data-action]');
    if (!button) return;
    const { action, id } = button.dataset;
    if (action === 'view') await showDetail(id);
    if (action === 'edit') window.location.href = `editar.jsp?id=${encodeURIComponent(id)}`;
    if (action === 'deactivate') await deactivateWorker(id);
    if (action === 'activate') await activateWorker(id);
}

async function showDetail(id) {
    try {
        const worker = await apiGet(`/api/trabajadores/${id}`);
        const person = worker.persona || {};
        setText('detailName', fullName(person));
        setText('detailDocument', `${person.tipoDocumentoNombre || 'Documento'}: ${person.numeroDocumento || '-'}`);
        setText('detailPosition', worker.cargoNombre || '-');
        setText('detailPhone', person.telefono || '-');
        setText('detailEmail', person.email || '-');
        setText('detailStartDate', formatDate(worker.fechaInicio));
        setText('detailSalary', formatCurrency(worker.salario));
        setText('detailAddress', person.direccion || '-');
        const modal = document.getElementById('workerDetailModal');
        modal.classList.remove('hidden');
        modal.classList.add('flex');
    } catch (error) {
        toastError(error.message || 'No se pudo cargar el detalle del empleado.');
    }
}

function closeDetailModal() {
    const modal = document.getElementById('workerDetailModal');
    modal.classList.add('hidden');
    modal.classList.remove('flex');
}

async function deactivateWorker(id) {
    const confirmed = await confirmAction({
        title: 'Desactivar empleado',
        message: 'La relaci\u00f3n laboral quedar\u00e1 inactiva. Los datos personales y el historial se conservar\u00e1n.',
        confirmLabel: 'Desactivar',
        variant: 'danger'
    });
    if (!confirmed) return;
    try {
        await apiDelete(`/api/trabajadores/${id}`);
        toastSuccess('Empleado desactivado correctamente.');
        loadWorkers(currentPage);
    } catch (error) {
        toastError(error.message || 'No se pudo desactivar el empleado.');
    }
}

async function activateWorker(id) {
    const confirmed = await confirmAction({
        title: 'Activar empleado',
        message: 'El empleado volver\u00e1 a aparecer en los listados activos.',
        confirmLabel: 'Activar',
        variant: 'success'
    });
    if (!confirmed) return;
    try {
        await apiPut(`/api/trabajadores/${id}/activar`, {});
        toastSuccess('Empleado activado correctamente.');
        loadWorkers(currentPage);
    } catch (error) {
        toastError(error.message || 'No se pudo activar el empleado.');
    }
}

function fullName(person) {
    return `${person.nombre || ''} ${person.apellido || ''}`.trim() || 'Sin nombre';
}

function statusBadge(worker) {
    return worker.deletedAt
        ? '<span class="inline-flex rounded-full bg-red-50 px-2.5 py-1 text-xs font-medium text-red-700 ring-1 ring-red-200">Inactivo</span>'
        : '<span class="inline-flex rounded-full bg-emerald-50 px-2.5 py-1 text-xs font-medium text-emerald-700 ring-1 ring-emerald-200">Activo</span>';
}

function formatDate(value) {
    if (!value) return '-';
    const date = typeof value === 'string' ? new Date(`${value.slice(0, 10)}T00:00:00`) : value;
    return new Intl.DateTimeFormat('es-PE', { dateStyle: 'short' }).format(date);
}

function formatCurrency(value) {
    return new Intl.NumberFormat('es-PE', { style: 'currency', currency: 'PEN' }).format(Number(value || 0));
}

function setText(id, value) {
    document.getElementById(id).textContent = value;
}

function escapeHtml(value) {
    return String(value ?? '').replaceAll('&', '&amp;').replaceAll('<', '&lt;').replaceAll('>', '&gt;').replaceAll('"', '&quot;').replaceAll("'", '&#039;');
}

function loadingRow() {
    return '<tr><td colspan="7" class="px-4 py-10 text-center text-slate-500"><i class="bi bi-arrow-repeat animate-spin mr-2"></i>Cargando empleados...</td></tr>';
}

function emptyRow(message) {
    return `<tr><td colspan="7" class="px-4 py-10 text-center text-slate-500">${escapeHtml(message)}</td></tr>`;
}
