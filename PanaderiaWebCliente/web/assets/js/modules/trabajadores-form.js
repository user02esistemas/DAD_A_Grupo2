import { apiGet, apiPost, apiPut } from '../core/api.js';
import { toastError, toastSuccess, toastWarning } from '../core/toast.js';

let documentTypes = [];
let editingWorkerId = null;

document.addEventListener('DOMContentLoaded', async () => {
    const mode = document.getElementById('workerForm').dataset.mode;
    bindEvents();
    try {
        await Promise.all([loadDocumentTypes(), loadPositions()]);
        if (mode === 'edit') {
            editingWorkerId = getWorkerId();
            await loadWorker(editingWorkerId);
        } else {
            document.getElementById('fechaInicio').value = inputDate(new Date());
            document.getElementById('fechaNacimiento').max = inputDate(new Date());
        }
    } catch (error) {
        toastError(error.message || 'No se pudieron cargar los datos necesarios para el formulario.');
    }
});

function bindEvents() {
    document.getElementById('workerForm').addEventListener('submit', saveWorker);
    document.getElementById('tipoDocumentoId').addEventListener('change', updateDocumentHint);
    document.getElementById('fechaInicio').addEventListener('change', () => {
        document.getElementById('fechaFin').min = document.getElementById('fechaInicio').value;
    });
}

async function loadDocumentTypes() {
    documentTypes = await apiGet('/api/catalogos/tipos-documento');
    const select = document.getElementById('tipoDocumentoId');
    select.innerHTML = '<option value="">Seleccione un tipo</option>' + documentTypes.map((type) =>
        `<option value="${type.tipoDocumentoId}">${escapeHtml(type.nombre)}</option>`
    ).join('');
    updateDocumentHint();
}

async function loadPositions() {
    const positions = await apiGet('/api/catalogos/cargos');
    const select = document.getElementById('cargoId');
    select.innerHTML = '<option value="">Seleccione un cargo</option>' + positions.map((position) =>
        `<option value="${position.cargoId}">${escapeHtml(position.nombre)}</option>`
    ).join('');
}

async function loadWorker(id) {
    const worker = await apiGet(`/api/trabajadores/${id}`);
    const person = worker.persona || {};
    setValue('nombre', person.nombre);
    setValue('apellido', person.apellido);
    setValue('tipoDocumentoId', person.tipoDocumentoId);
    setValue('numeroDocumento', person.numeroDocumento);
    setValue('email', person.email);
    setValue('telefono', person.telefono);
    setValue('direccion', person.direccion);
    setValue('fechaNacimiento', inputDate(person.fechaNacimiento));
    setValue('cargoId', worker.cargoId);
    setValue('fechaInicio', inputDate(worker.fechaInicio));
    setValue('fechaFin', inputDate(worker.fechaFin));
    setValue('salario', worker.salario);
    document.getElementById('fechaNacimiento').max = inputDate(new Date());
    document.getElementById('fechaFin').min = document.getElementById('fechaInicio').value;
    updateDocumentHint();
}

async function saveWorker(event) {
    event.preventDefault();
    const payload = buildPayload();
    const validationMessage = validate(payload);
    if (validationMessage) {
        toastWarning(validationMessage);
        return;
    }
    const button = document.getElementById('saveWorkerButton');
    button.disabled = true;
    try {
        if (editingWorkerId) {
            await apiPut(`/api/trabajadores/${editingWorkerId}`, payload);
            toastSuccess('Empleado actualizado correctamente.');
        } else {
            await apiPost('/api/trabajadores', payload);
            toastSuccess('Empleado registrado correctamente.');
        }
        window.location.href = 'index.jsp';
    } catch (error) {
        toastError(error.message || 'No se pudo guardar el empleado.');
    } finally {
        button.disabled = false;
    }
}

function buildPayload() {
    const optional = (id) => document.getElementById(id).value.trim() || undefined;
    return {
        nombre: optional('nombre'),
        apellido: optional('apellido'),
        tipoDocumentoId: Number(document.getElementById('tipoDocumentoId').value),
        numeroDocumento: optional('numeroDocumento'),
        email: optional('email'),
        telefono: optional('telefono'),
        direccion: optional('direccion'),
        fechaNacimiento: optional('fechaNacimiento'),
        cargoId: Number(document.getElementById('cargoId').value),
        fechaInicio: optional('fechaInicio'),
        fechaFin: optional('fechaFin'),
        salario: Number(document.getElementById('salario').value)
    };
}

function validate(payload) {
    if (!payload.nombre || !payload.apellido || !payload.tipoDocumentoId || !payload.numeroDocumento || !payload.fechaNacimiento) {
        return 'Completa los datos personales obligatorios.';
    }
    if (!payload.cargoId || !payload.fechaInicio || Number.isNaN(payload.salario) || payload.salario < 0) {
        return 'Completa el cargo, la fecha de inicio y un salario v\u00e1lido.';
    }
    const selectedType = documentTypes.find((type) => Number(type.tipoDocumentoId) === payload.tipoDocumentoId);
    if (!selectedType) return 'Selecciona un tipo de documento v\u00e1lido.';
    if (selectedType.longitud > 0 && payload.numeroDocumento.length !== Number(selectedType.longitud)) {
        return `El documento debe tener ${selectedType.longitud} caracteres.`;
    }
    if (payload.email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(payload.email)) {
        return 'Ingresa un correo electr\u00f3nico v\u00e1lido.';
    }
    if (payload.telefono && !/^9\d{8}$/.test(payload.telefono)) {
        return 'El tel\u00e9fono debe tener 9 d\u00edgitos y comenzar con 9.';
    }
    if (!isAdult(payload.fechaNacimiento)) {
        return 'El empleado debe tener al menos 18 a\u00f1os.';
    }
    if (payload.fechaFin && payload.fechaFin < payload.fechaInicio) {
        return 'La fecha de fin no puede ser anterior a la fecha de inicio.';
    }
    return null;
}

function isAdult(dateValue) {
    const birthDate = new Date(`${dateValue}T00:00:00`);
    const today = new Date();
    let age = today.getFullYear() - birthDate.getFullYear();
    const birthdayThisYear = new Date(today.getFullYear(), birthDate.getMonth(), birthDate.getDate());
    if (today < birthdayThisYear) age--;
    return age >= 18;
}

function updateDocumentHint() {
    const typeId = Number(document.getElementById('tipoDocumentoId').value);
    const selectedType = documentTypes.find((type) => Number(type.tipoDocumentoId) === typeId);
    document.getElementById('documentHint').textContent = selectedType && selectedType.longitud > 0
        ? `${selectedType.nombre}: ${selectedType.longitud} caracteres.`
        : '';
}

function getWorkerId() {
    const id = Number(new URLSearchParams(window.location.search).get('id'));
    if (!Number.isInteger(id) || id <= 0) throw new Error('El identificador del empleado no es v\u00e1lido.');
    return id;
}

function setValue(id, value) {
    document.getElementById(id).value = value ?? '';
}

function inputDate(value) {
    if (!value) return '';
    if (typeof value === 'string' && /^\d{4}-\d{2}-\d{2}/.test(value)) return value.slice(0, 10);
    const date = value instanceof Date ? value : new Date(value);
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
}

function escapeHtml(value) {
    return String(value ?? '').replaceAll('&', '&amp;').replaceAll('<', '&lt;').replaceAll('>', '&gt;').replaceAll('"', '&quot;').replaceAll("'", '&#039;');
}
