/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */
import { apiGet, apiPost } from '../core/api.js';
import { hasPermission } from '../core/permissions.js';
import { toastError, toastSuccess, toastWarning, showToast } from '../core/toast.js';

// Elementos DOM
const inputBuscarProducto = document.getElementById('inputBuscarProducto');
const btnBuscarProducto = document.getElementById('btnBuscarProducto');
const btnLimpiarBusqueda = document.getElementById('btnLimpiarBusqueda');
const productosLista = document.getElementById('productosLista');
const carritoLista = document.getElementById('carritoLista');
const carritoCount = document.getElementById('carritoCount');
const subtotalDisplay = document.getElementById('subtotalDisplay');
const totalDisplay = document.getElementById('totalDisplay');
const inputBuscarCliente = document.getElementById('inputBuscarCliente');
const btnLimpiarCliente = document.getElementById('btnLimpiarCliente');
const clienteSeleccionado = document.getElementById('clienteSeleccionado');
const clienteNombreDisplay = document.getElementById('clienteNombreDisplay');
const clienteIdSeleccionado = document.getElementById('clienteIdSeleccionado');
const metodoPagoSelect = document.getElementById('metodoPagoSelect');
const comprobanteSelect = document.getElementById('comprobanteSelect');
const btnRegistrarVenta = document.getElementById('btnRegistrarVenta');
const modalVentaRegistrada = document.getElementById('modalVentaRegistrada');
const ventaConfirmadaId = document.getElementById('ventaConfirmadaId');
const ventaConfirmadaTotal = document.getElementById('ventaConfirmadaTotal');
const btnCerrarModalVenta = document.getElementById('btnCerrarModalVenta');
const posSubtitle = document.getElementById('posSubtitle');
const sessionInfo = document.getElementById('sessionInfo');
const sessionCajaNombre = document.getElementById('sessionCajaNombre');
const sessionIdDisplay = document.getElementById('sessionIdDisplay');
const cashClosedAlert = document.getElementById('cashClosedAlert');

// Estado
let carrito = [];
let productosEncontrados = [];
let sesionActiva = null;
let cajaIdActiva = null;
let timeoutBusqueda = null;

// Inicialización
document.addEventListener('DOMContentLoaded', async () => {
    await cargarCatalogos();
    await verificarSesionCaja();
    await buscarProductos('');

    // Eventos
    btnBuscarProducto.addEventListener('click', () => buscarProductos(inputBuscarProducto.value));
    inputBuscarProducto.addEventListener('keyup', (e) => {
        if (e.key === 'Enter') buscarProductos(inputBuscarProducto.value);
        // Búsqueda automática con debounce
        clearTimeout(timeoutBusqueda);
        timeoutBusqueda = setTimeout(() => buscarProductos(inputBuscarProducto.value), 500);
    });
    btnLimpiarBusqueda.addEventListener('click', () => {
        inputBuscarProducto.value = '';
        buscarProductos('');
    });
    inputBuscarCliente.addEventListener('keyup', (e) => {
        if (e.key === 'Enter') buscarCliente(inputBuscarCliente.value);
    });
    btnLimpiarCliente.addEventListener('click', limpiarCliente);
    btnRegistrarVenta.addEventListener('click', registrarVenta);
    btnCerrarModalVenta.addEventListener('click', () => modalVentaRegistrada.classList.add('hidden'));
});

// ================== 1. SESIÓN DE CAJA ==================
async function verificarSesionCaja() {
    try {
        const cajas = await apiGet('/api/caja/cajas');
        if (!cajas || cajas.length === 0) {
            posSubtitle.textContent = 'No hay cajas configuradas.';
            cashClosedAlert.classList.remove('hidden');
            btnRegistrarVenta.disabled = true;
            return;
        }
        // Buscar la primera caja con sesión abierta
        let encontrada = false;
        for (const caja of cajas) {
            const session = await apiGet(`/api/caja/cajas/${caja.cajaId}/sesion-abierta`);
            if (session) {
                sesionActiva = session;
                cajaIdActiva = caja.cajaId;
                encontrada = true;
                break;
            }
        }
        if (encontrada) {
            posSubtitle.textContent = 'Venta rápida - Caja activa';
            sessionInfo.classList.remove('hidden');
            sessionCajaNombre.textContent = sesionActiva.cajaNombre || 'Caja';
            sessionIdDisplay.textContent = sesionActiva.sesionCajaId;
            cashClosedAlert.classList.add('hidden');
            btnRegistrarVenta.disabled = false;
        } else {
            posSubtitle.textContent = 'No hay caja abierta.';
            cashClosedAlert.classList.remove('hidden');
            btnRegistrarVenta.disabled = true;
        }
    } catch (error) {
        console.error('Error al verificar caja:', error);
        posSubtitle.textContent = 'Error al verificar caja.';
        cashClosedAlert.classList.remove('hidden');
        btnRegistrarVenta.disabled = true;
    }
}

