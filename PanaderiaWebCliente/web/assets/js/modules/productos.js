import { ApiError, apiGet, apiPut, apiDelete } from '../core/api.js';
import { confirmAction } from '../core/confirm-dialog.js';
import { hasPermission } from '../core/permissions.js';
import { renderPagination } from '../core/pagination.js';
import { nextSort, updateSortHeaders } from '../core/sortable-table.js';
import { toastError } from '../core/toast.js';

let currentPage = 1;
let currentSort = 'productoId';
let currentDir = 'desc';
const pageSize = 10;

document.addEventListener('DOMContentLoaded', async () => {
    await loadCategoriesFilter();
    bindFilters();
    loadProducts();

    document.getElementById('closeProductModal').addEventListener('click', closeProductModal);
    document.getElementById('closeProductButton').addEventListener('click', closeProductModal);
});

function bindFilters() {
    document.getElementById('reloadButton').addEventListener('click', () => loadProducts(1));
    document.getElementById('resetFiltersButton').addEventListener('click', resetFilters);
    document.getElementById('categoryFilter').addEventListener('change', () => loadProducts(1));
    document.getElementById('statusFilter').addEventListener('change', () => loadProducts(1));
    document.getElementById('lowStockFilter').addEventListener('change', () => loadProducts(1));
    document.querySelectorAll('[data-sort-field]').forEach((button) => {
        button.addEventListener('click', () => {
            const next = nextSort(currentSort, currentDir, button.dataset.sortField);
            currentSort = next.sort;
            currentDir = next.dir;
            loadProducts(1);
        });
    });
    document.getElementById('searchInput').addEventListener('keydown', (event) => {
        if (event.key === 'Enter') {
            loadProducts(1);
        }
    });
}

function resetFilters() {
    document.getElementById('searchInput').value = '';
    document.getElementById('categoryFilter').value = '';
    document.getElementById('statusFilter').value = 'activos';
    document.getElementById('lowStockFilter').checked = false;
    currentSort = 'productoId';
    currentDir = 'desc';
    loadProducts(1);
}

async function loadCategoriesFilter() {
    const select = document.getElementById('categoryFilter');
    select.innerHTML = '<option value="">Todas las categorías</option>';
    try {
        const categories = await apiGet('/api/catalogos/categorias');
        categories.forEach((category) => {
            select.innerHTML += `<option value="${category.categoriaId}">${escapeHtml(category.nombre)}</option>`;
        });
    } catch (error) {
        toastError('No se pudieron cargar las categorías para filtrar.');
    }
}

async function loadProducts(page = currentPage) {
    const table = document.getElementById('productsTable');
    table.innerHTML = loadingRow();
    currentPage = page;

    try {
        const params = new URLSearchParams();
        const text = document.getElementById('searchInput').value.trim();
        const categoryId = document.getElementById('categoryFilter').value;
        const estado = document.getElementById('statusFilter').value;

        params.set('page', currentPage);
        params.set('size', pageSize);
        params.set('sort', currentSort);
        params.set('dir', currentDir);
        params.set('estado', estado);
        if (text) params.set('texto', text);
        if (categoryId) params.set('categoriaId', categoryId);
        if (document.getElementById('lowStockFilter').checked) params.set('stockBajo', 'true');

        const pageData = await apiGet(`/api/productos?${params.toString()}`);
        renderProducts(pageData.items || []);
        updateSortHeaders(document, currentSort, currentDir);
        renderPagination({
            container: document.getElementById('productsPagination'),
            pageData,
            onPageChange: loadProducts
        });
    } catch (error) {
        table.innerHTML = '';
        const textMessage = error instanceof ApiError && error.status === 403
            ? 'No tienes permiso productos.listar para ver este módulo.'
            : error.message || 'No se pudieron cargar los productos.';
        toastError(textMessage);
    }
}

function renderProducts(products) {
    const table = document.getElementById('productsTable');
    if (products.length === 0) {
        table.innerHTML = '<tr><td colspan="6" class="px-4 py-8 text-center text-stone-500">No hay productos para mostrar.</td></tr>';
        return;
    }

    table.innerHTML = products.map((product) => `
        <tr class="group transition-colors duration-150 hover:bg-orange-50/35">
            <td class="px-4 py-3.5 align-middle">
                <div class="font-semibold text-stone-900">${escapeHtml(product.nombre)}</div>
                <div class="text-xs text-stone-500">${escapeHtml(product.descripcion || 'Sin descripción')}</div>
            </td>
            <td class="px-4 py-3.5 align-middle text-stone-600">${escapeHtml(product.categoriaNombre || '-')}</td>
            <td class="px-4 py-3.5 align-middle text-stone-600">${escapeHtml(product.unidadMedidaAbreviatura || product.unidadMedidaNombre || '-')}</td>
            <td class="px-4 py-3.5 align-middle text-right">
                <span class="badge ${Number(product.stock) <= 5 ? 'bg-red-50 text-red-700' : ''}">${product.stock ?? 0}</span>
            </td>
            <td class="px-4 py-3.5 align-middle">${renderStatus(product)}</td>
            <td class="w-12 px-2 py-3.5 align-middle text-right">${renderActions(product)}</td>
        </tr>
    `).join('');
    bindEvents();
}

