/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */
import { apiGet } from '../core/api.js';
import { toastError } from '../core/toast.js';

const tablaBody = document.getElementById('tablaVentasBody');
const btnAnterior = document.getElementById('btnAnterior');
const btnSiguiente = document.getElementById('btnSiguiente');
const spanPagina = document.getElementById('paginaActual');
const spanInicio = document.getElementById('inicioRegistros');
const spanFin = document.getElementById('finRegistros');
const spanTotal = document.getElementById('totalRegistros');
const formFiltros = document.getElementById('formFiltros');
const fechaInicio = document.getElementById('fechaInicio');
const fechaFin = document.getElementById('fechaFin');
const btnLimpiar = document.getElementById('btnLimpiarFiltros');
const modalDetalle = document.getElementById('modalDetalleVenta');
const btnCerrarDetalle = document.getElementById('btnCerrarDetalle');

let todasLasVentas = [];
let paginaActual = 1;
const tamanioPagina = 10;

document.addEventListener('DOMContentLoaded', () => {
    cargarVentas();
    formFiltros.addEventListener('submit', (e) => { e.preventDefault(); cargarVentas(); });
    btnLimpiar.addEventListener('click', () => { fechaInicio.value = ''; fechaFin.value = ''; cargarVentas(); });
    btnAnterior.addEventListener('click', () => { if (paginaActual > 1) { paginaActual--; renderizarPagina(); } });
    btnSiguiente.addEventListener('click', () => {
        const totalPag = Math.ceil(todasLasVentas.length / tamanioPagina);
        if (paginaActual < totalPag) { paginaActual++; renderizarPagina(); }
    });
    btnCerrarDetalle.addEventListener('click', () => modalDetalle.classList.add('hidden'));
    window.addEventListener('click', (e) => { if (e.target === modalDetalle) modalDetalle.classList.add('hidden'); });
});

async function cargarVentas() {
    tablaBody.innerHTML = `<tr><td colspan="7" class="p-8 text-center text-gray-400"><div class="animate-spin rounded-full h-8 w-8 border-b-2 border-amber-600 mx-auto"></div><span class="block mt-2">Cargando...</span></td></tr>`;
    try {
        let url = '/api/ventas';
        const params = new URLSearchParams();
        if (fechaInicio.value) params.append('fechaInicio', fechaInicio.value);
        if (fechaFin.value) params.append('fechaFin', fechaFin.value);
        if (params.toString()) url += '?' + params.toString();

        todasLasVentas = await apiGet(url) || [];
        paginaActual = 1;
        renderizarPagina();
    } catch (error) {
        toastError('Error al cargar ventas.');
        tablaBody.innerHTML = `<tr><td colspan="7" class="p-8 text-center text-red-500"><i class="bi bi-exclamation-triangle"></i> Error de conexión.</td></tr>`;
    }
}

function renderizarPagina() {
    const total = todasLasVentas.length;
    const totalPag = Math.ceil(total / tamanioPagina) || 1;
    const inicio = (paginaActual - 1) * tamanioPagina;
    const fin = Math.min(inicio + tamanioPagina, total);
    const paginaVentas = todasLasVentas.slice(inicio, fin);

    if (total === 0) {
        tablaBody.innerHTML = `<tr><td colspan="7" class="p-8 text-center text-gray-400"><i class="bi bi-receipt text-3xl block mb-2"></i>No hay ventas registradas.</td></tr>`;
        actualizarPaginacion(0, 0, 0, 1, 1);
        return;
    }

    tablaBody.innerHTML = paginaVentas.map(v => `
        <tr class="hover:bg-gray-50 transition cursor-pointer" data-id="${v.ventaId}">
            <td class="p-4 font-bold text-gray-900">#${v.ventaId}</td>
            <td class="p-4">${v.fecha ? new Date(v.fecha).toLocaleString('es-PE') : '-'}</td>
            <td class="p-4">${v.clienteNombre || 'Sin cliente'}</td>
            <td class="p-4">${v.trabajadorNombre || '-'}</td>
            <td class="p-4">${v.metodoPagoNombre || '-'}</td>
            <td class="p-4 text-right font-mono font-bold text-amber-700">S/ ${Number(v.montoTotal).toFixed(2)}</td>
            <td class="p-4 text-center">
                <button class="btn-ver-detalle bg-amber-100 hover:bg-amber-200 text-amber-800 px-3 py-1 rounded-lg text-xs font-bold transition" data-id="${v.ventaId}">
                    <i class="bi bi-eye"></i> Ver
                </button>
            </td>
        </tr>
    `).join('');

    document.querySelectorAll('.btn-ver-detalle').forEach(btn => {
        btn.addEventListener('click', (e) => { e.stopPropagation(); verDetalle(parseInt(btn.dataset.id)); });
    });
    document.querySelectorAll('#tablaVentasBody tr[data-id]').forEach(row => {
        row.addEventListener('click', () => verDetalle(parseInt(row.dataset.id)));
    });

    actualizarPaginacion(inicio + 1, fin, total, paginaActual, totalPag);
}

function actualizarPaginacion(inicio, fin, total, actual, totalPag) {
    spanInicio.textContent = inicio || 0;
    spanFin.textContent = fin || 0;
    spanTotal.textContent = total || 0;
    spanPagina.textContent = actual;
    btnAnterior.disabled = actual <= 1;
    btnSiguiente.disabled = actual >= totalPag;
}

async function verDetalle(id) {
    try {
        const venta = await apiGet(`/api/ventas/${id}`);
        if (!venta) { toastError('Venta no encontrada'); return; }
        document.getElementById('detalleVentaId').textContent = venta.ventaId;
        document.getElementById('detalleFecha').textContent = venta.fecha ? new Date(venta.fecha).toLocaleString('es-PE') : '-';
        document.getElementById('detalleTotal').textContent = `S/ ${Number(venta.montoTotal).toFixed(2)}`;
        document.getElementById('detalleCliente').textContent = venta.clienteNombre || 'Sin cliente';
        document.getElementById('detalleTrabajador').textContent = venta.trabajadorNombre || '-';
        document.getElementById('detalleMetodoPago').textContent = venta.metodoPagoNombre || '-';
        document.getElementById('detalleComprobante').textContent = venta.comprobanteNombre || '-';
        document.getElementById('detalleCaja').textContent = venta.cajaNombre || '-';

        // Detalle productos
        const detalles = await apiGet(`/api/ventas/${id}/detalle`) || [];
        const tbody = document.getElementById('detalleProductosBody');
        if (detalles.length === 0) {
            tbody.innerHTML = '<tr><td colspan="4" class="p-2 text-center text-gray-400">Sin productos</td></tr>';
        } else {
            tbody.innerHTML = detalles.map(d => `
                <tr class="border-t border-gray-100">
                    <td class="p-2">${d.productoNombre || 'Producto #' + d.productoId}</td>
                    <td class="p-2 text-right">${d.cantidad}</td>
                    <td class="p-2 text-right">S/ ${Number(d.precioUnitario).toFixed(2)}</td>
                    <td class="p-2 text-right font-bold">S/ ${Number(d.subtotal).toFixed(2)}</td>
                </tr>
            `).join('');
        }
        modalDetalle.classList.remove('hidden');
    } catch (error) {
        toastError('Error al cargar detalle.');
    }
}

