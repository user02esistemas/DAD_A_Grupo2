import { apiGet, apiPost } from '../core/api.js';
import { toastError, toastSuccess, toastWarning, toastInfo } from '../core/toast.js';

// ================== DOM ELEMENTS ==================
const inputBuscarProducto = document.getElementById('inputBuscarProducto');
const btnBuscarProducto = document.getElementById('btnBuscarProducto');
const btnLimpiarBusqueda = document.getElementById('btnLimpiarBusqueda');
const productosLista = document.getElementById('productosLista');
const carritoLista = document.getElementById('carritoLista');
const carritoCount = document.getElementById('carritoCount');
const subtotalDisplay = document.getElementById('subtotalDisplay');
const totalDisplay = document.getElementById('totalDisplay');

// Elementos de pago con efectivo
const divPagoEfectivo = document.getElementById('divPagoEfectivo');
const inputPagoCon = document.getElementById('inputPagoCon');
const vueltoDisplay = document.getElementById('vueltoDisplay');
const vueltoMonto = document.getElementById('vueltoMonto');

// Elementos de cliente (autocompletado)
const inputBuscarCliente = document.getElementById('inputBuscarCliente');
const clienteResultados = document.getElementById('clienteResultados');
const btnVentaSinCliente = document.getElementById('btnVentaSinCliente');
const clienteSeleccionado = document.getElementById('clienteSeleccionado');
const clienteNombreDisplay = document.getElementById('clienteNombreDisplay');
const clienteIdSeleccionado = document.getElementById('clienteIdSeleccionado');
const clienteSinRegistro = document.getElementById('clienteSinRegistro');
const btnQuitarCliente = document.getElementById('btnQuitarCliente');
const btnQuitarSinCliente = document.getElementById('btnQuitarSinCliente');

// Otros elementos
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
const listaPreciosSelect = document.getElementById('listaPreciosSelect');
const precioInfo = document.getElementById('precioInfo');
const surtidoSelect = document.getElementById('surtidoSelect');
const surtidoBudgetInput = document.getElementById('surtidoBudgetInput');
const suggestBundleButton = document.getElementById('suggestBundleButton');
const bundleSuggestionPanel = document.getElementById('bundleSuggestionPanel');

// Elementos del modal para vuelto
const divVueltoConfirmacion = document.getElementById('divVueltoConfirmacion');
const vueltoConfirmacionMonto = document.getElementById('vueltoConfirmacionMonto');

// ================== ESTADO ==================
let carrito = [];
let productosEncontrados = [];
let sesionActiva = null;
let cajaIdActiva = null;
let timeoutBusqueda = null;
let timeoutCliente = null;
let tiposPrecio = [];
let listaPrecioSeleccionada = null;
let nombrePrecioSeleccionado = '';
let sugerenciaSurtido = null;

