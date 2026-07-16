import { ApiError, apiGet } from '../core/api.js';
import { toastError } from '../core/toast.js';

let allUnits = [];

document.addEventListener('DOMContentLoaded', () => {

    const searchInput = document.getElementById('searchInput');
    const reloadButton = document.getElementById('reloadButton');

    loadUnits();

    reloadButton.addEventListener('click', () => {
        renderUnits(searchInput.value);
    });

    searchInput.addEventListener('input', () => {
        renderUnits(searchInput.value);
    });

});

async function loadUnits() {

    const table = document.getElementById('unitsTable');

    table.innerHTML = loadingRow();

    try {

        allUnits = await apiGet('/api/catalogos/unidades-medida');

        renderUnits('');

    } catch (error) {

        table.innerHTML = '';

        const message =
            error instanceof ApiError && error.status === 403
                ? 'No tienes permiso para ver las unidades de medida.'
                : error.message || 'No se pudieron cargar las unidades de medida.';

        toastError(message);

    }

}

function renderUnits(search = '') {

    const table = document.getElementById('unitsTable');

    const text = search.toLowerCase().trim();

    const units = allUnits.filter(unit =>

        unit.nombre.toLowerCase().includes(text) ||

        (unit.abreviatura || '')
            .toLowerCase()
            .includes(text)

    );

    if (units.length === 0) {

        table.innerHTML = `
            <tr>
                <td colspan="2" class="px-4 py-8 text-center text-stone-500">
                    No hay unidades de medida para mostrar.
                </td>
            </tr>
        `;

        return;

    }

    table.innerHTML = units.map(unit => `

        <tr class="transition hover:bg-stone-50">

            <td class="px-4 py-4 font-bold text-stone-900">
                ${escapeHtml(unit.nombre)}
            </td>

            <td class="px-4 py-4 text-stone-600">
                ${escapeHtml(unit.abreviatura)}
            </td>

        </tr>

    `).join('');

}

function loadingRow() {

    return `
        <tr>
            <td colspan="2" class="px-4 py-8 text-center text-stone-500">
                <i class="bi bi-arrow-repeat animate-spin mr-2"></i>
                Cargando unidades de medida...
            </td>
        </tr>
    `;

}

function escapeHtml(value) {

    return String(value ?? '')
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#039;');

}