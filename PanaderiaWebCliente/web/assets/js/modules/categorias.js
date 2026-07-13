import { ApiError, apiGet } from '../core/api.js';
import { toastError } from '../core/toast.js';

let allCategories = [];

document.addEventListener('DOMContentLoaded', () => {

    const searchInput = document.getElementById('searchInput');
    const reloadButton = document.getElementById('reloadButton');

    loadCategories();

    reloadButton.addEventListener('click', () => {
        renderCategories(searchInput.value);
    });

    searchInput.addEventListener('input', () => {
        renderCategories(searchInput.value);
    });

});

async function loadCategories() {

    const table = document.getElementById('categoriesTable');

    table.innerHTML = loadingRow();

    try {

        allCategories = await apiGet('/api/catalogos/categorias');

        renderCategories('');

    } catch (error) {

        table.innerHTML = '';

        const message =
            error instanceof ApiError && error.status === 403
                ? 'No tienes permiso para ver las categorías.'
                : error.message || 'No se pudieron cargar las categorías.';

        toastError(message);

    }

}

function renderCategories(search = '') {

    const table = document.getElementById('categoriesTable');

    const text = search.toLowerCase().trim();

    const categories = allCategories.filter(category =>

        category.nombre.toLowerCase().includes(text) ||

        (category.descripcion || '')
            .toLowerCase()
            .includes(text)

    );

    if (categories.length === 0) {

        table.innerHTML = `
            <tr>
                <td colspan="2" class="px-4 py-8 text-center text-stone-500">
                    No hay categorías para mostrar.
                </td>
            </tr>
        `;

        return;

    }

    table.innerHTML = categories.map(category => `

        <tr class="transition hover:bg-stone-50">

            <td class="px-4 py-4 font-bold text-stone-900">
                ${escapeHtml(category.nombre)}
            </td>

            <td class="px-4 py-4 text-stone-600">
                ${escapeHtml(category.descripcion || '-')}
            </td>

        </tr>

    `).join('');

}

function loadingRow() {

    return `
        <tr>
            <td colspan="2" class="px-4 py-8 text-center text-stone-500">
                <i class="bi bi-arrow-repeat animate-spin mr-2"></i>
                Cargando categorías...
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
