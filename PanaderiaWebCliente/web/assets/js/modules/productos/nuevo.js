import { apiGet, apiPost, ApiError } from "../../core/api.js";
import { toastSuccess, toastError } from "../../core/toast.js";

document.addEventListener("DOMContentLoaded", async () => {
    await cargarCategorias();
    await cargarUnidades();
    await cargarNombresPrecio();

    document
        .getElementById("saveButton")
        .addEventListener("click", guardarProducto);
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

async function cargarNombresPrecio() {
    try {
        const nombres = await apiGet("/api/catalogos/nombres-precio");
        const select = document.getElementById("nombrePrecio");
        select.innerHTML = "<option value=''>Sin precio inicial</option>";

        nombres.forEach(nombre => {
            select.innerHTML += `
                <option value="${nombre.nombreId}">
                    ${nombre.nombre}
                </option>
            `;
        });
    } catch (error) {
        toastError("No se pudieron cargar los tipos de precio.");
    }
}

async function guardarProducto() {
    const producto = {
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
        const precio = obtenerPrecioOpcional();
        const creado = await apiPost("/api/productos", producto);

        if (precio && creado && creado.productoId) {
            await apiPost(`/api/productos/${creado.productoId}/precios`, precio);
        }

        toastSuccess("Producto registrado correctamente.");

        setTimeout(() => {
            window.location.href = "../productos/";
        }, 700);
    } catch (error) {
        if (error instanceof ApiError) {
            toastError(error.message);
        } else {
            toastError(error.message || "No se pudo registrar el producto.");
        }
    }
}

function obtenerPrecioOpcional() {
    const nombreId = parseInt(document.getElementById("nombrePrecio").value);
    const precio = parseFloat(document.getElementById("precio").value);

    if (isNaN(nombreId) && isNaN(precio)) {
        return null;
    }

    if (isNaN(nombreId)) {
        throw new Error("Seleccione el tipo de precio.");
    }

    if (isNaN(precio) || precio < 0) {
        throw new Error("Ingrese un precio válido.");
    }

    return { nombreId, precio };
}
