import { apiFetch } from '../core/api.js';

document.addEventListener('DOMContentLoaded', async () => {
    try {
        const data = await apiFetch('/api/reportes/ventas');
        const tbody = document.getElementById('reportTableBody');
        tbody.innerHTML = data.map(v => `
            <tr class="border-b">
                <td class="py-2">${v.fecha}</td>
                <td class="py-2">S/ ${v.total}</td>
            </tr>
        `).join('');
    } catch (e) {
        console.error("Error al cargar reportes", e);
    }
});