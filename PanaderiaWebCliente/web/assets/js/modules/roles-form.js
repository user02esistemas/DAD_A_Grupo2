import { apiGet, apiPost, apiPut } from '../core/api.js';
import { toastError, toastSuccess, toastWarning } from '../core/toast.js';

let mode;
let roleId;

document.addEventListener('DOMContentLoaded', async () => {
    const form = document.getElementById('roleForm');
    mode = form.dataset.mode;
    form.addEventListener('submit', saveRole);
    document.getElementById('selectAllPermissions').addEventListener('change', toggleAllPermissions);
    try {
        if (mode === 'edit') {
            roleId = requiredId();
            const [permissions, role] = await Promise.all([loadPermissions(), apiGet(`/api/roles/${roleId}`)]);
            populateEditForm(role, permissions);
        } else {
            await loadPermissions();
        }
    } catch (error) {
        toastError(error.message || 'No se pudieron cargar los datos del formulario.');
    }
});

async function loadPermissions() {
    const page = await apiGet('/api/permisos?estado=activos&page=1&size=100&sort=nombre&dir=asc');
    const permissions = page.items || [];
    renderPermissions(permissions);
    return permissions;
}

function renderPermissions(permissions, selectedIds = []) {
    const selected = new Set((selectedIds || []).map(Number));
    const grouped = new Map();
    permissions.forEach((permission) => {
        const id = Number(permission.permisoId);
        if (!Number.isInteger(id) || id <= 0) return;
        const group = String(permission.nombre || 'otros').split('.')[0] || 'otros';
        if (!grouped.has(group)) grouped.set(group, []);
        grouped.get(group).push({ ...permission, permisoId: id });
    });
    const container = document.getElementById('permissionsOptions');
    if (!grouped.size) {
        container.innerHTML = '<p class="text-sm text-slate-500">No hay permisos activos disponibles.</p>';
        return;
    }
    container.innerHTML = Array.from(grouped.entries()).map(([group, items]) => `<section><h3 class="mb-2 text-xs font-semibold uppercase tracking-[0.08em] text-slate-500">${escapeHtml(group)}</h3><div class="grid gap-2 sm:grid-cols-2">${items.map((permission) => `<label class="flex cursor-pointer items-start gap-2 rounded-md border border-slate-200 bg-white p-2.5 text-sm transition hover:border-pan-500/30 hover:bg-orange-50/30"><input class="mt-0.5 h-4 w-4 accent-pan-600" type="checkbox" name="permisoIds" value="${permission.permisoId}"${selected.has(permission.permisoId) ? ' checked' : ''}><span><span class="block font-mono text-xs font-medium text-stone-900">${escapeHtml(permission.nombre)}</span>${permission.descripcion ? `<span class="mt-0.5 block text-xs text-slate-500">${escapeHtml(permission.descripcion)}</span>` : ''}</span></label>`).join('')}</div></section>`).join('');
    container.querySelectorAll('input[name="permisoIds"]').forEach((input) => input.addEventListener('change', syncSelectAll));
    syncSelectAll();
}

function populateEditForm(role) {
    document.getElementById('rolId').value = roleId;
    document.getElementById('nombre').value = role.nombre || '';
    document.getElementById('descripcion').value = role.descripcion || '';
    const selected = role.permisoIds || (role.permisos || []).map((permission) => permission.permisoId);
    document.querySelectorAll('input[name="permisoIds"]').forEach((input) => { input.checked = selected.map(Number).includes(Number(input.value)); });
    syncSelectAll();
}

function toggleAllPermissions(event) {
    document.querySelectorAll('input[name="permisoIds"]').forEach((input) => { input.checked = event.target.checked; });
}

function syncSelectAll() {
    const inputs = Array.from(document.querySelectorAll('input[name="permisoIds"]'));
    const selector = document.getElementById('selectAllPermissions');
    selector.checked = inputs.length > 0 && inputs.every((input) => input.checked);
    selector.indeterminate = inputs.some((input) => input.checked) && !selector.checked;
}

async function saveRole(event) {
    event.preventDefault();
    const payload = {
        nombre: document.getElementById('nombre').value.trim(),
        descripcion: document.getElementById('descripcion').value.trim(),
        permisoIds: Array.from(document.querySelectorAll('input[name="permisoIds"]:checked'), (input) => Number(input.value))
    };
    if (!payload.nombre) { toastWarning('Ingrese el nombre del rol.'); return; }
    if (!payload.permisoIds.length) { toastWarning('Seleccione al menos un permiso.'); return; }
    const button = document.getElementById('saveButton');
    button.disabled = true;
    try {
        if (mode === 'create') {
            await apiPost('/api/roles', payload);
            toastSuccess('Rol registrado correctamente.');
        } else {
            await apiPut(`/api/roles/${roleId}`, payload);
            toastSuccess('Rol actualizado correctamente.');
        }
        window.setTimeout(() => { window.location.href = 'index.jsp'; }, 500);
    } catch (error) {
        toastError(error.message || 'No se pudo guardar el rol.');
    } finally {
        button.disabled = false;
    }
}

function requiredId() {
    const id = Number(new URLSearchParams(window.location.search).get('id'));
    if (!Number.isInteger(id) || id <= 0) throw new Error('El identificador del rol no es valido.');
    return id;
}
function escapeHtml(value) { return String(value ?? '').replaceAll('&', '&amp;').replaceAll('<', '&lt;').replaceAll('>', '&gt;').replaceAll('"', '&quot;').replaceAll("'", '&#039;'); }
