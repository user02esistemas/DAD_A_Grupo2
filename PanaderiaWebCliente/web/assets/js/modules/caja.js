import { apiGet, apiPost, apiPut } from '../core/api.js';
import { hasPermission } from '../core/permissions.js';
import { toastError, toastSuccess, toastWarning } from '../core/toast.js';
import { escapeHtml, formatCurrency, formatDate, formatDateOnly, formatTimeOnly, movementAmount, movementTypeBadge, renderCloseSystemPanel, renderSummaryCards, signedCurrency } from './caja-utils.js';

let cashBoxes = [];
let openSession = null;
let currentSummary = null;

document.addEventListener('DOMContentLoaded', () => {
    document.getElementById('refreshCashButton').addEventListener('click', loadCashState);
    document.getElementById('refreshMovementsButton').addEventListener('click', loadOpenSessionDetails);
    document.getElementById('cashOpenForm').addEventListener('submit', openCash);
    document.getElementById('cashCloseForm').addEventListener('submit', closeCash);
    document.getElementById('openCloseModalButton').addEventListener('click', openCloseModal);
    document.getElementById('cancelCloseModalButton').addEventListener('click', closeCloseModal);
    document.getElementById('cancelCloseModalButtonFooter').addEventListener('click', closeCloseModal);
    document.getElementById('closeCashModal').addEventListener('click', (event) => {
        if (event.target.id === 'closeCashModal') {
            closeCloseModal();
        }
    });
    loadCashState();
});

async function loadCashState() {
    setLoading(true);
    try {
        cashBoxes = await apiGet('/api/caja/cajas') || [];
        renderCashBoxOptions(cashBoxes);
        openSession = await findOpenSession(cashBoxes);
        if (openSession) {
            showDetailState(openSession);
            await loadOpenSessionDetails();
        } else {
            showOpenState();
        }
    } catch (error) {
        showOpenState();
        toastError(error.message || 'No se pudo consultar el estado de caja.');
    } finally {
        setLoading(false);
    }
}

async function findOpenSession(boxes) {
    for (const box of boxes) {
        const session = await apiGet(`/api/caja/cajas/${box.cajaId}/sesion-abierta`);
        if (session) {
            return session;
        }
    }
    return null;
}

function renderCashBoxOptions(boxes) {
    const select = document.getElementById('cashBoxSelect');
    if (!boxes.length) {
        select.innerHTML = '<option value="">No hay cajas activas</option>';
        return;
    }
    select.innerHTML = '<option value="">Selecciona una caja</option>' + boxes.map((box) => `
        <option value="${box.cajaId}">${escapeHtml(box.nombre)}</option>
    `).join('');
}

function showOpenState() {
    openSession = null;
    currentSummary = null;
    document.getElementById('cashPageSubtitle').textContent = 'No hay caja abierta. Puedes iniciar una nueva sesion.';
    document.getElementById('openCashSection').classList.remove('hidden');
    document.getElementById('cashDetailSection').classList.add('hidden');
}

function showDetailState(session) {
    document.getElementById('cashPageSubtitle').textContent = 'Caja abierta. Revisa movimientos y realiza el cierre desde esta pantalla.';
    document.getElementById('openCashSection').classList.add('hidden');
    document.getElementById('cashDetailSection').classList.remove('hidden');
    document.getElementById('openSessionTitle').textContent = `${session.cajaNombre || 'Caja'} - Turno activo`;
    document.getElementById('openSessionMeta').textContent = `Sesion #${session.sesionCajaId} | Apertura ${formatDate(session.fechaApertura)} | ${session.usuarioAperturaNombre || '-'}`;
}

async function loadOpenSessionDetails() {
    if (!openSession) {
        return;
    }
    const table = document.getElementById('cashMovementsTable');
    table.innerHTML = '<tr><td colspan="6" class="px-5 py-10 text-center text-stone-500"><i class="bi bi-arrow-repeat animate-spin mr-2"></i>Cargando movimientos...</td></tr>';
    try {
        const [summary, movements] = await Promise.all([
            apiGet(`/api/caja/sesiones/${openSession.sesionCajaId}/resumen`),
            hasPermission('caja.reportes.listar') ? apiGet(`/api/caja/sesiones/${openSession.sesionCajaId}/movimientos`) : Promise.resolve([])
        ]);
        currentSummary = summary;
        document.getElementById('cashSummaryCards').innerHTML = renderSummaryCards(summary);
        document.getElementById('closeSystemPanel').innerHTML = renderCloseSystemPanel(summary);
        renderMovements(movements || []);
    } catch (error) {
        table.innerHTML = '<tr><td colspan="6" class="px-5 py-10 text-center text-stone-500">No se pudieron cargar los movimientos.</td></tr>';
        toastError(error.message || 'No se pudo cargar el detalle de caja.');
    }
}

