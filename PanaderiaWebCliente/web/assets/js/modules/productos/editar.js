import { API_BASE_URL } from '../../core/config.js';
import { apiDelete, apiGet, apiPost, apiPut, ApiError } from '../../core/api.js';
import { setupImageInput } from '../../core/image-input.js';
import { setupProductPrices } from '../../core/product-prices.js';
import { confirmAction } from '../../core/confirm-dialog.js';
import { toastSuccess, toastError } from '../../core/toast.js';

let imageInput;
let priceManager;
let currentPhoto = null;

document.addEventListener('DOMContentLoaded', async () => {
    const productoId = new URLSearchParams(window.location.search).get('id');
    if (!productoId) {
        toastError('No se recibió el producto a editar.');
        return;
    }

    imageInput = setupImageInput({
        fileInputId: 'fotoArchivo',
        previewId: 'fotoPreview',
        placeholderId: 'fotoPlaceholder',
        removeButtonId: 'removePhotoButton',
        onError: toastError
    });

    document.getElementById('productoId').value = productoId;
    await cargarCategorias();
    await cargarUnidades();
    const nombresPrecio = await cargarNombresPrecio();
    priceManager = setupProductPrices({
        containerId: 'priceRows',
        addButtonId: 'addPriceButton',
        priceTypes: nombresPrecio,
        onError: toastError,
        onRemove: (price) => price.precioId ? confirmAction({
            title: 'Quitar precio',
            message: 'Al guardar el producto, este precio quedará inactivo y se conservará en el historial.',
            confirmLabel: 'Quitar',
            variant: 'danger'
        }) : true
    });
    await cargarProducto(productoId);

    document.getElementById('saveButton').addEventListener('click', actualizarProducto);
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

async function cargarProducto(id) {
    try {
        const producto = await apiGet(`/api/productos/${id}`);
        currentPhoto = producto.foto || null;

        document.getElementById('nombre').value = producto.nombre || '';
        document.getElementById('descripcion').value = producto.descripcion || '';
        document.getElementById('categoria').value = producto.categoriaId;
        document.getElementById('stock').value = producto.stock;
        document.getElementById('unidadVentaMinima').value = producto.unidadVentaMinima;
        document.getElementById('unidadMedida').value = producto.unidadMedidaId;
        document.getElementById('medida').value = producto.medida;
        imageInput.setExistingImage(imageUrl(currentPhoto));
        priceManager.setRows(producto.precios || []);
    } catch (error) {
        toastError('No se pudo cargar el producto.');
    }
}

async function actualizarProducto() {
    const producto = leerProducto();
    if (!validarProducto(producto)) {
        return;
    }

    try {
        const precios = priceManager.getRows();
        const eliminados = priceManager.getDeletedPriceIds();
        await apiPut(`/api/productos/${producto.productoId}`, producto);

        for (const precioId of eliminados) {
            await apiDelete(`/api/productos/${producto.productoId}/precios/${precioId}`);
        }

        for (const precio of precios) {
            if (precio.precioId) {
                await apiPut(`/api/productos/${producto.productoId}/precios/${precio.precioId}`, {
                    nombreId: precio.nombreId,
                    precio: precio.precio
                });
            } else {
                await apiPost(`/api/productos/${producto.productoId}/precios`, {
                    nombreId: precio.nombreId,
                    precio: precio.precio
                });
            }
        }

        const imagen = imageInput ? await imageInput.getSelectedImage() : null;
        if (imagen) {
            await apiPost(`/api/productos/${producto.productoId}/imagen`, { imagen });
        } else if (imageInput && imageInput.isRemoved() && currentPhoto) {
            await apiDelete(`/api/productos/${producto.productoId}/imagen`);
        }

        toastSuccess('Producto actualizado correctamente.');
        setTimeout(() => { window.location.href = 'index.jsp'; }, 700);
    } catch (error) {
        toastError(error instanceof ApiError ? error.message : error.message || 'No se pudo actualizar el producto.');
    }
}

function leerProducto() {
    return {
        productoId: parseInt(document.getElementById('productoId').value),
        nombre: document.getElementById('nombre').value.trim(),
        descripcion: document.getElementById('descripcion').value.trim(),
        categoriaId: parseInt(document.getElementById('categoria').value),
        stock: parseInt(document.getElementById('stock').value),
        unidadVentaMinima: parseInt(document.getElementById('unidadVentaMinima').value),
        unidadMedidaId: parseInt(document.getElementById('unidadMedida').value),
        medida: parseFloat(document.getElementById('medida').value || 0),
        foto: currentPhoto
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
        toastError('Ingrese un stock válido.');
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

function imageUrl(foto) {
    if (!foto || foto.startsWith('data:') || /^https?:\/\//i.test(foto)) {
        return foto || '';
    }
    return `${API_BASE_URL}${foto}`;
}

function escapeHtml(value) {
    return String(value ?? '').replaceAll('&', '&amp;').replaceAll('<', '&lt;').replaceAll('>', '&gt;').replaceAll('"', '&quot;').replaceAll("'", '&#039;');
}
