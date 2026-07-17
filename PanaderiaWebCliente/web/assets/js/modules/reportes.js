import { apiGet } from '../core/api.js';

document.addEventListener('DOMContentLoaded', () => {
    // Carga inicial: todas las ventas del día actual
    cargarReporte('/api/reportes/ventas');

    // Evento para filtrar por rango
    document.getElementById('btnFiltrar').addEventListener('click', () => {
        const inicio = document.getElementById('fechaInicio').value;
        const fin = document.getElementById('fechaFin').value;
        
        if (inicio && fin) {
            cargarReporte(`/api/reportes/ventas/rango?fechaInicio=${inicio}&fechaFin=${fin}`);
        } else {
            alert("Por favor selecciona ambas fechas para filtrar.");
        }
    });
});

async function cargarReporte(url) {
    const tbody = document.getElementById('reportTableBody');
    tbody.innerHTML = '<tr><td colspan="6" class="py-4 text-center">Cargando...</td></tr>';
    
    try {
        const reportes = await apiGet(url);
        
        if (reportes.length === 0) {
            tbody.innerHTML = '<tr><td colspan="6" class="py-4 text-center text-stone-500">No hay ventas registradas en este periodo.</td></tr>';
            return;
        }

        tbody.innerHTML = reportes.map(r => `
            <tr class="hover:bg-stone-50 transition border-b border-stone-100">
                <td class="py-3 px-4 text-stone-600">${r.fecha}</td>
                <td class="py-3 px-4 font-medium">${r.clienteNombre}</td>
                <td class="py-3 px-4 text-stone-600">${r.trabajadorNombre}</td>
                <td class="py-3 px-4 text-stone-600">${r.metodoPagoNombre}</td>
                <td class="py-3 px-4 text-stone-600">${r.comprobanteNombre}</td>
                <td class="py-3 px-4 text-right font-black text-stone-900">S/ ${parseFloat(r.montoTotal).toFixed(2)}</td>
            </tr>
        `).join('');
    } catch (e) {
        console.error("Error al cargar reportes:", e);
        tbody.innerHTML = '<tr><td colspan="6" class="py-4 text-center text-red-500">Error al cargar los datos.</td></tr>';
    }
}