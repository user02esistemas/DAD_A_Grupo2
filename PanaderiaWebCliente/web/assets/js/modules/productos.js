import { ApiError, apiGet } from '../core/api.js';
import { hasPermission } from '../core/permissions.js';
import { toastError } from '../core/toast.js';

document.addEventListener('DOMContentLoaded', () => {
    const searchInput = document.getElementById('searchInput');
    const reloadButton = document.getElementById('reloadButton');

    loadProducts();

    reloadButton.addEventListener('click', () => loadProducts(searchInput.value));
    searchInput.addEventListener('keydown', (event) => {
        if (event.key === 'Enter') {
            loadProducts(searchInput.value);
        }
    });
});

async function loadProducts(text = '') {
    const table = document.getElementById('productsTable');
    table.innerHTML = loadingRow();

    try {
        const query = text ? `?texto=${encodeURIComponent(text)}` : '';
        const products = await apiGet(`/api/productos${query}`);
        renderProducts(products || []);
    } catch (error) {
        table.innerHTML = '';
        const textMessage = error instanceof ApiError && error.status === 403
            ? 'No tienes permiso productos.listar para ver este m\u00f3dulo.'
            : error.message || 'No se pudieron cargar los productos.';
        toastError(textMessage);
    }
}

function renderProducts(products) {
    const table = document.getElementById('productsTable');

    if (products.length === 0) {
        table.innerHTML = '<tr><td colspan="5" class="px-4 py-8 text-center text-stone-500">No hay productos para mostrar.</td></tr>';
        return;
    }

    table.innerHTML = products.map((product) => `
        <tr class="transition hover:bg-stone-50">
            <td class="px-4 py-4">
                <div class="font-black text-stone-900">${escapeHtml(product.nombre)}</div>
                <div class="text-xs text-stone-500">${escapeHtml(product.descripcion || 'Sin descripci\u00f3n')}</div>
            </td>
            <td class="px-4 py-4 text-stone-600">${escapeHtml(product.categoriaNombre || '-')}</td>
            <td class="px-4 py-4 text-stone-600">${escapeHtml(product.unidadMedidaAbreviatura || product.unidadMedidaNombre || '-')}</td>
            <td class="px-4 py-4 text-right">
                <span class="badge ${Number(product.stock) <= 5 ? 'bg-red-50 text-red-700' : ''}">${product.stock ?? 0}</span>
            </td>
            <td class="px-4 py-4 text-right">
                ${renderActions(product)}
            </td>
        </tr>
    `).join('');
}

function renderActions(product) {
    const actions = [];

    if (hasPermission('productos.ver')) {
        actions.push(`<button class="rounded-xl border border-stone-200 px-3 py-2 text-stone-700" type="button" title="Ver producto ${product.productoId}"><i class="bi bi-eye"></i></button>`);
    }
    if (hasPermission('productos.editar')) {
        actions.push('<button class="rounded-xl border border-stone-200 px-3 py-2 text-stone-700" type="button" title="Editar"><i class="bi bi-pencil"></i></button>');
    }
    if (hasPermission('productos.eliminar')) {
        actions.push('<button class="rounded-xl border border-red-200 px-3 py-2 text-red-700" type="button" title="Eliminar"><i class="bi bi-trash"></i></button>');
    }

    return `<div class="flex justify-end gap-2">${actions.join('') || '<span class="text-xs text-stone-400">Sin acciones</span>'}</div>`;
}

function loadingRow() {
    return '<tr><td colspan="5" class="px-4 py-8 text-center text-stone-500"><i class="bi bi-arrow-repeat animate-spin mr-2"></i>Cargando productos...</td></tr>';
}

function escapeHtml(value) {
    return String(value ?? '')
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#039;');
}
