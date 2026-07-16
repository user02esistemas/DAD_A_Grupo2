import { ApiError, apiGet, apiDelete } from '../core/api.js';
import { hasPermission } from '../core/permissions.js';
import { toastError } from '../core/toast.js';

document.addEventListener('DOMContentLoaded', () => {

    const searchInput = document.getElementById('searchInput');
    const reloadButton = document.getElementById('reloadButton');

    loadProducts();

    reloadButton.addEventListener('click', () => {
        loadProducts(searchInput.value);
    });

    searchInput.addEventListener('keydown', (event) => {
        if (event.key === 'Enter') {
            loadProducts(searchInput.value);
        }
    });

    document.getElementById('closeProductModal')
        .addEventListener('click', closeProductModal);

    document.getElementById('closeProductButton')
        .addEventListener('click', closeProductModal);

});

async function loadProducts(text = '') {

    const table = document.getElementById('productsTable');

    table.innerHTML = loadingRow();

    try {

        const query = text
            ? `?texto=${encodeURIComponent(text)}`
            : '';

        const products = await apiGet(`/api/productos${query}`);

        renderProducts(products || []);

    } catch (error) {

        table.innerHTML = '';

        const textMessage =
            error instanceof ApiError && error.status === 403
                ? 'No tienes permiso productos.listar para ver este módulo.'
                : error.message || 'No se pudieron cargar los productos.';

        toastError(textMessage);

    }

}

function renderProducts(products) {

    const table = document.getElementById('productsTable');

    if (products.length === 0) {

        table.innerHTML =
            '<tr><td colspan="5" class="px-4 py-8 text-center text-stone-500">No hay productos para mostrar.</td></tr>';

        return;

    }

    table.innerHTML = products.map((product) => `

        <tr class="transition hover:bg-stone-50">

            <td class="px-4 py-4">

                <div class="font-black text-stone-900">
                    ${escapeHtml(product.nombre)}
                </div>

                <div class="text-xs text-stone-500">
                    ${escapeHtml(product.descripcion || 'Sin descripción')}
                </div>

            </td>

            <td class="px-4 py-4 text-stone-600">
                ${escapeHtml(product.categoriaNombre || '-')}
            </td>

            <td class="px-4 py-4 text-stone-600">
                ${escapeHtml(product.unidadMedidaAbreviatura || product.unidadMedidaNombre || '-')}
            </td>

            <td class="px-4 py-4 text-right">

                <span class="badge ${Number(product.stock) <= 5 ? 'bg-red-50 text-red-700' : ''}">
                    ${product.stock ?? 0}
                </span>

            </td>

            <td class="px-4 py-4 text-right">

                ${renderActions(product)}

            </td>

        </tr>

    `).join('');

    bindEvents();

}

function renderActions(product) {

    const actions = [];

    if (hasPermission('productos.ver')) {

        actions.push(`
            <button
                class="btn-view rounded-xl border border-stone-200 px-3 py-2 text-stone-700"
                data-id="${product.productoId}"
                type="button"
                title="Ver">

                <i class="bi bi-eye"></i>

            </button>
        `);

    }

    if (hasPermission('productos.editar')) {

        actions.push(`
            <button
                class="btn-edit rounded-xl border border-stone-200 px-3 py-2 text-stone-700"
                data-id="${product.productoId}"
                type="button"
                title="Editar">

                <i class="bi bi-pencil"></i>

            </button>
        `);

    }

    if (hasPermission('productos.eliminar')) {

        actions.push(`
            <button
                class="btn-delete rounded-xl border border-red-200 px-3 py-2 text-red-700"
                data-id="${product.productoId}"
                type="button"
                title="Eliminar">

                <i class="bi bi-trash"></i>

            </button>
        `);

    }

    return `
        <div class="flex justify-end gap-2">
            ${actions.join('')}
        </div>
    `;

}

function bindEvents() {

    document.querySelectorAll('.btn-view').forEach((button) => {

        button.addEventListener('click', () => {

            viewProduct(button.dataset.id);

        });

    });

    document.querySelectorAll('.btn-edit').forEach((button) => {

        button.addEventListener('click', () => {

            window.location.href =
                `editar.jsp?id=${button.dataset.id}`;

        });

    });

    document.querySelectorAll('.btn-delete').forEach((button) => {

        button.addEventListener('click', () => {

            deleteProduct(button.dataset.id);

        });

    });

}

async function viewProduct(id) {

    try {

        const product = await apiGet(`/api/productos/${id}`);

        document.getElementById('modalNombre').textContent =
            product.nombre || '';

        document.getElementById('modalCategoria').textContent =
            product.categoriaNombre || '';

        document.getElementById('modalUnidad').textContent =
            product.unidadMedidaNombre || '';

        document.getElementById('modalStock').textContent =
            product.stock ?? 0;

        document.getElementById('modalDescripcion').textContent =
            product.descripcion || '';

        document.getElementById('modalPrecios').innerHTML =
            renderPrices(product.precios || []);

        openProductModal();

    } catch (error) {

        toastError(error.message);

    }

}

async function deleteProduct(id) {

    const ok = confirm('¿Desea eliminar este producto?');

    if (!ok) {
        return;
    }

    try {

        await apiDelete(`/api/productos/${id}`);

        loadProducts();

    } catch (error) {

        toastError(error.message);

    }

}

function renderPrices(prices) {

    if (!Array.isArray(prices) || prices.length === 0) {
        return '<span class="text-stone-500">Sin precios registrados.</span>';
    }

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
