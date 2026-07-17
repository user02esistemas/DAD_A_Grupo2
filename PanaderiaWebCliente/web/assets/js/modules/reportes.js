import { apiGet } from '../core/api.js';

document.addEventListener('DOMContentLoaded', () => {
    cargarReporte('/api/reportes/ventas');

    document.getElementById('btnFiltrar').addEventListener('click', () => {
        const inicio = document.getElementById('fechaInicio').value;
        const fin = document.getElementById('fechaFin').value;

        if (!inicio || !fin) {
            alert('Por favor selecciona ambas fechas para filtrar.');
            return;
        }
        if (inicio > fin) {
            alert('La fecha de inicio no puede ser posterior a la fecha de fin.');
            return;
        }
        cargarReporte(`/api/reportes/ventas/rango?fechaInicio=${encodeURIComponent(inicio)}&fechaFin=${encodeURIComponent(fin)}`);
    });
});

async function cargarReporte(url) {
    const tbody = document.getElementById('reportTableBody');
    mostrarMensaje(tbody, 'Cargando...');

    try {
        const reportes = await apiGet(url);
        if (reportes.length === 0) {
            mostrarMensaje(tbody, 'No hay ventas registradas en este periodo.');
            return;
        }

        tbody.replaceChildren();
        reportes.forEach((reporte) => {
            const fila = document.createElement('tr');
            fila.className = 'hover:bg-stone-50 transition border-b border-stone-100';
            agregarCelda(fila, reporte.fecha, 'py-3 px-4 text-stone-600');
            agregarCelda(fila, reporte.clienteNombre, 'py-3 px-4 font-medium');
            agregarCelda(fila, reporte.trabajadorNombre, 'py-3 px-4 text-stone-600');
            agregarCelda(fila, reporte.metodoPagoNombre, 'py-3 px-4 text-stone-600');
            agregarCelda(fila, reporte.comprobanteNombre, 'py-3 px-4 text-stone-600');
            agregarCelda(fila, formatMonto(reporte.montoTotal), 'py-3 px-4 text-right font-black text-stone-900');
            tbody.appendChild(fila);
        });
    } catch (error) {
        console.error('Error al cargar reportes:', error);
        mostrarMensaje(tbody, 'Error al cargar los datos.');
    }
}

function agregarCelda(fila, valor, clase) {
    const celda = document.createElement('td');
    celda.className = clase;
    celda.textContent = valor == null || valor === '' ? '-' : valor;
    fila.appendChild(celda);
}

function mostrarMensaje(tbody, mensaje) {
    const fila = document.createElement('tr');
    const celda = document.createElement('td');
    celda.colSpan = 6;
    celda.className = 'py-4 text-center text-stone-500';
    celda.textContent = mensaje;
    fila.appendChild(celda);
    tbody.replaceChildren(fila);
}

function formatMonto(value) {
    const monto = Number(value);
    return `S/ ${Number.isFinite(monto) ? monto.toFixed(2) : '0.00'}`;
}
