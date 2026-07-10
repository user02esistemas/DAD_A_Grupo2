import { apiGet } from '../core/api.js';
import { toastError, toastWarning } from '../core/toast.js';
import { escapeHtml, formatCurrency, formatDate, formatDateOnly, formatTimeOnly, movementAmount, movementTypeBadge, renderSummaryCards, signedCurrency } from './caja-utils.js';

let sessions = [];
let movementCounts = new Map();

document.addEventListener('DOMContentLoaded', () => {
    document.getElementById('startDateInput').addEventListener('change', loadHistory);
    document.getElementById('endDateInput').addEventListener('change', loadHistory);
    document.getElementById('statusFilter').addEventListener('change', renderFilteredSessions);
    document.getElementById('pageSizeSelect').addEventListener('change', renderFilteredSessions);
    document.getElementById('cashHistoryTable').addEventListener('click', handleTableClick);
    document.getElementById('closeHistoryModalButton').addEventListener('click', closeDetailModal);
    document.getElementById('historyDetailModal').addEventListener('click', (event) => {
        if (event.target.id === 'historyDetailModal') {
            closeDetailModal();
        }
    });
    setDefaultDates();
    loadHistory();
});

async function loadHistory() {
    const table = document.getElementById('cashHistoryTable');
    if (!isValidDateRange()) {
        table.innerHTML = '<tr><td colspan="7" class="px-5 py-10 text-center text-stone-500">Selecciona un rango de fechas valido.</td></tr>';
        toastWarning('La fecha inicio no puede ser mayor que la fecha fin.');
        return;
    }
    table.innerHTML = '<tr><td colspan="7" class="px-5 py-10 text-center text-stone-500"><i class="bi bi-arrow-repeat animate-spin mr-2"></i>Cargando historial...</td></tr>';
    try {
        sessions = await apiGet(`/api/caja/sesiones${buildQuery()}`) || [];
        movementCounts = await loadMovementCounts(sessions);
        renderFilteredSessions();
    } catch (error) {
        table.innerHTML = '<tr><td colspan="7" class="px-5 py-10 text-center text-stone-500">No se pudo cargar el historial.</td></tr>';
        toastError(error.message || 'No se pudo cargar el historial de caja.');
    }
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
    const params = new URLSearchParams();
    const start = document.getElementById('startDateInput').value;
    const end = document.getElementById('endDateInput').value;
    if (start) {
        params.set('fechaInicio', start);
    }
    if (end) {
        params.set('fechaFin', end);
    }
    const query = params.toString();
    return query ? `?${query}` : '';
}

function renderFilteredSessions() {
    const status = document.getElementById('statusFilter').value;
    const limit = Number(document.getElementById('pageSizeSelect').value || 10);
    const filtered = sessions
        .filter((session) => !status || session.estado === status)
        .slice(0, limit);
    renderSessions(filtered);
}

function renderSessions(items) {
    const table = document.getElementById('cashHistoryTable');
    if (!items.length) {
        table.innerHTML = '<tr><td colspan="7" class="px-5 py-10 text-center text-stone-500">No hay sesiones de caja en el rango seleccionado.</td></tr>';
        return;
    }
    table.innerHTML = items.map((session) => {
        const isOpen = session.estado === 'ABIERTA';
        const count = movementCounts.get(Number(session.sesionCajaId)) || 0;
        return `
            <tr class="transition hover:bg-stone-50">
                <td class="px-5 py-5">
                    <div class="font-black text-stone-900">${formatDateOnly(session.fechaApertura)}</div>
                    ${isOpen ? '<div class="mt-2 inline-flex rounded-full bg-emerald-100 px-3 py-1 text-xs font-black text-emerald-700">Activa</div>' : ''}
                </td>
                <td class="px-5 py-5 text-stone-700">${escapeHtml(session.cajaNombre || '-')}</td>
                <td class="px-5 py-5 text-center"><span class="badge bg-stone-50 text-stone-700">${count}</span></td>
                <td class="px-5 py-5 font-mono text-stone-900">${isOpen ? '<span class="italic text-stone-400">En curso</span>' : formatCurrency(session.montoEsperado)}</td>
                <td class="px-5 py-5">${renderDifference(session, isOpen)}</td>
                <td class="px-5 py-5">${renderCloseInfo(session)}</td>
                <td class="px-5 py-5 text-right">
                    <button class="rounded-xl px-3 py-2 text-[#08285c] transition hover:bg-stone-100" type="button" data-session-id="${session.sesionCajaId}" title="Ver detalle">
                        <i class="bi bi-eye text-lg"></i>
                    </button>
                </td>
            </tr>
        `;
    }).join('');
}

