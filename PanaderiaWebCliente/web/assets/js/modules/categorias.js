import { ApiError, apiGet, apiDelete } from '../core/api.js';
import { hasPermission } from '../core/permissions.js';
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

    document.getElementById('closeCategoryModal')
        .addEventListener('click', closeCategoryModal);

    document.getElementById('closeCategoryButton')
        .addEventListener('click', closeCategoryModal);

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
                ? 'No tienes permiso categorias.listar para ver este módulo.'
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
                <td colspan="3" class="px-4 py-8 text-center text-stone-500">
                    No hay categorías para mostrar.
                </td>
            </tr>
        `;

        return;

    }


    table.innerHTML = categories.map(category => `

        <tr class="transition hover:bg-stone-50">


            <td class="px-4 py-4">

                <div class="font-black text-stone-900">
                    ${escapeHtml(category.nombre)}
                </div>

            </td>


            <td class="px-4 py-4 text-stone-600">

                ${escapeHtml(category.descripcion || 'Sin descripción')}

            </td>


            <td class="px-4 py-4 text-right">

                ${renderActions(category)}

            </td>


        </tr>


    `).join('');


    bindEvents();

}


function renderActions(category) {

    const actions = [];


    if (hasPermission('categorias.ver')) {

        actions.push(`
            <button
                class="btn-view rounded-xl border border-stone-200 px-3 py-2 text-stone-700"
                data-id="${category.categoriaId}"
                type="button"
                title="Ver">

                <i class="bi bi-eye"></i>

            </button>
        `);

    }


    if (hasPermission('categorias.editar')) {

        actions.push(`
            <button
                class="btn-edit rounded-xl border border-stone-200 px-3 py-2 text-stone-700"
                data-id="${category.categoriaId}"
                type="button"
                title="Editar">

                <i class="bi bi-pencil"></i>

            </button>
        `);

    }


    if (hasPermission('categorias.eliminar')) {

        actions.push(`
            <button
                class="btn-delete rounded-xl border border-red-200 px-3 py-2 text-red-700"
                data-id="${category.categoriaId}"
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


    document.querySelectorAll('.btn-view')
        .forEach(button => {

            button.addEventListener('click', () => {

                viewCategory(button.dataset.id);

            });

        });



    document.querySelectorAll('.btn-edit')
        .forEach(button => {

            button.addEventListener('click', () => {

                window.location.href =
                    `editar.jsp?id=${button.dataset.id}`;

            });

        });



    document.querySelectorAll('.btn-delete')
        .forEach(button => {

            button.addEventListener('click', () => {

                deleteCategory(button.dataset.id);

            });

        });


}



async function viewCategory(id) {


    try {


        const category =
            await apiGet(`/api/catalogos/categorias/${id}`);



        document.getElementById('modalNombre')
            .textContent =
                category.nombre || '';



        document.getElementById('modalDescripcion')
            .textContent =
                category.descripcion || '';



        openCategoryModal();



    } catch(error) {


        toastError(error.message);


    }


}



async function deleteCategory(id) {


    const ok = confirm(
        '¿Desea eliminar esta categoría?'
    );


    if (!ok) {

        return;

    }



    try {


        await apiDelete(
            `/api/catalogos/categorias/${id}`
        );


        loadCategories();



    } catch(error) {


        toastError(error.message);


    }


}



function openCategoryModal() {


    const modal =
        document.getElementById('categoryModal');


    modal.classList.remove('hidden');

    modal.classList.add('flex');


}



function closeCategoryModal() {


    const modal =
        document.getElementById('categoryModal');


    modal.classList.remove('flex');

    modal.classList.add('hidden');


}



function loadingRow() {

    return `
        <tr>
            <td colspan="3" class="px-4 py-8 text-center text-stone-500">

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