// ================== 2. CATÁLOGOS (Métodos Pago y Comprobantes) ==================
async function cargarCatalogos() {
    try {
        const metodos = await apiGet('/api/catalogos/metodos-pago');
        metodoPagoSelect.innerHTML = '<option value="">Seleccione...</option>' +
            metodos.map(m => `<option value="${m.metodoPagoId}">${m.nombre}</option>`).join('');
        
        const comprobantes = await apiGet('/api/catalogos/comprobantes');
        comprobanteSelect.innerHTML = '<option value="">Seleccione...</option>' +
            comprobantes.map(c => `<option value="${c.comprobanteId}">${c.nombre}</option>`).join('');
    } catch (error) {
        toastError('No se pudieron cargar los catálogos.');
    }
}

// ================== 3. PRODUCTOS ==================
async function buscarProductos(texto) {
    if (!texto) {
        productosEncontrados = [];
        productosLista.innerHTML = `<div class="col-span-2 text-center text-gray-400 py-10">
            <i class="bi bi-box-seam text-3xl mb-2 block"></i>
            Busca productos para agregar al carrito.
        </div>`;
        return;
    }
    try {
        const productos = await apiGet(`/api/productos?texto=${encodeURIComponent(texto)}`);
        productosEncontrados = productos || [];
        renderizarProductos(productosEncontrados);
    } catch (error) {
        toastError('Error al buscar productos.');
    }
}

function renderizarProductos(productos) {
    if (!productos || productos.length === 0) {
        productosLista.innerHTML = `<div class="col-span-2 text-center text-gray-400 py-10">
            <i class="bi bi-search text-3xl mb-2 block"></i>
            No se encontraron productos.
        </div>`;
        return;
    }
    productosLista.innerHTML = productos.map(p => `
        <div class="border border-gray-100 rounded-lg p-3 hover:bg-amber-50 cursor-pointer transition flex justify-between items-center producto-item" data-id="${p.productoId}">
            <div>
                <p class="font-bold text-sm text-gray-800">${p.nombre}</p>
                <p class="text-xs text-gray-500">Stock: ${p.stock || 0} | ${p.categoriaNombre || 'Sin categoría'}</p>
                <p class="text-sm font-mono font-bold text-amber-700">S/ ${Number(p.precioVenta || 0).toFixed(2)}</p>
            </div>
            <button class="btn-agregar bg-amber-600 hover:bg-amber-700 text-white rounded-full w-8 h-8 flex items-center justify-center text-xl font-bold">
                <i class="bi bi-plus-lg"></i>
            </button>
        </div>
    `).join('');

    // Eventos de agregar
    document.querySelectorAll('.btn-agregar').forEach(btn => {
        btn.addEventListener('click', (e) => {
            e.stopPropagation();
            const item = btn.closest('.producto-item');
            const id = parseInt(item.dataset.id);
            const producto = productosEncontrados.find(p => p.productoId === id);
            if (producto) agregarAlCarrito(producto);
        });
    });
    document.querySelectorAll('.producto-item').forEach(item => {
        item.addEventListener('click', () => {
            const id = parseInt(item.dataset.id);
            const producto = productosEncontrados.find(p => p.productoId === id);
            if (producto) agregarAlCarrito(producto);
        });
    });
}

// ================== 4. CARRITO ==================
function agregarAlCarrito(producto) {
    const existente = carrito.find(c => c.productoId === producto.productoId);
    if (existente) {
        if (existente.cantidad >= (producto.stock || 0)) {
            toastWarning('Stock insuficiente.');
            return;
        }
        existente.cantidad++;
    } else {
        if ((producto.stock || 0) <= 0) {
            toastWarning('Producto sin stock.');
            return;
        }
        carrito.push({
            productoId: producto.productoId,
            nombre: producto.nombre,
            precioUnitario: Number(producto.precioVenta || 0),
            cantidad: 1,
            stock: producto.stock || 0
        });
    }
    renderizarCarrito();
}