// ================== INICIALIZACIÓN ==================
document.addEventListener('DOMContentLoaded', async () => {
    await cargarCatalogos();
    await cargarSurtidos();
    await verificarSesionCaja();
    await buscarProductos('');

    // Eventos de productos
    btnBuscarProducto.addEventListener('click', () => buscarProductos(inputBuscarProducto.value));
    inputBuscarProducto.addEventListener('keyup', (e) => {
        if (e.key === 'Enter') buscarProductos(inputBuscarProducto.value);
        clearTimeout(timeoutBusqueda);
        timeoutBusqueda = setTimeout(() => buscarProductos(inputBuscarProducto.value), 500);
    });
    btnLimpiarBusqueda.addEventListener('click', () => {
        inputBuscarProducto.value = '';
        buscarProductos('');
    });

    // Eventos de cliente
    inputBuscarCliente.addEventListener('input', (e) => {
        const texto = e.target.value.trim();
        clearTimeout(timeoutCliente);
        if (texto.length < 2) {
            clienteResultados.classList.add('hidden');
            return;
        }
        timeoutCliente = setTimeout(() => buscarClientes(texto), 300);
    });

    document.addEventListener('click', (e) => {
        if (!inputBuscarCliente.contains(e.target) && !clienteResultados.contains(e.target)) {
            clienteResultados.classList.add('hidden');
        }
    });

    btnVentaSinCliente.addEventListener('click', seleccionarSinCliente);
    btnQuitarCliente.addEventListener('click', () => {
        inputBuscarCliente.value = '';
        clienteIdSeleccionado.value = '';
        clienteSeleccionado.classList.add('hidden');
        clienteSinRegistro.classList.add('hidden');
        inputBuscarCliente.focus();
    });
    btnQuitarSinCliente.addEventListener('click', () => {
        clienteSinRegistro.classList.add('hidden');
        inputBuscarCliente.value = '';
        inputBuscarCliente.focus();
    });

    // Eventos de venta
    btnRegistrarVenta.addEventListener('click', registrarVenta);
    btnCerrarModalVenta.addEventListener('click', () => {
        modalVentaRegistrada.classList.add('hidden');
        if (divVueltoConfirmacion) divVueltoConfirmacion.classList.add('hidden');
    });

    // Lista de precios - selección y cambio
    listaPreciosSelect.addEventListener('change', (e) => {
        const value = e.target.value;
        if (value) {
            const selectedOption = e.target.options[e.target.selectedIndex];
            listaPrecioSeleccionada = parseInt(value);
            nombrePrecioSeleccionado = selectedOption ? selectedOption.text : '';
            precioInfo.textContent = `Mostrando precios: ${nombrePrecioSeleccionado}`;
            
            // Actualizar precios en el carrito
            actualizarPreciosCarrito();
            
            // Refrescar la lista de productos con el nuevo precio
            buscarProductos(inputBuscarProducto.value);
        } else {
            listaPrecioSeleccionada = null;
            nombrePrecioSeleccionado = '';
            precioInfo.textContent = 'Selecciona una lista para ver los precios';
            buscarProductos(inputBuscarProducto.value);
        }
    });

    // Evento para mostrar/ocultar pago en efectivo según método
    metodoPagoSelect.addEventListener('change', manejarCambioMetodoPago);

    // Evento para calcular vuelto
    inputPagoCon.addEventListener('input', calcularVuelto);
    suggestBundleButton.addEventListener('click', solicitarSugerenciaSurtido);
});

// ================== 1. CATÁLOGOS ==================
async function cargarCatalogos() {
    try {
        // 1. Métodos de pago
        const metodos = await apiGet('/api/catalogos/metodos-pago');
        metodoPagoSelect.innerHTML = '<option value="">Seleccione...</option>' +
            metodos.map(m => `<option value="${m.metodoPagoId}">${m.nombre}</option>`).join('');
        
        // Seleccionar "Efectivo" por defecto
        for (const option of metodoPagoSelect.options) {
            if (option.text.toLowerCase().includes('efectivo')) {
                metodoPagoSelect.value = option.value;
                break;
            }
        }
        // Si no encontró "Efectivo", seleccionar el primero
        if (!metodoPagoSelect.value) {
            metodoPagoSelect.value = metodos.length > 0 ? metodos[0].metodoPagoId : '';
        }
        // Aplicar visibilidad del campo de pago
        manejarCambioMetodoPago();

        // 2. Comprobantes
        const comprobantes = await apiGet('/api/catalogos/comprobantes');
        comprobanteSelect.innerHTML = '<option value="">Seleccione...</option>' +
            comprobantes.map(c => `<option value="${c.comprobanteId}">${c.nombre}</option>`).join('');
        
        // Seleccionar "Boleta" por defecto
        for (const option of comprobanteSelect.options) {
            if (option.text.toLowerCase().includes('boleta')) {
                comprobanteSelect.value = option.value;
                break;
            }
        }
        if (!comprobanteSelect.value) {
            comprobanteSelect.value = comprobantes.length > 0 ? comprobantes[0].comprobanteId : '';
        }

        // 3. Listas de precios (Nombres de precio)
        const tipos = await apiGet('/api/catalogos/nombres-precio');
        if (tipos && tipos.length > 0) {
            tiposPrecio = tipos;
            listaPreciosSelect.innerHTML = '<option value="">Seleccione lista...</option>' +
                tipos.map(t => `<option value="${t.nombreId}">${t.nombre}</option>`).join('');

            // Seleccionar "Precio Minorista" por defecto
            let seleccionado = false;
            for (const option of listaPreciosSelect.options) {
                if (option.text.toLowerCase().includes('minorista')) {
                    listaPreciosSelect.value = option.value;
                    listaPrecioSeleccionada = parseInt(option.value);
                    nombrePrecioSeleccionado = option.text;
                    seleccionado = true;
                    break;
                }
            }
            // Si no encontró "Minorista", seleccionar el primero
            if (!seleccionado && tipos.length > 0) {
                listaPreciosSelect.value = tipos[0].nombreId;
                listaPrecioSeleccionada = tipos[0].nombreId;
                nombrePrecioSeleccionado = tipos[0].nombre;
            }
            precioInfo.textContent = `Mostrando precios: ${nombrePrecioSeleccionado}`;
        }
    } catch (error) {
        console.error('Error al cargar catálogos:', error);
        toastError('No se pudieron cargar los catálogos.');
    }
}

