import { apiGet, apiPost, ApiError } from '../../core/api.js';
import { setupImageInput } from '../../core/image-input.js';
import { setupProductPrices } from '../../core/product-prices.js';
import { toastSuccess, toastError } from '../../core/toast.js';

let imageInput;
let priceManager;

document.addEventListener('DOMContentLoaded', async () => {
    imageInput = setupImageInput({
        fileInputId: 'fotoArchivo',
        previewId: 'fotoPreview',
        placeholderId: 'fotoPlaceholder',
        removeButtonId: 'removePhotoButton',
        onError: toastError
    });

    await cargarCategorias();
    await cargarUnidades();
    const nombresPrecio = await cargarNombresPrecio();
    priceManager = setupProductPrices({
        containerId: 'priceRows',
        addButtonId: 'addPriceButton',
        priceTypes: nombresPrecio,
        onError: toastError
    });

    document.getElementById('saveButton').addEventListener('click', guardarProducto);
});

async function cargarCategorias() {
    try {
        const categorias = await apiGet('/api/catalogos/categorias');
        llenarSelect('categoria', categorias, 'categoriaId', 'nombre', 'Seleccione');
    } catch (error) {
        toastError('No se pudieron cargar las categorías.');
    }
}

async function cargarUnidades() {
    try {
        const unidades = await apiGet('/api/catalogos/unidades-medida');
        llenarSelect('unidadMedida', unidades, 'unidadMedidaId', 'nombre', 'Seleccione');
    } catch (error) {
        toastError('No se pudieron cargar las unidades de medida.');
    }
}

async function cargarNombresPrecio() {
    try {
        return await apiGet('/api/catalogos/nombres-precio');
    } catch (error) {
        toastError('No se pudieron cargar los tipos de precio.');
        return [];
    }
}

async function guardarProducto() {
    const producto = leerProducto();
    if (!validarProducto(producto)) {
        return;
    }

    try {
        const precios = priceManager.getRows();
        const creado = await apiPost('/api/productos', producto);

        for (const precio of precios) {
            await apiPost(`/api/productos/${creado.productoId}/precios`, {
                nombreId: precio.nombreId,
                precio: precio.precio
            });
        }

        const imagen = imageInput ? await imageInput.getSelectedImage() : null;
        if (imagen) {
            await apiPost(`/api/productos/${creado.productoId}/imagen`, { imagen });
        }

        toastSuccess('Producto registrado correctamente.');
        setTimeout(() => { window.location.href = '../productos/'; }, 700);
    } catch (error) {
        toastError(error instanceof ApiError ? error.message : error.message || 'No se pudo registrar el producto.');
    }
}

function leerProducto() {
    return {
        nombre: document.getElementById('nombre').value.trim(),
        descripcion: document.getElementById('descripcion').value.trim(),
        categoriaId: parseInt(document.getElementById('categoria').value),
        stock: parseInt(document.getElementById('stock').value),
        unidadVentaMinima: parseInt(document.getElementById('unidadVentaMinima').value),
        unidadMedidaId: parseInt(document.getElementById('unidadMedida').value),
        medida: parseFloat(document.getElementById('medida').value || 0),
        foto: null
    };
}

function validarProducto(producto) {
    if (!producto.nombre) {
        toastError('Ingrese el nombre del producto.');
        return false;
    }
    if (isNaN(producto.categoriaId)) {
        toastError('Seleccione una categoría.');
        return false;
    }
    if (isNaN(producto.unidadMedidaId)) {
        toastError('Seleccione una unidad de medida.');
        return false;
    }
    if (isNaN(producto.stock) || producto.stock < 0) {
        toastError('Ingrese un stock inicial válido.');
        return false;
    }
    if (isNaN(producto.unidadVentaMinima) || producto.unidadVentaMinima < 1) {
        toastError('La unidad mínima de venta debe ser mayor a cero.');
        return false;
    }
    return true;
}

function llenarSelect(id, items, valueKey, labelKey, placeholder) {
    const select = document.getElementById(id);
    select.innerHTML = `<option value="">${placeholder}...</option>`;
    items.forEach((item) => {
        select.innerHTML += `<option value="${item[valueKey]}">${escapeHtml(item[labelKey])}</option>`;
    });
}

function escapeHtml(value) {
    return String(value ?? '').replaceAll('&', '&amp;').replaceAll('<', '&lt;').replaceAll('>', '&gt;').replaceAll('"', '&quot;').replaceAll("'", '&#039;');
}