function renderizarCarrito() {
    if (carrito.length === 0) {
        carritoLista.innerHTML = '<div class="text-center text-gray-400 text-sm py-6">Carrito vacío</div>';
        carritoCount.textContent = '0';
        subtotalDisplay.textContent = 'S/ 0.00';
        totalDisplay.textContent = 'S/ 0.00';
        return;
    }

    carritoLista.innerHTML = carrito.map((item, index) => `
        <div class="flex items-center justify-between gap-2 border-b border-gray-50 pb-2">
            <div class="flex-1 min-w-0">
                <p class="text-sm font-semibold text-gray-800 truncate">${item.nombre}</p>
                <p class="text-xs text-gray-500">S/ ${item.precioUnitario.toFixed(2)}</p>
            </div>
            <div class="flex items-center gap-1">
                <button class="btn-cantidad-menos w-6 h-6 bg-gray-100 hover:bg-gray-200 rounded text-xs font-bold" data-index="${index}">-</button>
                <span class="w-6 text-center text-sm font-bold">${item.cantidad}</span>
                <button class="btn-cantidad-mas w-6 h-6 bg-gray-100 hover:bg-gray-200 rounded text-xs font-bold" data-index="${index}">+</button>
            </div>
            <button class="btn-eliminar-item text-red-500 hover:text-red-700 text-sm font-bold w-6" data-index="${index}"><i class="bi bi-trash"></i></button>
        </div>
    `).join('');

    carritoCount.textContent = carrito.length;

    // Eventos de cantidad
    document.querySelectorAll('.btn-cantidad-menos').forEach(btn => {
        btn.addEventListener('click', () => {
            const idx = parseInt(btn.dataset.index);
            if (carrito[idx].cantidad > 1) {
                carrito[idx].cantidad--;
                renderizarCarrito();
            } else {
                eliminarItem(idx);
            }
        });
    });
    document.querySelectorAll('.btn-cantidad-mas').forEach(btn => {
        btn.addEventListener('click', () => {
            const idx = parseInt(btn.dataset.index);
            if (carrito[idx].cantidad < carrito[idx].stock) {
                carrito[idx].cantidad++;
                renderizarCarrito();
            } else {
                toastWarning('Stock máximo disponible.');
            }
        });
    });
    document.querySelectorAll('.btn-eliminar-item').forEach(btn => {
        btn.addEventListener('click', () => {
            const idx = parseInt(btn.dataset.index);
            eliminarItem(idx);
        });
    });

    calcularTotales();
}

function eliminarItem(index) {
    carrito.splice(index, 1);
    renderizarCarrito();
}

function calcularTotales() {
    let subtotal = 0;
    carrito.forEach(item => subtotal += item.precioUnitario * item.cantidad);
    subtotalDisplay.textContent = `S/ ${subtotal.toFixed(2)}`;
    totalDisplay.textContent = `S/ ${subtotal.toFixed(2)}`; // Sin impuestos por simplicidad
}

// ================== 5. CLIENTE ==================
async function buscarCliente(texto) {
    if (!texto) return;
    try {
        const clientes = await apiGet(`/api/clientes?texto=${encodeURIComponent(texto)}`);
        if (clientes && clientes.length > 0) {
            // Seleccionar el primero (o mostrar lista, por simplicidad seleccionamos el primero)
            seleccionarCliente(clientes[0]);
        } else {
            toastWarning('No se encontró el cliente.');
        }
    } catch (error) {
        toastError('Error al buscar cliente.');
    }
}

function seleccionarCliente(cliente) {
    clienteIdSeleccionado.value = cliente.clienteId;
    clienteNombreDisplay.textContent = `${cliente.persona.nombre} ${cliente.persona.apellido}`;
    clienteSeleccionado.classList.remove('hidden');
    inputBuscarCliente.value = '';
    toastSuccess(`Cliente seleccionado: ${cliente.persona.nombre}`);
}

function limpiarCliente() {
    clienteIdSeleccionado.value = '';
    clienteSeleccionado.classList.add('hidden');
    inputBuscarCliente.value = '';
    toastInfo('Venta sin cliente (cliente general)');
}

// ================== 6. REGISTRAR VENTA ==================
async function registrarVenta() {
    if (carrito.length === 0) {
        toastWarning('Agrega productos al carrito.');
        return;
    }
    if (!sesionActiva) {
        toastWarning('No hay sesión de caja activa.');
        return;
    }
    const metodoPagoId = parseInt(metodoPagoSelect.value);
    const comprobanteId = parseInt(comprobanteSelect.value);
    if (!metodoPagoId || !comprobanteId) {
        toastWarning('Selecciona método de pago y comprobante.');
        return;
    }

    const payload = {
        clienteId: clienteIdSeleccionado.value ? parseInt(clienteIdSeleccionado.value) : null,
        metodoPagoId: metodoPagoId,
        comprobanteId: comprobanteId,
        sesionCajaId: sesionActiva.sesionCajaId,
        detalles: carrito.map(item => ({
            productoId: item.productoId,
            cantidad: item.cantidad,
            precioUnitario: item.precioUnitario
        }))
        // NO enviamos trabajadorId, el backend lo inyecta desde el token
    };

    btnRegistrarVenta.disabled = true;
    btnRegistrarVenta.innerHTML = '<i class="bi bi-arrow-repeat animate-spin"></i> Procesando...';

    try {
        const venta = await apiPost('/api/ventas', payload);
        // Éxito
        ventaConfirmadaId.textContent = venta.ventaId;
        ventaConfirmadaTotal.textContent = `S/ ${Number(venta.montoTotal).toFixed(2)}`;
        modalVentaRegistrada.classList.remove('hidden');

        // Limpiar carrito
        carrito = [];
        renderizarCarrito();
        limpiarCliente();
        await buscarProductos(inputBuscarProducto.value); // refrescar stock visualmente
        toastSuccess('Venta registrada exitosamente');
    } catch (error) {
        console.error('Error al registrar venta:', error);
        toastError(error.message || 'Error al procesar la venta. Verifica stock o caja.');
    } finally {
        btnRegistrarVenta.disabled = false;
        btnRegistrarVenta.innerHTML = '<i class="bi bi-cash-coin"></i> Registrar Venta';
    }
}

