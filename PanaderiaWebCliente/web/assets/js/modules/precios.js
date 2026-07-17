import { apiDelete, apiGet, apiPost, apiPut } from '../core/api.js';
import { confirmAction } from '../core/confirm-dialog.js';
import { hasPermission } from '../core/permissions.js';
import { setupProductPrices } from '../core/product-prices.js';
import { toastError, toastSuccess } from '../core/toast.js';

let products = [];
let priceTypes = [];
let priceManager;
let selectedProduct;

document.addEventListener('DOMContentLoaded', async () => {
    bindEvents();
    try {
        priceTypes = await apiGet('/api/catalogos/nombres-precio');
        loadProducts();
    } catch (error) {
        toastError(error.message || 'No se pudieron cargar los tipos de precio.');
    }
});

function bindEvents() {
    document.getElementById('reloadButton').addEventListener('click', loadProducts);
    document.getElementById('searchInput').addEventListener('keydown', (event) => {
        if (event.key === 'Enter') loadProducts();
    });
    document.getElementById('pricesTable').addEventListener('click', (event) => {
        const button = event.target.closest('[data-product-id]');
        if (button) openPriceModal(Number(button.dataset.productId));
    });
    document.getElementById('closePriceModalButton').addEventListener('click', closePriceModal);
    document.getElementById('cancelPriceButton').addEventListener('click', closePriceModal);
    document.getElementById('priceModal').addEventListener('click', (event) => {
        if (event.target.id === 'priceModal') closePriceModal();
    });
    document.getElementById('savePricesButton').addEventListener('click', savePrices);
}

async function loadProducts() {
    const table = document.getElementById('pricesTable');
    table.innerHTML = loadingRow();
    try {
        const params = new URLSearchParams({ conPrecios: 'true' });
        const text = document.getElementById('searchInput').value.trim();
        if (text) params.set('texto', text);
        products = await apiGet(`/api/productos?${params.toString()}`);
        renderProducts();
    } catch (error) {
        table.innerHTML = emptyRow('No se pudieron cargar los productos.');
        toastError(error.message || 'No se pudieron cargar los productos.');
    }
}

function renderProducts() {
    const table = document.getElementById('pricesTable');
    if (!products.length) {
        table.innerHTML = emptyRow('No hay productos para mostrar.');
        return;
    }
    table.innerHTML = products.map((product) => {
        const prices = product.precios || [];
        return `<tr class="group transition-colors duration-150 hover:bg-orange-50/35">
            <td class="px-4 py-3.5"><div class="font-semibold text-stone-900">${escapeHtml(product.nombre)}</div><div class="mt-1 text-xs text-slate-500">${prices.length} tipo${prices.length === 1 ? '' : 's'} configurado${prices.length === 1 ? '' : 's'}</div></td>
            <td class="px-4 py-3.5 text-slate-700">${escapeHtml(product.categoriaNombre || '-')}</td>
            <td class="px-4 py-3.5">${prices.length ? prices.map((price) => `<span class="mr-1 inline-flex rounded-full bg-slate-100 px-2 py-1 text-xs text-slate-700">${escapeHtml(price.nombrePrecio)}</span>`).join('') : '<span class="text-slate-400">Sin precios</span>'}</td>
            <td class="px-4 py-3.5 font-mono text-stone-900">${prices.length ? prices.map((price) => `S/ ${Number(price.precio).toFixed(2)}`).join(' / ') : '-'}</td>
            <td class="w-12 px-2 py-3.5 text-right"><button class="inline-flex h-8 w-8 items-center justify-center rounded-md text-slate-500 transition hover:bg-slate-100 hover:text-pan-600" type="button" data-product-id="${product.productoId}" title="Gestionar precios"><i class="bi bi-pencil-square"></i></button></td>
        </tr>`;
    }).join('');
}

function openPriceModal(productId) {
    selectedProduct = products.find((product) => Number(product.productoId) === productId);
    if (!selectedProduct) return;
    document.getElementById('priceModalTitle').textContent = selectedProduct.nombre;
    document.getElementById('priceModalMeta').textContent = selectedProduct.categoriaNombre || 'Producto';
    const canManage = hasPermission('precios.crear') || hasPermission('precios.editar') || hasPermission('precios.eliminar');
    document.getElementById('savePricesButton').classList.toggle('hidden', !canManage);
    if (!priceManager) {
        priceManager = setupProductPrices({
            containerId: 'priceRows',
            addButtonId: 'addPriceButton',
            priceTypes,
            onError: toastError,
            canCreate: hasPermission('precios.crear'),
            canEdit: hasPermission('precios.editar'),
            canDelete: hasPermission('precios.eliminar'),
            onRemove: (price) => price.precioId ? confirmAction({
                title: 'Desactivar precio',
                message: 'Al guardar, el precio dejará de estar disponible para este producto.',
                confirmLabel: 'Desactivar',
                variant: 'danger'
            }) : true
        });
    }
    priceManager.setRows(selectedProduct.precios || []);
    document.getElementById('priceModal').classList.replace('hidden', 'flex');
}

async function savePrices() {
    if (!selectedProduct || !priceManager) return;
    const button = document.getElementById('savePricesButton');
    button.disabled = true;
    try {
        const newPrices = priceManager.getNewRows();
        const updatedPrices = priceManager.getUpdatedRows();
        const deletedIds = priceManager.getDeletedPriceIds();
        const productId = selectedProduct.productoId;
        for (const priceId of deletedIds) {
            await apiDelete(`/api/productos/${productId}/precios/${priceId}`);
        }
        for (const price of updatedPrices) {
            const body = { nombreId: price.nombreId, precio: price.precio };
            await apiPut(`/api/productos/${productId}/precios/${price.precioId}`, body);
        }
        for (const price of newPrices) {
            await apiPost(`/api/productos/${productId}/precios`, {
                nombreId: price.nombreId,
                precio: price.precio
            });
        }
        toastSuccess('Precios actualizados correctamente.');
        closePriceModal();
        await loadProducts();
    } catch (error) {
        toastError(error.message || 'No se pudieron guardar los precios.');
    } finally {
        button.disabled = false;
    }
}

function closePriceModal() {
    document.getElementById('priceModal').classList.replace('flex', 'hidden');
}

function loadingRow() {
    return '<tr><td colspan="5" class="px-4 py-10 text-center text-slate-500"><i class="bi bi-arrow-repeat animate-spin mr-2"></i>Cargando productos...</td></tr>';
}

function emptyRow(message) {
    return `<tr><td colspan="5" class="px-4 py-10 text-center text-slate-500">${escapeHtml(message)}</td></tr>`;
}

function escapeHtml(value) {
    return String(value ?? '').replaceAll('&', '&amp;').replaceAll('<', '&lt;').replaceAll('>', '&gt;').replaceAll('"', '&quot;').replaceAll("'", '&#039;');
}
