// Importaciones
import { apiGet, apiPost, apiPut, apiDelete } from '../core/api.js';
import { applyPermissionVisibility, hasPermission } from '../core/permissions.js';
import { toastSuccess, toastError, toastWarning } from '../core/toast.js'; // ← Cambio: importar funciones específicas

// Elementos del DOM
const tablaClientesBody = document.getElementById('tablaClientesBody');
const btnNuevoCliente = document.getElementById('btnNuevoCliente');
const modalCliente = document.getElementById('modalCliente');
const modalTitulo = document.getElementById('modalTitulo');
const btnCerrarModal = document.getElementById('btnCerrarModal');
const btnCancelarForm = document.getElementById('btnCancelarForm');
const formCliente = document.getElementById('formCliente');
const formBusqueda = document.getElementById('formBusqueda');
const inputBuscar = document.getElementById('inputBuscar');
const selectTipoDoc = document.getElementById('tipoDocumentoId');

// Campos del Formulario
const txtClienteId = document.getElementById('clienteId');
const txtPersonaId = document.getElementById('personaId');
const txtNombre = document.getElementById('nombre');
const txtApellido = document.getElementById('apellido');
const txtNumeroDocumento = document.getElementById('numeroDocumento');
const txtEmail = document.getElementById('email');
const txtTelefono = document.getElementById('telefono');
const txtDireccion = document.getElementById('direccion');

// Elementos de paginación
const btnAnterior = document.getElementById('btnAnterior');
const btnSiguiente = document.getElementById('btnSiguiente');
const spanPaginaActual = document.getElementById('paginaActual');
const spanInicio = document.getElementById('inicioRegistros');
const spanFin = document.getElementById('finRegistros');
const spanTotal = document.getElementById('totalRegistros');

// === ESTADO GLOBAL ===
let tiposDocumento = [];
let todosLosClientes = [];
let paginaActual = 1;
const tamanioPagina = 5;

document.addEventListener('DOMContentLoaded', async () => {
    applyPermissionVisibility();

    if (btnNuevoCliente && hasPermission('clientes.crear')) {
        btnNuevoCliente.classList.remove('hidden', 'is-hidden-by-permission');
    }

    await cargarTiposDocumento();
    await listarClientes();

    // Eventos
    if (btnNuevoCliente) {
        btnNuevoCliente.addEventListener('click', () => abrirModal());
    }
    if (btnCerrarModal) {
        btnCerrarModal.addEventListener('click', cerrarModal);
    }
    if (btnCancelarForm) {
        btnCancelarForm.addEventListener('click', cerrarModal);
    }
    if (formCliente) {
        formCliente.addEventListener('submit', guardarCliente);
    }
    if (formBusqueda) {
        formBusqueda.addEventListener('submit', (e) => {
            e.preventDefault();
            if (inputBuscar) {
                paginaActual = 1;
                listarClientes(inputBuscar.value);
            }
        });
    }
    if (btnAnterior) {
        btnAnterior.addEventListener('click', () => {
            if (paginaActual > 1) {
                paginaActual--;
                renderizarPagina();
            }
        });
    }
    if (btnSiguiente) {
        btnSiguiente.addEventListener('click', () => {
            const totalPaginas = Math.ceil(todosLosClientes.length / tamanioPagina);
            if (paginaActual < totalPaginas) {
                paginaActual++;
                renderizarPagina();
            }
        });
    }
});

// === FUNCIÓN PARA CARGAR TIPOS DE DOCUMENTO ===
async function cargarTiposDocumento() {
    if (!selectTipoDoc) return;
    try {
        const tipos = await apiGet('/api/catalogos/tipos-documento');
        if (tipos && tipos.length > 0) {
            tiposDocumento = tipos;
            selectTipoDoc.innerHTML = '<option value="">Seleccione...</option>' +
                tipos.map(t => `<option value="${t.tipoDocumentoId}">${t.nombre}</option>`).join('');
        }
    } catch (error) {
        console.error('Error al cargar tipos de documento:', error);
        toastError('No se pudo cargar la lista de documentos');
    }
}

