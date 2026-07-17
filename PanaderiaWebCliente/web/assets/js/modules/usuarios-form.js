import { API_BASE_URL } from '../core/config.js';
import { apiDelete, apiGet, apiPost, apiPut } from '../core/api.js';
import { setupImageInput } from '../core/image-input.js';
import { renderPagination } from '../core/pagination.js';
import { toastError, toastSuccess, toastWarning } from '../core/toast.js';

let mode;
let userId;
let selectedPersonId = null;
let peoplePage = 1;
let imageInput = null;
let currentPhoto = null;

document.addEventListener('DOMContentLoaded', async () => {
    const form = document.getElementById('userForm');
    mode = form.dataset.mode;
    form.addEventListener('submit', saveUser);
    try {
        if (mode === 'edit') {
            userId = requiredId();
            imageInput = setupImageInput({ fileInputId: 'fotoArchivo', previewId: 'fotoPreview', placeholderId: 'fotoPlaceholder', removeButtonId: 'removePhotoButton', onError: toastError });
            const [roles, user] = await Promise.all([loadRoles(), apiGet(`/api/usuarios/${userId}`)]);
            populateEditForm(user, roles);
        } else {
            bindPeopleEvents();
            await Promise.all([loadRoles(), loadPeople()]);
        }
    } catch (error) {
        toastError(error.message || 'No se pudieron cargar los datos del formulario.');
    }
});

async function loadRoles() {
    const roles = await apiGet('/api/roles');
    renderRoles(Array.isArray(roles) ? roles : []);
    return Array.isArray(roles) ? roles : [];
}

function renderRoles(roles, selectedIds = []) {
    const selected = new Set((selectedIds || []).map(Number));
    const container = document.getElementById('rolesOptions');
    if (!roles.length) {
        container.innerHTML = '<p class="text-sm text-slate-500">No hay roles activos disponibles.</p>';
        return;
    }
    container.innerHTML = roles.map((role) => {
        const id = Number(role.rolId);
        if (!Number.isInteger(id) || id <= 0) return '';
        return `<label class="flex cursor-pointer items-start gap-3 rounded-md border border-slate-200 bg-white p-3 text-sm transition hover:border-pan-500/30 hover:bg-orange-50/30"><input class="mt-0.5 h-4 w-4 accent-pan-600" type="checkbox" name="rolIds" value="${id}"${selected.has(id) ? ' checked' : ''}><span><span class="block font-medium text-stone-900">${escapeHtml(role.nombre)}</span>${role.descripcion ? `<span class="mt-0.5 block text-xs text-slate-500">${escapeHtml(role.descripcion)}</span>` : ''}</span></label>`;
    }).join('');
}

function bindPeopleEvents() {
    document.getElementById('searchPeopleButton').addEventListener('click', () => loadPeople(1));
    document.getElementById('personTypeFilter').addEventListener('change', () => loadPeople(1));
    document.getElementById('personSearchInput').addEventListener('keydown', (event) => { if (event.key === 'Enter') loadPeople(1); });
    document.getElementById('peopleTable').addEventListener('click', (event) => {
        const button = event.target.closest('[data-person-id]');
        if (!button) return;
        const id = Number(button.dataset.personId);
        if (!Number.isInteger(id) || id <= 0) return;
        selectedPersonId = id;
        document.getElementById('personaId').value = id;
        document.querySelectorAll('[data-person-id]').forEach((option) => option.classList.remove('border-pan-500', 'bg-orange-50'));
        button.classList.add('border-pan-500', 'bg-orange-50');
    });
}

async function loadPeople(page = peoplePage) {
    const table = document.getElementById('peopleTable');
    peoplePage = page;
    table.innerHTML = '<tr><td colspan="4" class="px-3 py-6 text-center text-slate-500"><i class="bi bi-arrow-repeat animate-spin mr-2"></i>Cargando personas...</td></tr>';
    try {
        const params = new URLSearchParams({ tipo: document.getElementById('personTypeFilter').value, page: peoplePage, size: 8, sort: 'nombre', dir: 'asc' });
        const texto = document.getElementById('personSearchInput').value.trim();
        if (texto) params.set('texto', texto);
        const pageData = await apiGet(`/api/usuarios/personas-disponibles?${params.toString()}`);
        renderPeople(pageData.items || []);
        renderPagination({ container: document.getElementById('peoplePagination'), pageData, onPageChange: loadPeople });
    } catch (error) {
        table.innerHTML = `<tr><td colspan="4" class="px-3 py-6 text-center text-slate-500">${escapeHtml(error.message || 'No se pudieron cargar las personas.')}</td></tr>`;
        toastError(error.message || 'No se pudieron cargar las personas disponibles.');
    }
}

