import { ApiError, apiGet, apiPut, apiDelete } from '../core/api.js';
import { confirmAction } from '../core/confirm-dialog.js';
import { hasPermission } from '../core/permissions.js';
import { renderPagination } from '../core/pagination.js';
import { nextSort, updateSortHeaders } from '../core/sortable-table.js';
import { toastError } from '../core/toast.js';

let currentPage = 1;
let currentSort = 'categoriaId';
let currentDir = 'desc';
const pageSize = 10;

document.addEventListener('DOMContentLoaded', () => {
    document.getElementById('reloadButton').addEventListener('click', () => loadCategories(1));
    document.getElementById('resetFiltersButton').addEventListener('click', resetFilters);
    document.getElementById('statusFilter').addEventListener('change', () => loadCategories(1));
    document.querySelectorAll('[data-sort-field]').forEach((button) => {
        button.addEventListener('click', () => {
            const next = nextSort(currentSort, currentDir, button.dataset.sortField);
            currentSort = next.sort;
            currentDir = next.dir;
            loadCategories(1);
        });
    });
    document.getElementById('searchInput').addEventListener('keydown', (event) => {
        if (event.key === 'Enter') loadCategories(1);
    });
    document.getElementById('closeCategoryModal').addEventListener('click', closeCategoryModal);
    document.getElementById('closeCategoryButton').addEventListener('click', closeCategoryModal);
    loadCategories();
});

function resetFilters() {
    document.getElementById('searchInput').value = '';
    document.getElementById('statusFilter').value = 'activos';
    currentSort = 'categoriaId';
    currentDir = 'desc';
    loadCategories(1);
}

async function loadCategories(page = currentPage) {
    const table = document.getElementById('categoriesTable');
    table.innerHTML = loadingRow();
    currentPage = page;

    try {
        const text = document.getElementById('searchInput').value.trim();
        const estado = document.getElementById('statusFilter').value;
        const params = new URLSearchParams({ page: currentPage, size: pageSize, sort: currentSort, dir: currentDir, estado });
        if (text) params.set('texto', text);

        const pageData = await apiGet(`/api/catalogos/categorias?${params.toString()}`);
        renderCategories(pageData.items || []);
        updateSortHeaders(document, currentSort, currentDir);
        renderPagination({
            container: document.getElementById('categoriesPagination'),
            pageData,
            onPageChange: loadCategories
        });
    } catch (error) {
        table.innerHTML = '';
        const message = error instanceof ApiError && error.status === 403
            ? 'No tienes permiso categorias.listar para ver este módulo.'
            : error.message || 'No se pudieron cargar las categorías.';
        toastError(message);
    }
}

function renderCategories(categories) {
    const table = document.getElementById('categoriesTable');
    if (categories.length === 0) {
        table.innerHTML = '<tr><td colspan="4" class="px-4 py-8 text-center text-stone-500">No hay categorías para mostrar.</td></tr>';
        return;
    }
    table.innerHTML = categories.map(category => `
        <tr class="group transition-colors duration-150 hover:bg-orange-50/35">
            <td class="px-4 py-3.5 align-middle"><div class="font-semibold text-stone-900">${escapeHtml(category.nombre)}</div></td>
            <td class="px-4 py-3.5 align-middle text-stone-600">${escapeHtml(category.descripcion || 'Sin descripción')}</td>
            <td class="px-4 py-3.5 align-middle">${renderStatus(category)}</td>
            <td class="px-4 py-3.5 align-middle text-right">${renderActions(category)}</td>
        </tr>
    `).join('');
    bindEvents();
}