// === LISTAR CLIENTES ===
async function listarClientes(busqueda = '') {
    if (!tablaClientesBody) return;

    tablaClientesBody.innerHTML = `
        <tr>
            <td colspan="5" class="p-8 text-center text-gray-400">
                <div class="flex flex-col items-center gap-2">
                    <div class="animate-spin rounded-full h-8 w-8 border-b-2 border-amber-600"></div>
                    <span>Cargando clientes...</span>
                </div>
            </td>
        </tr>
    `;

    try {
        const endpoint = busqueda ? `/api/clientes?texto=${encodeURIComponent(busqueda)}` : '/api/clientes';
        const respuesta = await apiGet(endpoint);

        if (Array.isArray(respuesta)) {
            todosLosClientes = respuesta;
        } else if (respuesta && typeof respuesta === 'object' && Array.isArray(respuesta.data)) {
            todosLosClientes = respuesta.data;
        } else {
            todosLosClientes = [];
        }

        paginaActual = 1;
        renderizarPagina();
    } catch (error) {
        console.error('Error al listar clientes:', error);
        tablaClientesBody.innerHTML = `
            <tr>
                <td colspan="5" class="p-8 text-center text-red-500">
                    <i class="bi bi-exclamation-triangle-fill text-3xl mb-2 block"></i>
                    Error de conexión al cargar clientes.
                </td>
            </tr>
        `;
        if (btnAnterior) btnAnterior.style.display = 'none';
        if (btnSiguiente) btnSiguiente.style.display = 'none';
    }
}

// === RENDERIZAR PÁGINA ===
function renderizarPagina() {
    const total = todosLosClientes.length;
    const totalPaginas = Math.ceil(total / tamanioPagina) || 1;
    const inicio = (paginaActual - 1) * tamanioPagina;
    const fin = Math.min(inicio + tamanioPagina, total);
    const paginaClientes = todosLosClientes.slice(inicio, fin);

    if (total === 0) {
        tablaClientesBody.innerHTML = `
            <tr>
                <td colspan="5" class="p-8 text-center text-gray-400">
                    <i class="bi bi-people text-3xl mb-2 block"></i>
                    No se encontraron clientes registrados.
                </td>
            </tr>
        `;
        actualizarPaginacion(0, 0, 0, 1, 1);
        return;
    }

    renderizarTabla(paginaClientes);
    actualizarPaginacion(inicio + 1, fin, total, paginaActual, totalPaginas);
}

function actualizarPaginacion(inicio, fin, total, actual, totalPaginas) {
    if (spanInicio) spanInicio.textContent = inicio;
    if (spanFin) spanFin.textContent = fin;
    if (spanTotal) spanTotal.textContent = total;
    if (spanPaginaActual) spanPaginaActual.textContent = actual;
    if (btnAnterior) btnAnterior.disabled = actual <= 1;
    if (btnSiguiente) btnSiguiente.disabled = actual >= totalPaginas;
}