function renderPeople(people) {
    const table = document.getElementById('peopleTable');
    if (!people.length) {
        table.innerHTML = '<tr><td colspan="4" class="px-3 py-6 text-center text-slate-500">No hay personas disponibles.</td></tr>';
        return;
    }
    table.innerHTML = people.map((person) => {
        const id = Number(person.personaId);
        if (!Number.isInteger(id) || id <= 0) return '';
        const selected = id === selectedPersonId;
        return `<tr class="transition-colors hover:bg-orange-50/35"><td class="px-3 py-3"><div class="font-medium text-stone-900">${escapeHtml(personName(person))}</div></td><td class="px-3 py-3 text-slate-700"><div>${escapeHtml(person.numeroDocumento || '-')}</div><div class="mt-1 text-xs text-slate-500">${escapeHtml(person.tipoDocumentoNombre || 'Documento')}</div></td><td class="px-3 py-3 text-slate-700">${escapeHtml(person.email || person.telefono || '-')}</td><td class="px-3 py-3 text-right"><button class="inline-flex h-8 items-center justify-center rounded-md border px-3 text-xs font-semibold text-pan-600 transition hover:border-pan-500 hover:bg-orange-50${selected ? ' border-pan-500 bg-orange-50' : ' border-slate-200 bg-white'}" data-person-id="${id}" type="button">${selected ? 'Seleccionada' : 'Seleccionar'}</button></td></tr>`;
    }).join('');
}

function populateEditForm(user, roles) {
    document.getElementById('usuarioId').value = userId;
    document.getElementById('personaNombre').textContent = user.personaNombre || personName(user.persona);
    document.getElementById('nombreUsuario').value = user.nombreUsuario || '';
    currentPhoto = user.foto || null;
    if (imageInput) imageInput.setExistingImage(imageUrl(currentPhoto));
    renderRoles(roles, user.rolIds || []);
}

async function saveUser(event) {
    event.preventDefault();
    const nombreUsuario = document.getElementById('nombreUsuario').value.trim();
    const password = document.getElementById('password').value;
    const rolIds = Array.from(document.querySelectorAll('input[name="rolIds"]:checked'), (input) => Number(input.value));
    if (!nombreUsuario) { toastWarning('Ingrese el nombre de usuario.'); return; }
    if (mode === 'create' && !selectedPersonId) { toastWarning('Seleccione la persona que se vinculara al usuario.'); return; }
    if (mode === 'create' && !password) { toastWarning('Ingrese una contrasena.'); return; }
    if (password && password.length < 8) { toastWarning('La contrasena debe tener al menos 8 caracteres.'); return; }
    if (!rolIds.length) { toastWarning('Seleccione al menos un rol.'); return; }
    const payload = { nombreUsuario, rolIds };
    if (mode === 'create') {
        payload.personaId = selectedPersonId;
        payload.password = password;
    } else {
        if (password) payload.password = password;
        const selectedPhoto = imageInput ? await imageInput.getSelectedImage() : null;
        payload.foto = selectedPhoto || (imageInput && imageInput.isRemoved() ? null : currentPhoto);
    }
    const button = document.getElementById('saveButton');
    button.disabled = true;
    try {
        let usuarioGuardado;
        if (mode === 'create') {
            usuarioGuardado = await apiPost('/api/usuarios', payload);
            toastSuccess('Usuario registrado correctamente.');
        } else {
            usuarioGuardado = await apiPut(`/api/usuarios/${userId}`, payload);
            toastSuccess('Usuario actualizado correctamente.');
        }
        await guardarFoto(usuarioGuardado.usuarioId || userId);
        window.setTimeout(() => { window.location.href = 'index.jsp'; }, 500);
    } catch (error) {
        toastError(error.message || 'No se pudo guardar el usuario.');
    } finally {
        button.disabled = false;
    }
}

async function guardarFoto(id) {
    if (!imageInput) return;
    const imagen = await imageInput.getSelectedImage();
    if (imagen) {
        await apiPost(`/api/usuarios/${id}/imagen`, { imagen });
    } else if (mode === 'edit' && imageInput.isRemoved()) {
        await apiDelete(`/api/usuarios/${id}/imagen`);
    }
}

function requiredId() {
    const id = Number(new URLSearchParams(window.location.search).get('id'));
    if (!Number.isInteger(id) || id <= 0) throw new Error('El identificador del usuario no es valido.');
    return id;
}
function personName(person) { return `${person && person.nombre || ''} ${person && person.apellido || ''}`.trim() || 'Sin nombre'; }
function imageUrl(foto) { return foto && foto.startsWith('/uploads/') ? `${API_BASE_URL}${foto}` : foto || ''; }
function escapeHtml(value) { return String(value ?? '').replaceAll('&', '&amp;').replaceAll('<', '&lt;').replaceAll('>', '&gt;').replaceAll('"', '&quot;').replaceAll("'", '&#039;'); }