function renderActions(category) {
    const actions = [];
    if (isInactive(category)) {
        if (hasPermission('categorias.activar')) actions.push(`<button class="btn-activate inline-flex h-8 w-8 items-center justify-center rounded-md text-emerald-600 transition hover:bg-emerald-50" data-id="${category.categoriaId}" type="button" title="Activar"><i class="bi bi-check-circle"></i></button>`);
        return `<div class="flex justify-end gap-2">${actions.join('')}</div>`;
    }
    if (hasPermission('categorias.ver')) actions.push(`<button class="btn-view inline-flex h-8 w-8 items-center justify-center rounded-md text-slate-500 transition hover:bg-slate-100 hover:text-pan-600" data-id="${category.categoriaId}" type="button" title="Ver"><i class="bi bi-eye"></i></button>`);
    if (hasPermission('categorias.editar')) actions.push(`<button class="btn-edit inline-flex h-8 w-8 items-center justify-center rounded-md text-slate-500 transition hover:bg-slate-100 hover:text-pan-600" data-id="${category.categoriaId}" type="button" title="Editar"><i class="bi bi-pencil"></i></button>`);
    if (hasPermission('categorias.eliminar')) actions.push(`<button class="btn-delete inline-flex h-8 w-8 items-center justify-center rounded-md text-red-600 transition hover:bg-red-50" data-id="${category.categoriaId}" type="button" title="Desactivar"><i class="bi bi-ban"></i></button>`);
    return `<div class="flex justify-end gap-2">${actions.join('')}</div>`;
}

function bindEvents() {
    document.querySelectorAll('.btn-view').forEach(button => button.addEventListener('click', () => viewCategory(button.dataset.id)));
    document.querySelectorAll('.btn-edit').forEach(button => button.addEventListener('click', () => { window.location.href = `editar.jsp?id=${button.dataset.id}`; }));
    document.querySelectorAll('.btn-delete').forEach(button => button.addEventListener('click', () => deleteCategory(button.dataset.id)));
    document.querySelectorAll('.btn-activate').forEach(button => button.addEventListener('click', () => activateCategory(button.dataset.id)));
}

async function viewCategory(id) {
    try {
        const category = await apiGet(`/api/catalogos/categorias/${id}`);
        document.getElementById('modalNombre').textContent = category.nombre || '';
        document.getElementById('modalDescripcion').textContent = category.descripcion || '';
        openCategoryModal();
    } catch (error) {
        toastError(error.message);
    }
}

async function deleteCategory(id) {
    const confirmed = await confirmAction({
        title: 'Desactivar categoría',
        message: 'La categoría dejará de aparecer en los listados activos. Podrá activarla después.',
        confirmLabel: 'Desactivar',
        variant: 'danger'
    });
    if (!confirmed) return;
    try {
        await apiDelete(`/api/catalogos/categorias/${id}`);
        loadCategories(currentPage);
    } catch (error) {
        toastError(error.message);
    }
}

async function activateCategory(id) {
    const confirmed = await confirmAction({
        title: 'Activar categoría',
        message: 'La categoría volverá a estar disponible en los listados activos.',
        confirmLabel: 'Activar',
        variant: 'success'
    });
    if (!confirmed) return;
    try {
        await apiPut(`/api/catalogos/categorias/${id}/activar`, {});
        loadCategories(currentPage);
    } catch (error) {
        toastError(error.message);
    }
}

function renderStatus(category) {
    if (isInactive(category)) {
        return '<span class="inline-flex items-center rounded-full bg-red-50 px-2.5 py-1 text-xs font-medium text-red-700 ring-1 ring-red-200">Inactiva</span>';
    }
    return '<span class="inline-flex items-center rounded-full bg-emerald-50 px-2.5 py-1 text-xs font-medium text-emerald-700 ring-1 ring-emerald-200">Activa</span>';
}

function isInactive(category) {
    return Boolean(category.deletedAt);
}

function openCategoryModal() {
    const modal = document.getElementById('categoryModal');
    modal.classList.remove('hidden');
    modal.classList.add('flex');
}

function closeCategoryModal() {
    const modal = document.getElementById('categoryModal');
    modal.classList.remove('flex');
    modal.classList.add('hidden');
}

function loadingRow() {
    return '<tr><td colspan="4" class="px-4 py-8 text-center text-stone-500"><i class="bi bi-arrow-repeat animate-spin mr-2"></i>Cargando categorías...</td></tr>';
}

function escapeHtml(value) {
    return String(value ?? '').replaceAll('&', '&amp;').replaceAll('<', '&lt;').replaceAll('>', '&gt;').replaceAll('"', '&quot;').replaceAll("'", '&#039;');
}