function renderActions(product) {
    const actions = [];
    if (isInactive(product)) {
        if (hasPermission('productos.activar')) actions.push(`<button class="btn-activate inline-flex h-8 w-8 items-center justify-center rounded-md text-emerald-600 transition hover:bg-emerald-50" data-id="${product.productoId}" type="button" title="Activar"><i class="bi bi-check-circle"></i></button>`);
        return `<div class="flex justify-end gap-2">${actions.join('')}</div>`;
    }
    if (hasPermission('productos.ver')) actions.push(`<button class="btn-view inline-flex h-8 w-8 items-center justify-center rounded-md text-slate-500 transition hover:bg-slate-100 hover:text-pan-600" data-id="${product.productoId}" type="button" title="Ver"><i class="bi bi-eye"></i></button>`);
    if (hasPermission('productos.editar')) actions.push(`<button class="btn-edit inline-flex h-8 w-8 items-center justify-center rounded-md text-slate-500 transition hover:bg-slate-100 hover:text-pan-600" data-id="${product.productoId}" type="button" title="Editar"><i class="bi bi-pencil"></i></button>`);
    if (hasPermission('productos.eliminar')) actions.push(`<button class="btn-delete inline-flex h-8 w-8 items-center justify-center rounded-md text-red-600 transition hover:bg-red-50" data-id="${product.productoId}" type="button" title="Desactivar"><i class="bi bi-ban"></i></button>`);
    return `<div class="flex justify-end gap-2">${actions.join('')}</div>`;
}

function bindEvents() {
    document.querySelectorAll('.btn-view').forEach((button) => button.addEventListener('click', () => viewProduct(button.dataset.id)));
    document.querySelectorAll('.btn-edit').forEach((button) => button.addEventListener('click', () => { window.location.href = `editar.jsp?id=${button.dataset.id}`; }));
    document.querySelectorAll('.btn-delete').forEach((button) => button.addEventListener('click', () => deleteProduct(button.dataset.id)));
    document.querySelectorAll('.btn-activate').forEach((button) => button.addEventListener('click', () => activateProduct(button.dataset.id)));
}

async function viewProduct(id) {
    try {
        const product = await apiGet(`/api/productos/${id}`);
        document.getElementById('modalNombre').textContent = product.nombre || '';
        document.getElementById('modalCategoria').textContent = product.categoriaNombre || '';
        document.getElementById('modalUnidad').textContent = product.unidadMedidaNombre || '';
        document.getElementById('modalStock').textContent = product.stock ?? 0;
        document.getElementById('modalDescripcion').textContent = product.descripcion || '';
        document.getElementById('modalPrecios').innerHTML = renderPrices(product.precios || []);
        openProductModal();
    } catch (error) {
        toastError(error.message);
    }
}

async function deleteProduct(id) {
    const confirmed = await confirmAction({
        title: 'Desactivar producto',
        message: 'El producto dejará de aparecer en los listados activos. Podrá activarlo después.',
        confirmLabel: 'Desactivar',
        variant: 'danger'
    });
    if (!confirmed) return;
    try {
        await apiDelete(`/api/productos/${id}`);
        loadProducts(currentPage);
    } catch (error) {
        toastError(error.message);
    }
}

async function activateProduct(id) {
    const confirmed = await confirmAction({
        title: 'Activar producto',
        message: 'El producto volverá a estar disponible en los listados activos.',
        confirmLabel: 'Activar',
        variant: 'success'
    });
    if (!confirmed) return;
    try {
        await apiPut(`/api/productos/${id}/activar`, {});
        loadProducts(currentPage);
    } catch (error) {
        toastError(error.message);
    }
}

function renderStatus(product) {
    if (isInactive(product)) {
        return '<span class="inline-flex items-center rounded-full bg-red-50 px-2.5 py-1 text-xs font-medium text-red-700 ring-1 ring-red-200">Inactivo</span>';
    }
    return '<span class="inline-flex items-center rounded-full bg-emerald-50 px-2.5 py-1 text-xs font-medium text-emerald-700 ring-1 ring-emerald-200">Activo</span>';
}

function isInactive(product) {
    return Boolean(product.deletedAt);
}

function renderPrices(prices) {
    if (!Array.isArray(prices) || prices.length === 0) return '<span class="text-stone-500">Sin precios registrados.</span>';
    return prices.map((price) => `
        <div class="flex items-center justify-between border-b border-stone-100 py-1 last:border-0">
            <span>${escapeHtml(price.nombrePrecio || 'Precio')}</span>
            <strong>S/ ${Number(price.precio || 0).toFixed(2)}</strong>
        </div>
    `).join('');
}

function openProductModal() {
    const modal = document.getElementById('productModal');
    modal.classList.remove('hidden');
    modal.classList.add('flex');
}

function closeProductModal() {
    const modal = document.getElementById('productModal');
    modal.classList.remove('flex');
    modal.classList.add('hidden');
}

function loadingRow() {
    return '<tr><td colspan="6" class="px-4 py-8 text-center text-stone-500"><i class="bi bi-arrow-repeat animate-spin mr-2"></i>Cargando productos...</td></tr>';
}

function escapeHtml(value) {
    return String(value ?? '').replaceAll('&', '&amp;').replaceAll('<', '&lt;').replaceAll('>', '&gt;').replaceAll('"', '&quot;').replaceAll("'", '&#039;');
}
