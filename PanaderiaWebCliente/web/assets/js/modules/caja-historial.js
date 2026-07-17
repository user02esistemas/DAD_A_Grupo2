import { apiGet } from '../core/api.js';
import { renderPagination } from '../core/pagination.js';
import { toastError, toastWarning } from '../core/toast.js';
import { escapeHtml, formatCurrency, formatDate, formatDateOnly, formatTimeOnly, movementAmount, movementTypeBadge, renderSummaryCards, signedCurrency } from './caja-utils.js';

let sessions = [];
let movementCounts = new Map();
let currentPage = 1;

document.addEventListener('DOMContentLoaded', () => {
    document.getElementById('startDateInput').addEventListener('change', () => loadHistory(1));
    document.getElementById('endDateInput').addEventListener('change', () => loadHistory(1));
    document.getElementById('statusFilter').addEventListener('change', () => loadHistory(1));
    document.getElementById('pageSizeSelect').addEventListener('change', () => loadHistory(1));
    document.getElementById('refreshHistoryButton').addEventListener('click', () => loadHistory(1));
    document.getElementById('resetFiltersButton').addEventListener('click', resetFilters);
    document.getElementById('cashHistoryTable').addEventListener('click', handleTableClick);
    document.getElementById('closeHistoryModalButton').addEventListener('click', closeDetailModal);
    document.getElementById('historyDetailModal').addEventListener('click', (event) => {
        if (event.target.id === 'historyDetailModal') closeDetailModal();
    });
    setDefaultDates();
    loadHistory();
});

async function loadHistory(page = currentPage) {
    const table = document.getElementById('cashHistoryTable');
    if (!isValidDateRange()) {
        table.innerHTML = emptyRow('Selecciona un rango de fechas válido.');
        toastWarning('La fecha inicio no puede ser mayor que la fecha fin.');
        return;
    }

    currentPage = page;
    table.innerHTML = loadingRow();
    try {
        const pageData = await apiGet(`/api/caja/sesiones?${buildQuery()}`);
        sessions = pageData.items || [];
        movementCounts = await loadMovementCounts(sessions);
        renderSessions(sessions);
        renderPagination({
            container: document.getElementById('cashHistoryPagination'),
            pageData,
            onPageChange: loadHistory
        });
    } catch (error) {
        table.innerHTML = emptyRow('No se pudo cargar el historial.');
        toastError(error.message || 'No se pudo cargar el historial de caja.');
    }
}

function resetFilters() {
    document.getElementById('statusFilter').value = '';
    document.getElementById('pageSizeSelect').value = '10';
    setDefaultDates();
    loadHistory(1);
}

function isValidDateRange() {
    const start = document.getElementById('startDateInput').value;
    const end = document.getElementById('endDateInput').value;
    return !start || !end || start <= end;
}

async function loadMovementCounts(items) {
    const entries = await Promise.all(items.map(async (session) => {
        try {
            const movements = await apiGet(`/api/caja/sesiones/${session.sesionCajaId}/movimientos`) || [];
            return [Number(session.sesionCajaId), movements.length];
        } catch (error) {
            return [Number(session.sesionCajaId), 0];
        }
    }));
    return new Map(entries);
}

function buildQuery() {
    const params = new URLSearchParams({
        page: currentPage,
        size: document.getElementById('pageSizeSelect').value || '10'
    });
    const start = document.getElementById('startDateInput').value;
    const end = document.getElementById('endDateInput').value;
    const status = document.getElementById('statusFilter').value;
    if (start) params.set('fechaInicio', start);
    if (end) params.set('fechaFin', end);
    if (status) params.set('estado', status);
    return params.toString();
}

function renderSessions(items) {
    const table = document.getElementById('cashHistoryTable');
    if (!items.length) {
        table.innerHTML = emptyRow('No hay sesiones de caja en el rango seleccionado.');
        return;
    }

    table.innerHTML = items.map((session) => {
        const isOpen = session.estado === 'ABIERTA';
        const count = movementCounts.get(Number(session.sesionCajaId)) || 0;
        return `
            <tr class="group transition-colors duration-150 hover:bg-orange-50/35">
                <td class="px-4 py-3.5 align-middle">
                    <div class="font-semibold text-stone-900">${formatDateOnly(session.fechaApertura)}</div>
                    <div class="mt-1 text-xs text-slate-500">${formatTimeOnly(session.fechaApertura)}</div>
                </td>
                <td class="px-4 py-3.5 align-middle text-slate-700">${escapeHtml(session.cajaNombre || '-')}</td>
                <td class="px-4 py-3.5 align-middle text-center"><span class="badge bg-slate-100 text-slate-700">${count}</span></td>
                <td class="px-4 py-3.5 align-middle font-mono text-stone-900">${isOpen ? '<span class="text-slate-400">En curso</span>' : formatCurrency(session.montoEsperado)}</td>
                <td class="px-4 py-3.5 align-middle">${renderDifference(session, isOpen)}</td>
                <td class="px-4 py-3.5 align-middle">${renderCloseInfo(session)}</td>
                <td class="w-12 px-2 py-3.5 align-middle text-right">
                    <button class="inline-flex h-8 w-8 items-center justify-center rounded-md text-slate-500 transition hover:bg-slate-100 hover:text-pan-600" type="button" data-session-id="${session.sesionCajaId}" title="Ver detalle"><i class="bi bi-eye"></i></button>
                </td>
            </tr>
        `;
    }).join('');
}