// === RENDERIZAR TABLA ===
function renderizarTabla(clientes) {
    if (!tablaClientesBody) return;
    tablaClientesBody.innerHTML = '';

    clientes.forEach(c => {
        const p = c.persona || c;
        const fila = document.createElement('tr');
        fila.className = "hover:bg-gray-50 transition border-b border-gray-100";

        const nombreCompleto = `${p.nombre || ''} ${p.apellido || ''}`.trim() || 'Sin Nombre';
        let fechaRegistro = 'Sin Fecha';
        if (c.createdAt) {
            try {
                fechaRegistro = c.createdAt.includes('T') ? c.createdAt.split('T')[0] : c.createdAt;
            } catch (e) {
                fechaRegistro = c.createdAt;
            }
        }

        fila.innerHTML = `
            <td class="p-4">
                <div class="font-semibold text-gray-900">${nombreCompleto}</div>
                <div class="text-xs text-gray-400">ID Cliente: ${c.clienteId} | Registrado: ${fechaRegistro}</div>
            </td>
            <td class="p-4">
                <span class="px-2 py-1 bg-gray-100 text-gray-600 rounded text-xs font-medium mr-1">
                    ${p.tipoDocumentoNombre || 'DNI'}
                </span>
                <span class="text-gray-600">${p.numeroDocumento || 'S/D'}</span>
            </td>
            <td class="p-4">
                <div class="text-gray-700">${p.email || 'Sin correo'}</div>
                <div class="text-xs text-gray-400">${p.telefono || 'Sin teléfono'}</div>
            </td>
            <td class="p-4 text-gray-600 max-w-xs truncate" title="${p.direccion || ''}">
                ${p.direccion || 'Sin dirección'}
            </td>
            <td class="p-4 text-right">
                <div class="inline-flex gap-2">
                    <button class="btn-editar text-amber-600 hover:text-amber-800 p-1 rounded hover:bg-amber-50 transition"
                            data-id="${c.clienteId}"
                            data-permission="clientes.editar"
                            title="Editar">
                        <i class="bi bi-pencil-square text-lg"></i>
                    </button>
                    <button class="btn-eliminar text-red-600 hover:text-red-800 p-1 rounded hover:bg-red-50 transition"
                            data-id="${c.clienteId}"
                            data-permission="clientes.eliminar"
                            title="Eliminar">
                        <i class="bi bi-trash text-lg"></i>
                    </button>
                </div>
            </td>
        `;

        fila.querySelector('.btn-editar')?.addEventListener('click', () => editarCliente(c.clienteId));
        fila.querySelector('.btn-eliminar')?.addEventListener('click', () => eliminarCliente(c.clienteId));
        tablaClientesBody.appendChild(fila);
    });

    applyPermissionVisibility();
}

// === MODAL Y CRUD ===
function abrirModal(datos = null) {
    if (!formCliente || !modalCliente) return;
    formCliente.reset();
    if (datos) {
        modalTitulo.textContent = 'Modificar Cliente';
        txtClienteId.value = datos.clienteId;
        txtPersonaId.value = datos.personaId;
        txtNombre.value = datos.persona.nombre;
        txtApellido.value = datos.persona.apellido;
        selectTipoDoc.value = datos.persona.tipoDocumentoId;
        txtNumeroDocumento.value = datos.persona.numeroDocumento;
        txtEmail.value = datos.persona.email || '';
        txtTelefono.value = datos.persona.telefono || '';
        txtDireccion.value = datos.persona.direccion || '';
    } else {
        modalTitulo.textContent = 'Registrar Cliente';
        txtClienteId.value = '';
        txtPersonaId.value = '';
    }
    modalCliente.classList.remove('hidden');
}

function cerrarModal() {
    modalCliente.classList.add('hidden');
    formCliente.reset();
}

