import { apiGet, apiPost, apiPut } from '../core/api.js';
import { toastError, toastSuccess, toastWarning } from '../core/toast.js';

let products = [];
let selectedIds = new Set();
let editingId = null;

document.addEventListener('DOMContentLoaded', async () => {
    document.getElementById('bundleForm').addEventListener('submit', saveBundle);
    document.getElementById('productSearchInput').addEventListener('input', renderProducts);
    try {
        products = await apiGet('/api/surtidos/productos-disponibles');
        if (document.getElementById('bundleForm').dataset.mode === 'edit') {
            editingId = getId();
            await loadBundle();
        }
        renderProducts();
    } catch (error) { toastError(error.message || 'No se pudieron cargar los productos disponibles.'); }
});

async function loadBundle() {
    const bundle = await apiGet(`/api/surtidos/${editingId}`);
    document.getElementById('nombre').value = bundle.nombre || '';
    selectedIds = new Set((bundle.productoIds || []).map(Number));
}

function renderProducts() {
    const text = document.getElementById('productSearchInput').value.trim().toLowerCase();
    const container = document.getElementById('availableProductsList');
    const visible = products.filter((product) => !text || `${product.nombre} ${product.categoriaNombre || ''}`.toLowerCase().includes(text));
    container.innerHTML = visible.length ? visible.map((product) => `<label class="flex cursor-pointer items-center gap-3 rounded-md border border-slate-200 bg-white p-3 transition hover:border-pan-500/30 hover:bg-orange-50/30"><input type="checkbox" data-product-id="${product.productoId}" ${selectedIds.has(Number(product.productoId)) ? 'checked' : ''} class="h-4 w-4 rounded border-slate-300 text-pan-600 focus:ring-pan-500"><span class="min-w-0 flex-1"><span class="block truncate text-sm font-medium text-stone-900">${escapeHtml(product.nombre)}</span><span class="mt-0.5 block text-xs text-slate-500">Stock: ${product.stock || 0} | ${escapeHtml(product.categoriaNombre || '-')}</span></span></label>`).join('') : '<p class="col-span-full py-6 text-center text-sm text-slate-500">No hay productos que coincidan.</p>';
    container.querySelectorAll('[data-product-id]').forEach((input) => input.addEventListener('change', () => { const id = Number(input.dataset.productId); if (input.checked) selectedIds.add(id); else selectedIds.delete(id); updateCount(); }));
    updateCount();
}

function updateCount() { document.getElementById('selectedProductsCount').textContent = `${selectedIds.size} seleccionado${selectedIds.size === 1 ? '' : 's'}`; }

async function saveBundle(event) {
    event.preventDefault();
    const nombre = document.getElementById('nombre').value.trim();
    if (!nombre || selectedIds.size === 0) { toastWarning('Ingrese un nombre y seleccione al menos un producto.'); return; }
    const button = document.getElementById('saveBundleButton'); button.disabled = true;
    try {
        const body = { nombre, productoIds: Array.from(selectedIds) };
        if (editingId) { await apiPut(`/api/surtidos/${editingId}`, body); toastSuccess('Surtido actualizado correctamente.'); } else { await apiPost('/api/surtidos', body); toastSuccess('Surtido creado correctamente.'); }
        window.location.href = 'index.jsp';
    } catch (error) { toastError(error.message || 'No se pudo guardar el surtido.'); } finally { button.disabled = false; }
}

function getId() { const id = Number(new URLSearchParams(window.location.search).get('id')); if (!Number.isInteger(id) || id <= 0) throw new Error('El identificador del surtido no es valido.'); return id; }
function escapeHtml(value) { return String(value ?? '').replaceAll('&', '&amp;').replaceAll('<', '&lt;').replaceAll('>', '&gt;').replaceAll('"', '&quot;').replaceAll("'", '&#039;'); }
