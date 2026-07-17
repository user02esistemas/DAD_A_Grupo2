import { apiGet } from '../core/api.js';

document.addEventListener('DOMContentLoaded', async () => {
    try {
        // Cargar resumen de administración (usuarios y roles)
        cargarResumenAdmin();
    } catch (error) {
        console.error("Error al inicializar panel de administración:", error);
    }
});

async function cargarResumenAdmin() {
    try {
        // Asumiendo que tienes endpoints para listar usuarios y roles en tu SeguridadController
        const usuarios = await apiGet('/api/usuarios'); 
        const tbody = document.getElementById('adminUsersTableBody');
        
        document.getElementById('txtTotalUsuarios').textContent = usuarios.length;
        
        if (usuarios.length === 0) {
            tbody.innerHTML = '<tr><td colspan="4" class="py-4 text-center text-stone-500">No hay usuarios registrados.</td></tr>';
            return;
        }

        tbody.innerHTML = usuarios.map(u => `
            <tr class="hover:bg-stone-50 transition border-b border-stone-100 text-sm">
                <td class="py-3 px-4 font-bold text-stone-800">${u.nombreUsuario}</td>
                <td class="py-3 px-4">${u.persona ? u.persona.nombre + ' ' + u.persona.apellido : 'Sin vincular'}</td>
                <td class="py-3 px-4">
                    <span class="bg-amber-100 text-amber-800 text-xs px-2.5 py-0.5 rounded-full font-semibold">
                        ${u.rolNombre || 'USUARIO'}
                    </span>
                </td>
                <td class="py-3 px-4">
                    <span class="text-xs px-2.5 py-0.5 rounded-full font-semibold ${u.activo ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'}">
                        ${u.activo ? 'Activo' : 'Inactivo'}
                    </span>
                </td>
            </tr>
        `).join('');

    } catch (e) {
        console.error("Error al cargar resumen de administración:", e);
        document.getElementById('adminUsersTableBody').innerHTML = '<tr><td colspan="4" class="py-4 text-center text-red-500">Error al cargar usuarios de administración.</td></tr>';
    }
}