// === GUARDAR CLIENTE CON VALIDACIONES (CORREGIDO) ===
async function guardarCliente(e) {
    e.preventDefault();

    const id = txtClienteId?.value;

    // Obtener valores
    const nombre = txtNombre?.value.trim();
    const apellido = txtApellido?.value.trim();
    const tipoDocumentoId = parseInt(selectTipoDoc?.value);
    const numeroDocumento = txtNumeroDocumento?.value.trim();
    const email = txtEmail?.value.trim() || null;
    const telefono = txtTelefono?.value.trim() || null;
    const direccion = txtDireccion?.value.trim() || null;

    // === VALIDACIONES ===

    // 1. Campos obligatorios
    if (!nombre || !apellido || !tipoDocumentoId || !numeroDocumento) {
        toastWarning('Todos los campos marcados con * son obligatorios.');
        return;
    }

    // 2. Buscar el tipo de documento seleccionado
    const tipoSeleccionado = tiposDocumento.find(t => t.tipoDocumentoId === tipoDocumentoId);
    if (!tipoSeleccionado) {
        toastWarning('Seleccione un tipo de documento válido.');
        return;
    }

    const nombreTipo = tipoSeleccionado.nombre; // Ej: "DNI", "RUC", "Carnet" (usa el nombre real de tu BD)

    // Validar que solo contenga números
    if (!/^\d+$/.test(numeroDocumento)) {
        toastWarning('El número de documento solo debe contener dígitos.');
        return;
    }

    // Diferencia entre DNI y RUC
    if (nombreTipo === 'DNI' && numeroDocumento.length !== 8) {
        toastWarning('El DNI debe tener exactamente 8 dígitos.');
        return;
    }

    if (nombreTipo === 'RUC' && numeroDocumento.length !== 11) {
        toastWarning('El RUC debe tener exactamente 11 dígitos.');
        return;
    }

    // 3. Validar teléfono (opcional)
    if (telefono) {
        if (!/^\d+$/.test(telefono)) {
            toastWarning('El teléfono solo debe contener dígitos.');
            return;
        }
        if (telefono.length !== 9) {
            toastWarning('El teléfono debe tener 9 dígitos.');
            return;
        }
        if (!telefono.startsWith('9')) {
            toastWarning('El teléfono debe empezar con el dígito 9 (celular).');
            return;
        }
    }

    // 4. Validar email (opcional)
    if (email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
        toastWarning('Ingrese un correo electrónico válido.');
        return;
    }

    // === CONSTRUIR PAYLOAD ===
    const payload = {
        nombre,
        apellido,
        tipoDocumentoId,
        numeroDocumento,
        email,
        telefono,
        direccion
    };

    try {
        if (id) {
            payload.personaId = parseInt(txtPersonaId?.value);
            await apiPut(`/api/clientes/${id}`, payload);
        } else {
            await apiPost('/api/clientes', payload);
        }
        toastSuccess(id ? 'Cliente actualizado exitosamente' : 'Cliente registrado exitosamente');
        cerrarModal();
        await listarClientes(inputBuscar ? inputBuscar.value : '');
    } catch (error) {
        console.error('Error al guardar cliente:', error);
        toastError(error.message || 'Error de comunicación con el servidor');
    }
}

// === EDITAR CLIENTE ===
async function editarCliente(id) {
    try {
        const cliente = await apiGet(`/api/clientes/${id}`);
        abrirModal(cliente);
    } catch (error) {
        console.error('Error al cargar datos:', error);
        toastError(error.message || 'Error de conexión');
    }
}

// === ELIMINAR CLIENTE ===
async function eliminarCliente(id) {
    // Mostrar modal de confirmación estilizado
    const result = await Swal.fire({
        title: '¿Eliminar cliente?',
        html: `
            <p class="text-gray-600">Esta acción <strong>no se puede deshacer</strong>.</p>
            <p class="text-gray-500 text-sm mt-2">El cliente será desactivado del sistema.</p>
        `,
        icon: 'warning',
        showCancelButton: true,
        confirmButtonColor: '#dc2626', // rojo
        cancelButtonColor: '#6b7280', // gris
        confirmButtonText: 'Sí, eliminar',
        cancelButtonText: 'Cancelar',
        reverseButtons: true,
        customClass: {
            popup: 'rounded-xl shadow-2xl',
            title: 'text-xl font-bold text-gray-900',
            confirmButton: 'px-4 py-2 rounded-lg font-medium transition hover:bg-red-700',
            cancelButton: 'px-4 py-2 rounded-lg font-medium transition hover:bg-gray-600',
            icon: 'border-0'
        }
    });

    // Si confirma, proceder con la eliminación
    if (result.isConfirmed) {
        try {
            await apiDelete(`/api/clientes/${id}`);
            toastSuccess('Cliente eliminado correctamente');
            await listarClientes(inputBuscar ? inputBuscar.value : '');
        } catch (error) {
            console.error('Error al eliminar:', error);
            toastError(error.message || 'Error de conexión');
        }
    }
}