function renderDifference(session, isOpen) {
    if (isOpen) return '<span class="text-slate-400">-</span>';
    const difference = Number(session.diferencia || 0);
    const classes = difference === 0 ? 'bg-emerald-50 text-emerald-700 ring-emerald-100' : 'bg-red-50 text-red-700 ring-red-100';
    return `<span class="inline-flex rounded-full px-2.5 py-1 text-xs font-medium ring-1 ${classes}">${signedCurrency(difference)}</span>`;
}

function renderCloseInfo(session) {
    if (session.estado === 'ABIERTA') {
        return '<span class="inline-flex rounded-full bg-emerald-50 px-2.5 py-1 text-xs font-medium text-emerald-700 ring-1 ring-emerald-100">Abierta</span>';
    }
    return `<div class="font-medium text-stone-900">${formatDateOnly(session.fechaCierre)}</div><div class="mt-1 text-xs text-slate-500">${escapeHtml(session.usuarioCierreNombre || '-')}</div>`;
}

async function handleTableClick(event) {
    const button = event.target.closest('[data-session-id]');
    if (!button) return;
    const sessionId = Number(button.dataset.sessionId);
    const session = sessions.find((item) => Number(item.sesionCajaId) === sessionId);
    if (!session) {
        toastWarning('No se encontró la sesión seleccionada.');
        return;
    }
    await loadDetail(session);
}

async function loadDetail(session) {
    openDetailModal();
    document.getElementById('historyDetailTitle').textContent = `${session.cajaNombre || 'Caja'} - Sesión #${session.sesionCajaId}`;
    document.getElementById('historyDetailMeta').textContent = `Apertura ${formatDate(session.fechaApertura)} | Estado ${session.estado}`;
    document.getElementById('historySummaryPanel').innerHTML = '<p class="text-sm text-slate-500"><i class="bi bi-arrow-repeat animate-spin mr-2"></i>Cargando resumen...</p>';
    document.getElementById('historyMovementsTable').innerHTML = '<tr><td colspan="5" class="px-4 py-10 text-center text-slate-500">Cargando movimientos...</td></tr>';
    try {
        const [summary, movements] = await Promise.all([
            apiGet(`/api/caja/sesiones/${session.sesionCajaId}/resumen`),
            apiGet(`/api/caja/sesiones/${session.sesionCajaId}/movimientos`)
        ]);
        document.getElementById('historySummaryPanel').innerHTML = renderSummaryCards(summary);
        renderMovements(movements || []);
    } catch (error) {
        toastError(error.message || 'No se pudo cargar el detalle de la sesión.');
    }
}

function renderMovements(movements) {
    const table = document.getElementById('historyMovementsTable');
    if (!movements.length) {
        table.innerHTML = '<tr><td colspan="5" class="px-4 py-10 text-center text-slate-500">Esta sesión no tiene movimientos.</td></tr>';
        return;
    }
    table.innerHTML = movements.map((movement) => {
        const signed = movementAmount(movement);
        const amountClass = signed < 0 ? 'text-red-700' : 'text-emerald-700';
        return `
            <tr class="transition-colors duration-150 hover:bg-orange-50/35">
                <td class="px-4 py-3.5"><div class="font-semibold text-stone-900">${formatDateOnly(movement.fecha)}</div><div class="mt-1 text-xs text-slate-500">${formatTimeOnly(movement.fecha)}</div></td>
                <td class="px-4 py-3.5">${movementTypeBadge(movement.tipoMovimiento)}</td>
                <td class="px-4 py-3.5 text-slate-700">${escapeHtml(movement.metodoPagoNombre || '-')}</td>
                <td class="px-4 py-3.5 text-slate-700">${escapeHtml(movement.descripcion || '-')}</td>
                <td class="px-4 py-3.5 text-right font-mono font-semibold ${amountClass}">${signedCurrency(signed)}</td>
            </tr>
        `;
    }).join('');
}

function openDetailModal() {
    const modal = document.getElementById('historyDetailModal');
    modal.classList.remove('hidden');
    modal.classList.add('flex');
}

function closeDetailModal() {
    const modal = document.getElementById('historyDetailModal');
    modal.classList.add('hidden');
    modal.classList.remove('flex');
}

function setDefaultDates() {
    const today = new Date();
    const firstDay = new Date(today.getFullYear(), today.getMonth(), 1);
    document.getElementById('startDateInput').value = toInputDate(firstDay);
    document.getElementById('endDateInput').value = toInputDate(today);
}

function toInputDate(date) {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
}

function loadingRow() {
    return '<tr><td colspan="7" class="px-4 py-10 text-center text-slate-500"><i class="bi bi-arrow-repeat animate-spin mr-2"></i>Cargando historial...</td></tr>';
}

function emptyRow(message) {
    return `<tr><td colspan="7" class="px-4 py-10 text-center text-slate-500">${escapeHtml(message)}</td></tr>`;
}