// ================== 2. SESIÓN DE CAJA ==================
async function verificarSesionCaja() {
    try {
        const cajas = await apiGet('/api/caja/cajas');
        if (!cajas || cajas.length === 0) {
            posSubtitle.textContent = 'No hay cajas configuradas.';
            cashClosedAlert.classList.remove('hidden');
            btnRegistrarVenta.disabled = true;
            return;
        }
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
        const productos = await apiGet(`/api/productos?texto=${encodeURIComponent(texto)}&conPrecios=true`);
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

    const precioSeleccionado = listaPrecioSeleccionada;
    const productosFiltrados = [];

    productos.forEach(p => {
        let precioUnitario = 0;
        let precioNombre = 'Sin precio';
        let tienePrecioSeleccionado = false;

        if (precioSeleccionado && p.precios && p.precios.length > 0) {
            const precioEncontrado = p.precios.find(pre => pre.nombreId === precioSeleccionado);
            if (precioEncontrado) {
                precioUnitario = Number(precioEncontrado.precio);
                precioNombre = precioEncontrado.nombrePrecio || 'Precio';
                tienePrecioSeleccionado = true;
            } else {
                // Si no tiene el precio seleccionado, NO mostrar el producto
                return;
            }
        } else if (p.precios && p.precios.length > 0) {
            const primerPrecio = p.precios[0];
            precioUnitario = Number(primerPrecio.precio);
            precioNombre = primerPrecio.nombrePrecio || 'Precio';
            tienePrecioSeleccionado = true;
        }

        // Solo agregar si tiene precio
        if (tienePrecioSeleccionado) {
            productosFiltrados.push({
                ...p,
                precioUnitario,
                precioNombre
            });
        }
    });

    if (productosFiltrados.length === 0) {
        productosLista.innerHTML = `<div class="col-span-2 text-center text-gray-400 py-10">
            <i class="bi bi-exclamation-triangle text-3xl mb-2 block"></i>
            Ningún producto tiene el precio "${nombrePrecioSeleccionado || 'seleccionado'}".
        </div>`;
        return;
    }

    productosLista.innerHTML = productosFiltrados.map(p => `
        <div class="border border-gray-100 rounded-lg p-3 hover:bg-amber-50 cursor-pointer transition flex justify-between items-center producto-item" 
             data-id="${p.productoId}" 
             data-precio="${p.precioUnitario}"
             data-nombreprecio="${p.precioNombre}">
            <div>
                <p class="font-bold text-sm text-gray-800">${p.nombre}</p>
                <p class="text-xs text-gray-500">Stock: ${p.stock || 0} | ${p.categoriaNombre || 'Sin categoría'}</p>
                <p class="text-sm font-mono font-bold text-amber-700">
                    S/ ${p.precioUnitario.toFixed(2)}
                    ${precioSeleccionado ? '' : '<span class="text-xs text-gray-400 font-normal ml-1">(' + p.precioNombre + ')</span>'}
                </p>
            </div>
            <button class="btn-agregar bg-amber-600 hover:bg-amber-700 text-white rounded-full w-8 h-8 flex items-center justify-center text-xl font-bold">
                <i class="bi bi-plus-lg"></i>
            </button>
        </div>
    `).join('');

    document.querySelectorAll('.btn-agregar').forEach(btn => {
        btn.addEventListener('click', (e) => {
            e.stopPropagation();
            const item = btn.closest('.producto-item');
            const id = parseInt(item.dataset.id);
            const precio = parseFloat(item.dataset.precio);
            const producto = productosEncontrados.find(p => p.productoId === id);
            if (producto) agregarAlCarrito(producto, precio);
        });
    });
    document.querySelectorAll('.producto-item').forEach(item => {
        item.addEventListener('click', () => {
            const id = parseInt(item.dataset.id);
            const precio = parseFloat(item.dataset.precio);
            const producto = productosEncontrados.find(p => p.productoId === id);
            if (producto) agregarAlCarrito(producto, precio);
        });
    });
}

// ================== 4. CARRITO ==================
function agregarAlCarrito(producto, precioUnitario) {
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
            precioUnitario: precioUnitario,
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
        vueltoDisplay.classList.add('hidden');
        inputPagoCon.value = '';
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
    if (!divPagoEfectivo.classList.contains('hidden')) {
        calcularVuelto();
    }
}

function eliminarItem(index) {
    carrito.splice(index, 1);
    renderizarCarrito();
}

function calcularTotales() {
    let subtotal = 0;
    carrito.forEach(item => subtotal += item.precioUnitario * item.cantidad);
    subtotalDisplay.textContent = `S/ ${subtotal.toFixed(2)}`;
    totalDisplay.textContent = `S/ ${subtotal.toFixed(2)}`;
}

// ================== 4.5. ACTUALIZAR PRECIOS EN CARRITO ==================
function actualizarPreciosCarrito() {
    if (carrito.length === 0 || !listaPrecioSeleccionada) return;

    // Para cada producto en el carrito, buscar el nuevo precio en los productosEncontrados
    const productosActualizados = [];
    let carritoModificado = false;

    carrito.forEach(item => {
        const productoCompleto = productosEncontrados.find(p => p.productoId === item.productoId);
        if (productoCompleto && productoCompleto.precios && productoCompleto.precios.length > 0) {
            const precioEncontrado = productoCompleto.precios.find(pre => pre.nombreId === listaPrecioSeleccionada);
            if (precioEncontrado) {
                // Actualizar el precio
                item.precioUnitario = Number(precioEncontrado.precio);
                productosActualizados.push(item);
            } else {
                // El producto ya no tiene este precio: eliminarlo del carrito
                carritoModificado = true;
                toastWarning(`El producto "${item.nombre}" se eliminó del carrito porque no tiene el precio "${nombrePrecioSeleccionado}".`);
            }
        } else {
            // Producto sin precios: eliminarlo
            carritoModificado = true;
            toastWarning(`El producto "${item.nombre}" se eliminó del carrito porque no tiene precios.`);
        }
    });

    if (carritoModificado) {
        carrito = productosActualizados;
        renderizarCarrito();
        toastInfo('Se actualizaron los precios del carrito.');
    } else {
        // Solo refrescar la vista del carrito si los precios cambiaron
        renderizarCarrito();
    }
}

// ================== 5. PAGO CON EFECTIVO ==================
function manejarCambioMetodoPago() {
    const selectedOption = metodoPagoSelect.options[metodoPagoSelect.selectedIndex];
    const nombreMetodo = selectedOption ? selectedOption.text.toLowerCase() : '';

    if (nombreMetodo.includes('efectivo')) {
        divPagoEfectivo.classList.remove('hidden');
        inputPagoCon.value = '';
        vueltoDisplay.classList.add('hidden');
        inputPagoCon.focus();
    } else {
        divPagoEfectivo.classList.add('hidden');
        vueltoDisplay.classList.add('hidden');
        inputPagoCon.value = '';
    }
}

function calcularVuelto() {
    const total = carrito.reduce((sum, item) => sum + (item.precioUnitario * item.cantidad), 0);
    const pago = parseFloat(inputPagoCon.value) || 0;
    const vuelto = pago - total;

    if (pago > 0 && vuelto >= 0) {
        vueltoMonto.textContent = `S/ ${vuelto.toFixed(2)}`;
        vueltoDisplay.classList.remove('hidden');
        // Cambiar estilo a verde (éxito)
        vueltoDisplay.querySelector('span').className = 'inline-flex items-center gap-1 bg-green-100 text-green-800 px-3 py-1 rounded-full text-xs font-medium';
    } else if (pago > 0 && vuelto < 0) {
        vueltoMonto.textContent = `Faltan S/ ${Math.abs(vuelto).toFixed(2)}`;
        vueltoDisplay.classList.remove('hidden');
        vueltoDisplay.querySelector('span').className = 'inline-flex items-center gap-1 bg-red-100 text-red-800 px-3 py-1 rounded-full text-xs font-medium';
    } else {
        vueltoDisplay.classList.add('hidden');
    }
}

// ================== 6. CLIENTE ==================
async function buscarClientes(texto) {
    try {
        const clientes = await apiGet(`/api/clientes?texto=${encodeURIComponent(texto)}`);
        if (clientes && clientes.length > 0) {
            renderizarResultadosClientes(clientes);
        } else {
            clienteResultados.innerHTML = `
                <div class="px-4 py-3 text-sm text-gray-500 text-center">
                    <i class="bi bi-emoji-frown mr-1"></i> No se encontraron clientes
                </div>
            `;
            clienteResultados.classList.remove('hidden');
        }
    } catch (error) {
        console.error('Error al buscar clientes:', error);
        clienteResultados.innerHTML = `
            <div class="px-4 py-3 text-sm text-red-500 text-center">
                <i class="bi bi-exclamation-triangle mr-1"></i> Error de conexión
            </div>
        `;
        clienteResultados.classList.remove('hidden');
    }
}

function renderizarResultadosClientes(clientes) {
    clienteResultados.innerHTML = clientes.map(c => {
        const nombre = c.persona ? `${c.persona.nombre} ${c.persona.apellido}` : 'Sin nombre';
        const doc = c.persona ? c.persona.numeroDocumento : 'S/D';
        return `
            <div class="resultado-cliente px-4 py-2 hover:bg-amber-50 cursor-pointer border-b border-gray-100 last:border-0 flex justify-between items-center"
                 data-clienteid="${c.clienteId}"
                 data-nombre="${nombre}">
                <div>
                    <span class="font-medium text-gray-800">${nombre}</span>
                    <span class="text-xs text-gray-400 ml-2">${doc}</span>
                </div>
                <i class="bi bi-check-circle text-gray-300 hover:text-amber-600"></i>
            </div>
        `;
    }).join('');

    clienteResultados.querySelectorAll('.resultado-cliente').forEach(el => {
        el.addEventListener('click', () => {
            const id = parseInt(el.dataset.clienteid);
            const nombre = el.dataset.nombre;
            seleccionarCliente(id, nombre);
        });
    });

    clienteResultados.classList.remove('hidden');
}

function seleccionarCliente(id, nombre) {
    clienteIdSeleccionado.value = id;
    clienteNombreDisplay.textContent = nombre;
    clienteSeleccionado.classList.remove('hidden');
    clienteSinRegistro.classList.add('hidden');
    clienteResultados.classList.add('hidden');
    inputBuscarCliente.value = '';
    toastSuccess(`Cliente seleccionado: ${nombre}`);
}

function seleccionarSinCliente() {
    clienteIdSeleccionado.value = '';
    clienteSeleccionado.classList.add('hidden');
    clienteSinRegistro.classList.remove('hidden');
    clienteResultados.classList.add('hidden');
    inputBuscarCliente.value = '';
    toastInfo('Venta sin cliente registrado (cliente general)');
}

// ================== 7. REGISTRAR VENTA ==================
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

    const selectedOption = metodoPagoSelect.options[metodoPagoSelect.selectedIndex];
    const nombreMetodo = selectedOption ? selectedOption.text.toLowerCase() : '';

    const total = carrito.reduce((sum, item) => sum + (item.precioUnitario * item.cantidad), 0);
    let vuelto = 0;
    let pago = 0;

    if (nombreMetodo.includes('efectivo')) {
        pago = parseFloat(inputPagoCon.value) || 0;
        if (pago < total) {
            toastWarning(`El monto pagado (S/ ${pago.toFixed(2)}) es menor al total (S/ ${total.toFixed(2)}).`);
            inputPagoCon.focus();
            return;
        }
        vuelto = pago - total;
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
    };

    btnRegistrarVenta.disabled = true;
    btnRegistrarVenta.innerHTML = '<i class="bi bi-arrow-repeat animate-spin"></i> Procesando...';

    try {
        const venta = await apiPost('/api/ventas', payload);
        ventaConfirmadaId.textContent = venta.ventaId;
        ventaConfirmadaTotal.textContent = `S/ ${total.toFixed(2)}`;

        if (nombreMetodo.includes('efectivo') && vuelto > 0) {
            if (divVueltoConfirmacion && vueltoConfirmacionMonto) {
                divVueltoConfirmacion.classList.remove('hidden');
                vueltoConfirmacionMonto.textContent = `S/ ${vuelto.toFixed(2)}`;
            }
        } else {
            if (divVueltoConfirmacion) divVueltoConfirmacion.classList.add('hidden');
        }

        modalVentaRegistrada.classList.remove('hidden');

        carrito = [];
        renderizarCarrito();

        clienteIdSeleccionado.value = '';
        clienteSeleccionado.classList.add('hidden');
        clienteSinRegistro.classList.add('hidden');
        inputBuscarCliente.value = '';

        inputPagoCon.value = '';
        vueltoDisplay.classList.add('hidden');
        divPagoEfectivo.classList.add('hidden');

        await buscarProductos(inputBuscarProducto.value);
        toastSuccess('Venta registrada exitosamente');
    } catch (error) {
        console.error('Error al registrar venta:', error);
        toastError(error.message || 'Error al procesar la venta. Verifica stock o caja.');
    } finally {
        btnRegistrarVenta.disabled = false;
        btnRegistrarVenta.innerHTML = '<i class="bi bi-cash-coin"></i> Registrar Venta';
    }
}