async function openCash(event) {
    event.preventDefault();
    if (openSession) {
        toastWarning('Ya existe una caja abierta. Debes cerrarla antes de abrir otra.');
        return;
    }
    const cajaId = Number(document.getElementById('cashBoxSelect').value);
    const montoInicial = Number(document.getElementById('initialAmountInput').value || 0);
    const observacionApertura = document.getElementById('openObservationInput').value.trim();
    if (!cajaId) {
        toastWarning('Selecciona una caja para abrir.');
        return;
    }
    try {
        openSession = await apiPost('/api/caja/sesiones', { cajaId, montoInicial, observacionApertura });
        toastSuccess(`Sesion #${openSession.sesionCajaId} abierta correctamente.`);
        showDetailState(openSession);
        await loadOpenSessionDetails();
    } catch (error) {
        toastError(error.message || 'No se pudo abrir caja.');
        await loadCashState();
    }
}

function openCloseModal() {
    if (!openSession) {
        toastWarning('No hay caja abierta para cerrar.');
        return;
    }
    if (!currentSummary) {
        toastWarning('Espera a que cargue el resumen antes de cerrar.');
        return;
    }
    document.getElementById('countedAmountInput').value = '';
    document.getElementById('closeObservationInput').value = '';
    document.getElementById('closeCashModal').classList.remove('hidden');
    document.getElementById('closeCashModal').classList.add('flex');
    document.getElementById('countedAmountInput').focus();
}

function closeCloseModal() {
    document.getElementById('closeCashModal').classList.add('hidden');
    document.getElementById('closeCashModal').classList.remove('flex');
}

async function closeCash(event) {
    event.preventDefault();
    if (!openSession) {
        toastWarning('No hay caja abierta para cerrar.');
        return;
    }
    const montoContado = Number(document.getElementById('countedAmountInput').value || 0);
    const observacionCierre = document.getElementById('closeObservationInput').value.trim();
    try {
        const closed = await apiPut(`/api/caja/sesiones/${openSession.sesionCajaId}/cerrar`, { montoContado, observacionCierre });
        closeCloseModal();
        toastSuccess(`Sesion #${closed.sesionCajaId} cerrada correctamente.`);
        await loadCashState();
    } catch (error) {
        toastError(error.message || 'No se pudo cerrar caja.');
    }
}

function renderMovements(movements) {
    const table = document.getElementById('cashMovementsTable');
    if (!hasPermission('caja.reportes.listar')) {
        table.innerHTML = '<tr><td colspan="6" class="px-5 py-10 text-center text-stone-500">No tienes permiso para ver movimientos.</td></tr>';
        return;
    }
    if (!movements.length) {
        table.innerHTML = '<tr><td colspan="6" class="px-5 py-10 text-center text-stone-500">La caja abierta aun no tiene movimientos.</td></tr>';
        return;
    }
    table.innerHTML = movements.map((movement) => {
        const signed = movementAmount(movement);
        const amountClass = signed < 0 ? 'text-red-700' : 'text-emerald-700';
        return `
            <tr class="transition hover:bg-stone-50">
                <td class="px-5 py-4">
                    <div class="font-black text-stone-900">${formatDateOnly(movement.fecha)}</div>
                    <div class="text-xs text-stone-500">${formatTimeOnly(movement.fecha)}</div>
                </td>
                <td class="px-5 py-4">${movementTypeBadge(movement.tipoMovimiento)}</td>
                <td class="px-5 py-4 text-stone-700">${movement.ventaId ? 'Venta' : 'Manual'}</td>
                <td class="px-5 py-4 text-stone-700">${escapeHtml(movement.descripcion || '-')}</td>
                <td class="px-5 py-4 text-stone-700">${escapeHtml(movement.metodoPagoNombre || '-')}</td>
                <td class="px-5 py-4 text-right font-mono font-black ${amountClass}">${signedCurrency(signed)}</td>
            </tr>
        `;
    }).join('');
}

function setLoading(loading) {
    document.getElementById('cashLoadingState').classList.toggle('hidden', !loading);
    if (loading) {
        document.getElementById('openCashSection').classList.add('hidden');
        document.getElementById('cashDetailSection').classList.add('hidden');
    }
}
