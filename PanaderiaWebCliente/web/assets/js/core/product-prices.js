export function setupProductPrices({ containerId, addButtonId, priceTypes, onError }) {
    const container = document.getElementById(containerId);
    const addButton = document.getElementById(addButtonId);
    let rows = [];
    let deletedPriceIds = [];

    addButton.addEventListener('click', () => {
        if (availableTypes().length === 0) {
            onError('No hay más tipos de precio disponibles para agregar.');
            return;
        }
        rows.push({ precioId: null, nombreId: '', precio: '' });
        render();
    });

    function setRows(prices) {
        rows = (prices || []).map((price) => ({
            precioId: price.precioId || null,
            nombreId: String(price.nombreId || ''),
            precio: price.precio ?? ''
        }));
        deletedPriceIds = [];
        render();
    }

    function getRows() {
        const selected = new Set();
        const result = [];

        for (const row of rows) {
            const nombreId = Number(row.nombreId);
            const precio = Number(row.precio);

            if (!nombreId && row.precio === '') {
                continue;
            }
            if (!nombreId) {
                throw new Error('Seleccione el tipo para cada precio.');
            }
            if (!Number.isFinite(precio) || precio < 0) {
                throw new Error('Ingrese un monto válido para cada precio.');
            }
            if (selected.has(nombreId)) {
                throw new Error('No se puede repetir un tipo de precio.');
            }

            selected.add(nombreId);
            result.push({ precioId: row.precioId, nombreId, precio });
        }

        return result;
    }

    function getDeletedPriceIds() {
        return deletedPriceIds.slice();
    }

    function availableTypes(index) {
        const used = new Set(rows
            .filter((_, rowIndex) => rowIndex !== index)
            .map((row) => String(row.nombreId))
            .filter(Boolean));
        return priceTypes.filter((type) => !used.has(String(type.nombreId)));
    }

    function render() {
        if (rows.length === 0) {
            container.innerHTML = '<p class="rounded-md border border-dashed border-slate-300 bg-white px-3 py-4 text-sm text-slate-500">Aún no hay precios registrados.</p>';
            return;
        }

        container.innerHTML = rows.map((row, index) => `
            <div class="grid grid-cols-12 gap-2 rounded-md border border-slate-200 bg-white p-3" data-price-row="${index}">
                <div class="col-span-7 md:col-span-6">
                    <label class="sr-only" for="priceType${index}">Tipo de precio</label>
                    <select id="priceType${index}" data-price-type class="h-10 w-full cursor-pointer rounded-md border border-slate-200 bg-white px-3 text-sm text-stone-900 outline-none transition focus:border-pan-500/40 focus:ring-2 focus:ring-pan-500/10">
                        <option value="">Tipo de precio</option>
                        ${priceOptions(index, row.nombreId)}
                    </select>
                </div>
                <div class="col-span-4 md:col-span-5">
                    <label class="sr-only" for="priceValue${index}">Monto</label>
                    <input id="priceValue${index}" data-price-value type="number" min="0" step="0.01" value="${escapeAttribute(row.precio)}" placeholder="0.00" class="h-10 w-full rounded-md border border-slate-200 bg-white px-3 text-sm text-stone-900 outline-none transition focus:border-pan-500/40 focus:ring-2 focus:ring-pan-500/10">
                </div>
                <div class="col-span-1 flex items-center justify-end">
                    <button data-remove-price type="button" class="inline-flex h-10 w-10 items-center justify-center rounded-md text-red-600 transition hover:bg-red-50" title="Quitar precio" aria-label="Quitar precio">
                        <i class="bi bi-trash"></i>
                    </button>
                </div>
            </div>
        `).join('');

        container.querySelectorAll('[data-price-row]').forEach((element) => {
            const index = Number(element.dataset.priceRow);
            element.querySelector('[data-price-type]').addEventListener('change', (event) => {
                rows[index].nombreId = event.target.value;
                render();
            });
            element.querySelector('[data-price-value]').addEventListener('input', (event) => {
                rows[index].precio = event.target.value;
            });
            element.querySelector('[data-remove-price]').addEventListener('click', () => {
                const removed = rows.splice(index, 1)[0];
                if (removed.precioId) {
                    deletedPriceIds.push(removed.precioId);
                }
                render();
            });
        });
    }

    function priceOptions(index, selectedId) {
        return priceTypes.map((type) => {
            const id = String(type.nombreId);
            const selected = id === String(selectedId);
            const disabled = !selected && !availableTypes(index).some((available) => String(available.nombreId) === id);
            return `<option value="${id}" ${selected ? 'selected' : ''} ${disabled ? 'disabled' : ''}>${escapeHtml(type.nombre)}</option>`;
        }).join('');
    }

    return { setRows, getRows, getDeletedPriceIds };
}

function escapeHtml(value) {
    return String(value ?? '')
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#039;');
}

function escapeAttribute(value) {
    return escapeHtml(value);
}