function escapeHtml(value) {
    return String(value ?? '')
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#039;');
}

async function cargarSurtidos() {
    try {
        const surtidos = await apiGet('/api/surtidos/disponibles');
        surtidoSelect.innerHTML = '<option value="">Seleccione un surtido...</option>' + (surtidos || []).map((surtido) => `<option value="${surtido.surtidoId}">${escapeHtml(surtido.nombre)} (${surtido.cantidadItems} items)</option>`).join('');
    } catch (error) {
        surtidoSelect.innerHTML = '<option value="">No se pudieron cargar surtidos</option>';
    }
}

async function solicitarSugerenciaSurtido() {
    const surtidoId = Number(surtidoSelect.value);
    const presupuesto = Number(surtidoBudgetInput.value);
    if (!surtidoId || !listaPrecioSeleccionada || !Number.isFinite(presupuesto) || presupuesto <= 0) {
        toastWarning('Seleccione un surtido, una lista de precios y un presupuesto mayor a cero.');
        return;
    }
    suggestBundleButton.disabled = true;
    try {
        sugerenciaSurtido = await apiPost(`/api/surtidos/${surtidoId}/sugerencia`, { presupuesto, nombrePrecioId: listaPrecioSeleccionada });
        renderizarSugerenciaSurtido();
    } catch (error) {
        bundleSuggestionPanel.classList.add('hidden');
        toastError(error.message || 'No se pudo generar el surtido.');
    } finally {
        suggestBundleButton.disabled = false;
    }
}

