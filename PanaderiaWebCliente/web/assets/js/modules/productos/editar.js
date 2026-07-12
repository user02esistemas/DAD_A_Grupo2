import { apiGet, apiPut, ApiError } from "../../core/api.js";
import { toastSuccess, toastError } from "../../core/toast.js";

document.addEventListener("DOMContentLoaded", async () => {

    const params = new URLSearchParams(window.location.search);

    const productoId = params.get("id");

    if (!productoId) {

        toastError("No se recibió el producto a editar.");

        return;

    }

    document.getElementById("productoId").value = productoId;

    await cargarCategorias();
    await cargarUnidades();
    await cargarProducto(productoId);

    document
        .getElementById("saveButton")
        .addEventListener("click", actualizarProducto);

});

async function cargarCategorias() {

    try {

        const categorias = await apiGet("/api/catalogos/categorias");

        const select = document.getElementById("categoria");

        select.innerHTML = "<option value=''>Seleccione...</option>";

        categorias.forEach(categoria => {

            select.innerHTML += `
                <option value="${categoria.categoriaId}">
                    ${categoria.nombre}
                </option>
            `;

        });

    } catch (error) {

        toastError("No se pudieron cargar las categorías.");

    }

}

async function cargarUnidades() {

    try {

        const unidades = await apiGet("/api/catalogos/unidades-medida");

        const select = document.getElementById("unidadMedida");

        select.innerHTML = "<option value=''>Seleccione...</option>";

        unidades.forEach(unidad => {

            select.innerHTML += `
                <option value="${unidad.unidadMedidaId}">
                    ${unidad.nombre}
                </option>
            `;

        });

    } catch (error) {

        toastError("No se pudieron cargar las unidades de medida.");

    }

}

async function cargarProducto(id) {

    try {

        const producto = await apiGet(`/api/productos/${id}`);

        document.getElementById("nombre").value = producto.nombre || "";
        document.getElementById("descripcion").value = producto.descripcion || "";
        document.getElementById("categoria").value = producto.categoriaId;
        document.getElementById("stock").value = producto.stock;
        document.getElementById("unidadVentaMinima").value = producto.unidadVentaMinima;
        document.getElementById("unidadMedida").value = producto.unidadMedidaId;
        document.getElementById("medida").value = producto.medida;
        document.getElementById("foto").value = producto.foto || "";

    } catch (error) {

        toastError("No se pudo cargar el producto.");

    }

}

async function actualizarProducto() {

    const producto = {

        productoId: parseInt(document.getElementById("productoId").value),

        nombre: document.getElementById("nombre").value.trim(),

        descripcion: document.getElementById("descripcion").value.trim(),

        categoriaId: parseInt(document.getElementById("categoria").value),

        stock: parseInt(document.getElementById("stock").value),

        unidadVentaMinima: parseInt(document.getElementById("unidadVentaMinima").value),

        unidadMedidaId: parseInt(document.getElementById("unidadMedida").value),

        medida: parseFloat(document.getElementById("medida").value || 0),

        foto: document.getElementById("foto").value.trim()

    };

    if (!producto.nombre) {

        toastError("Ingrese el nombre del producto.");

        return;

    }

    if (isNaN(producto.categoriaId)) {

        toastError("Seleccione una categoría.");

        return;

    }

    if (isNaN(producto.unidadMedidaId)) {

        toastError("Seleccione una unidad de medida.");

        return;

    }

    try {

        await apiPut("/api/productos", producto);

        toastSuccess("Producto actualizado correctamente.");

        setTimeout(() => {

            window.location.href = "index.jsp";

        }, 700);

    } catch (error) {

        if (error instanceof ApiError) {

            toastError(error.message);

        } else {

            toastError("No se pudo actualizar el producto.");

        }

    }

}

