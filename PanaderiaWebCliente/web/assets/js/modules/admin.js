import { apiGet } from '../core/api.js';
import { hasPermission } from '../core/permissions.js';

document.addEventListener('DOMContentLoaded', () => {
    cargarResumenAdmin();
});

async function cargarResumenAdmin() {
    const puedeListarUsuarios = hasPermission('usuarios.listar');
    const puedeListarRoles = hasPermission('roles.listar');
    const tbody = document.getElementById('adminUsersTableBody');

    if (!puedeListarUsuarios) {
        mostrarMensaje(tbody, 'No tiene permiso para listar usuarios.');
    }

    try {
        const usuarios = puedeListarUsuarios ? await apiGet('/api/usuarios') : null;
        if (usuarios !== null) {
            document.getElementById('txtTotalUsuarios').textContent = usuarios.length;
            renderUsuarios(tbody, usuarios);
        } else {
            document.getElementById('txtTotalUsuarios').textContent = '-';
        }
    } catch (error) {
        console.error('Error al cargar usuarios de administración:', error);
        document.getElementById('txtTotalUsuarios').textContent = '-';
        mostrarMensaje(tbody, 'Error al cargar usuarios de administración.');
    }

    try {
        const roles = puedeListarRoles ? await apiGet('/api/roles') : null;
        document.getElementById('txtTotalRoles').textContent = roles === null
            ? '-'
            : roles.filter((rol) => rol.activo).length;
    } catch (error) {
        console.error('Error al cargar roles de administración:', error);
        document.getElementById('txtTotalRoles').textContent = '-';
    }
}

function renderUsuarios(tbody, usuarios) {
    if (usuarios.length === 0) {
        mostrarMensaje(tbody, 'No hay usuarios registrados.');
        return;
    }

    tbody.replaceChildren();
    usuarios.forEach((usuario) => {
        const fila = document.createElement('tr');
        fila.className = 'hover:bg-stone-50 transition border-b border-stone-100 text-sm';
        agregarCelda(fila, usuario.nombreUsuario, 'py-3 px-4 font-bold text-stone-800');
        agregarCelda(fila, usuario.personaNombre, 'py-3 px-4');

        const roles = Array.isArray(usuario.roles) && usuario.roles.length > 0
            ? usuario.roles.join(', ')
            : 'Sin rol';
        agregarCelda(fila, roles, 'py-3 px-4');

        const estado = document.createElement('td');
        estado.className = 'py-3 px-4';
        const etiqueta = document.createElement('span');
        etiqueta.className = usuario.activo
            ? 'text-xs px-2.5 py-0.5 rounded-full font-semibold bg-green-100 text-green-800'
            : 'text-xs px-2.5 py-0.5 rounded-full font-semibold bg-red-100 text-red-800';
        etiqueta.textContent = usuario.activo ? 'Activo' : 'Inactivo';
        estado.appendChild(etiqueta);
        fila.appendChild(estado);
        tbody.appendChild(fila);
    });
}

function agregarCelda(fila, valor, clase) {
    const celda = document.createElement('td');
    celda.className = clase;
    celda.textContent = valor || '-';
    fila.appendChild(celda);
}

function mostrarMensaje(tbody, mensaje) {
    const fila = document.createElement('tr');
    const celda = document.createElement('td');
    celda.colSpan = 4;
    celda.className = 'py-4 text-center text-stone-500';
    celda.textContent = mensaje;
    fila.appendChild(celda);
    tbody.replaceChildren(fila);
}