function renderizarSugerenciaSurtido() {
    const suggestion = sugerenciaSurtido;
    if (!suggestion) return;
    const items = suggestion.productos || [];
    bundleSuggestionPanel.innerHTML = `<div class="flex flex-col gap-3 sm:flex-row sm:items-start sm:justify-between"><div><p class="font-semibold text-gray-900">${escapeHtml(suggestion.surtido?.nombre || 'Surtido sugerido')}</p><p class="mt-1 text-sm ${suggestion.cumplePresupuesto ? 'text-emerald-700' : 'text-amber-700'}">${escapeHtml(suggestion.mensaje || '')}</p></div><div class="text-left sm:text-right"><p class="font-mono font-bold text-amber-700">S/ ${Number(suggestion.total || 0).toFixed(2)}</p><p class="text-xs text-gray-500">Presupuesto: S/ ${Number(suggestion.presupuesto || 0).toFixed(2)}</p></div></div><div class="mt-3 divide-y divide-amber-100 border-y border-amber-100">${items.map((item) => `<div class="flex items-center justify-between gap-3 py-2 text-sm"><span class="min-w-0 truncate text-gray-800">${escapeHtml(item.productoNombre)} <span class="text-gray-500">x${item.cantidad}</span></span><span class="font-mono text-gray-700">S/ ${Number(item.subtotal || 0).toFixed(2)}</span></div>`).join('')}</div><div class="mt-3 flex justify-end"><button id="addBundleSuggestionButton" type="button" class="inline-flex h-9 items-center gap-2 rounded-md bg-gray-900 px-3 text-sm font-semibold text-white transition hover:bg-gray-800"><i class="bi bi-cart-plus"></i> Agregar al carrito</button></div>`;
    bundleSuggestionPanel.classList.remove('hidden');
    document.getElementById('addBundleSuggestionButton').addEventListener('click', agregarSugerenciaAlCarrito);
}

function agregarSugerenciaAlCarrito() {
    if (!sugerenciaSurtido) return;
    let agregados = 0;
    for (const item of sugerenciaSurtido.productos || []) {
        const existente = carrito.find((line) => line.productoId === item.productoId);
        const cantidadActual = existente ? existente.cantidad : 0;
        const cantidadAgregar = Math.max(0, Math.min(Number(item.cantidad || 0), Number(item.stock || 0) - cantidadActual));
        if (!cantidadAgregar) continue;
        if (existente) {
            existente.cantidad += cantidadAgregar;
            existente.precioUnitario = Number(item.precioUnitario);
        } else {
            carrito.push({ productoId: item.productoId, nombre: item.productoNombre, precioUnitario: Number(item.precioUnitario), cantidad: cantidadAgregar, stock: Number(item.stock || 0) });
        }
        agregados += cantidadAgregar;
    }
    if (!agregados) { toastWarning('No se pudo agregar el surtido porque no hay stock disponible.'); return; }
    renderizarCarrito();
    bundleSuggestionPanel.classList.add('hidden');
    toastSuccess(`Se agregaron ${agregados} item${agregados === 1 ? '' : 's'} al carrito.`);
}
