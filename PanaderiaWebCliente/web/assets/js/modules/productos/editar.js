import { apiGet, apiPost, apiPut, ApiError } from "../../core/api.js";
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
    await cargarNombresPrecio();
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

async function cargarNombresPrecio() {
    try {
        const nombres = await apiGet("/api/catalogos/nombres-precio");
        const select = document.getElementById("nombrePrecio");
        select.innerHTML = "<option value=''>Sin precio principal</option>";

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

        const precios = Array.isArray(producto.precios) ? producto.precios : [];
        renderPreciosActuales(precios);

        if (precios.length > 0) {
            const principal = precios[0];
            document.getElementById("precioId").value = principal.precioId;
            document.getElementById("nombrePrecio").value = principal.nombreId;
            document.getElementById("precio").value = principal.precio;
        }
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
        const precio = obtenerPrecioOpcional();

        await apiPut(`/api/productos/${producto.productoId}`, producto);

        if (precio) {
            const precioId = parseInt(document.getElementById("precioId").value);
            if (isNaN(precioId)) {
                await apiPost(`/api/productos/${producto.productoId}/precios`, precio);
            } else {
                await apiPut(`/api/productos/${producto.productoId}/precios/${precioId}`, precio);
            }
        }

        toastSuccess("Producto actualizado correctamente.");

        setTimeout(() => {
            window.location.href = "index.jsp";
        }, 700);
    } catch (error) {
        if (error instanceof ApiError) {
            toastError(error.message);
        } else {
            toastError(error.message || "No se pudo actualizar el producto.");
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

function renderPreciosActuales(precios) {
    const container = document.getElementById("preciosActuales");

    if (precios.length === 0) {
        container.textContent = "Sin precios registrados.";
        return;
    }

    container.innerHTML = precios.map(precio => `
        <div class="flex items-center justify-between border-b border-stone-200 py-2 last:border-0">
            <span class="font-semibold text-stone-700">${escapeHtml(precio.nombrePrecio || "Precio")}</span>
            <span>S/ ${Number(precio.precio || 0).toFixed(2)}</span>
        </div>
    `).join("");
}

function escapeHtml(value) {
    return String(value ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}