function renderDifference(session, isOpen) {
    if (isOpen) {
        return '<span class="text-stone-400">-</span>';
    }
    const difference = Number(session.diferencia || 0);
    const classes = difference === 0 ? 'bg-emerald-100 text-emerald-700' : 'bg-red-100 text-red-700';
    return `<span class="rounded-full px-3 py-1 text-xs font-black ${classes}">${signedCurrency(difference)}</span>`;
}

function renderCloseInfo(session) {
    if (session.estado === 'ABIERTA') {
        return `<div class="text-stone-600">Abierta: ${formatTimeOnly(session.fechaApertura)}</div><div class="text-xs font-bold text-[#08285c]">${escapeHtml(session.usuarioAperturaNombre || '-')}</div>`;
    }
    return `<div class="font-black text-stone-900">${formatDate(session.fechaCierre)}</div><div class="text-xs font-bold text-[#08285c]">${escapeHtml(session.usuarioCierreNombre || '-')}</div>`;
}

async function handleTableClick(event) {
    const button = event.target.closest('[data-session-id]');
    if (!button) {
        return;
    }
    const sessionId = Number(button.dataset.sessionId);
    const session = sessions.find((item) => Number(item.sesionCajaId) === sessionId);
    if (!session) {
        toastWarning('No se encontro la sesion seleccionada.');
        return;
    }
    await loadDetail(session);
}

async function loadDetail(session) {
    openDetailModal();
    document.getElementById('historyDetailTitle').textContent = `${session.cajaNombre || 'Caja'} - Sesion #${session.sesionCajaId}`;
    document.getElementById('historyDetailMeta').textContent = `Apertura ${formatDate(session.fechaApertura)} | Estado ${session.estado}`;
    document.getElementById('historySummaryPanel').innerHTML = '<p class="text-stone-500"><i class="bi bi-arrow-repeat animate-spin mr-2"></i>Cargando resumen...</p>';
    document.getElementById('historyMovementsTable').innerHTML = '<tr><td colspan="5" class="px-5 py-10 text-center text-stone-500">Cargando movimientos...</td></tr>';
    try {
        const [summary, movements] = await Promise.all([
            apiGet(`/api/caja/sesiones/${session.sesionCajaId}/resumen`),
            apiGet(`/api/caja/sesiones/${session.sesionCajaId}/movimientos`)
        ]);
        document.getElementById('historySummaryPanel').innerHTML = renderSummaryCards(summary);
        renderMovements(movements || []);
    } catch (error) {
        toastError(error.message || 'No se pudo cargar el detalle de la sesion.');
    }
}

function renderMovements(movements) {
    const table = document.getElementById('historyMovementsTable');
    if (!movements.length) {
        table.innerHTML = '<tr><td colspan="5" class="px-5 py-10 text-center text-stone-500">Esta sesion no tiene movimientos.</td></tr>';
        return;
    }
    table.innerHTML = movements.map((movement) => {
        const signed = movementAmount(movement);
        const amountClass = signed < 0 ? 'text-red-700' : 'text-emerald-700';
        return `
            <tr class="transition hover:bg-stone-50">
                <td class="px-5 py-4"><div class="font-black text-stone-900">${formatDateOnly(movement.fecha)}</div><div class="text-xs text-stone-500">${formatTimeOnly(movement.fecha)}</div></td>
                <td class="px-5 py-4">${movementTypeBadge(movement.tipoMovimiento)}</td>
                <td class="px-5 py-4 text-stone-700">${escapeHtml(movement.metodoPagoNombre || '-')}</td>
                <td class="px-5 py-4 text-stone-700">${escapeHtml(movement.descripcion || '-')}</td>
                <td class="px-5 py-4 text-right font-mono font-black ${amountClass}">${signedCurrency(signed)}</td>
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
