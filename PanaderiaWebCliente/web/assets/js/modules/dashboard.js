import { apiGet } from '../core/api.js';
import { permissionNames } from '../core/permissions.js';
import { getRoles, getUser } from '../core/storage.js';

document.addEventListener('DOMContentLoaded', async () => {
    await cargarDatosUsuario();

    const user = getUser();
    const roles = getRoles();
    const permissions = permissionNames();

    renderWelcome(user);
    renderUserSummary(user, roles);
    renderPermissions(permissions);
    renderShortcuts(permissions);

    if (permissions.includes('reportes.listar')) {
        await cargarDashboard();
    }
});

async function cargarDatosUsuario() {
    try {
        const usuario = await apiGet('/api/auth/me');
        if (usuario) {
            localStorage.setItem('panaderia.user', JSON.stringify(usuario));
        }
    } catch (error) {
        console.error('No se pudo cargar el perfil del servidor.', error);
    }
}

async function cargarDashboard() {
    const section = document.getElementById('dashboardReportSection');
    section.classList.remove('hidden');
    setDashboardStatus('Cargando resumen comercial...', 'loading');

    try {
        const dashboard = await apiGet('/api/reportes/dashboard');
        renderMetrics(dashboard || {});
        renderTrend(dashboard?.tendenciaUltimos7Dias);
        renderTopProducts(dashboard?.productosMasVendidos);
        renderTopWorkers(dashboard?.trabajadoresDestacados);
        renderRecentSales(dashboard?.ventasRecientes);
        setDashboardStatus();
    } catch (error) {
        console.error('No se pudo cargar el dashboard.', error);
        setDashboardStatus('No se pudo cargar el resumen comercial. Intenta actualizar la p\u00e1gina.', 'error');
    }
}

function renderMetrics(dashboard) {
    setText('metricVentasDelDia', formatMonto(dashboard.ventasDelDia));
    setText('metricVentasRegistradas', formatNumber(dashboard.ventasRegistradas));
    setText('metricTicketPromedio', formatMonto(dashboard.ticketPromedioHoy));
    setText('metricVentas7Dias', formatMonto(dashboard.ventasUltimos7Dias));
    setText('metricProductosActivos', formatNumber(dashboard.productosActivos));
    setText('metricProductosBajoStock', formatNumber(dashboard.productosBajoStock));
}

function renderTrend(tendencia) {
    const container = document.getElementById('trendChart');
    const items = Array.isArray(tendencia) ? tendencia : [];
    container.replaceChildren();

    if (items.length === 0) {
        appendEmptyMessage(container, 'No hay ventas registradas en los \u00faltimos 7 d\u00edas.', 'flex h-56 w-full items-center justify-center text-center text-sm text-slate-500');
        return;
    }

    const maxVentas = Math.max(...items.map((item) => toNumber(item.ventas)), 0);
    items.forEach((item) => {
        const column = createElement('div', 'flex min-w-0 flex-1 flex-col items-center gap-2');
        const value = createElement('span', 'whitespace-nowrap text-[11px] font-medium text-slate-500', formatMonto(item.ventas));
        const track = createElement('div', 'flex h-40 w-full max-w-12 items-end rounded-t-md bg-slate-100 sm:max-w-14');
        const bar = createElement('div', 'w-full rounded-t-md bg-pan-600 transition-[height] duration-300');
        const height = maxVentas > 0 ? Math.max((toNumber(item.ventas) / maxVentas) * 100, 4) : 4;
        bar.style.height = `${height}%`;
        bar.title = `${formatMonto(item.ventas)} - ${formatNumber(item.ventasRegistradas)} ventas`;
        track.appendChild(bar);
        column.append(value, track, createElement('span', 'text-[11px] font-medium text-slate-500', formatShortDate(item.fecha)));
        container.appendChild(column);
    });
}

function renderTopProducts(productos) {
    const container = document.getElementById('topProducts');
    const items = Array.isArray(productos) ? productos : [];
    container.replaceChildren();

    if (items.length === 0) {
        appendEmptyMessage(container, 'A\u00fan no hay productos vendidos.', 'px-5 py-10 text-center text-sm text-slate-500');
        return;
    }

    items.forEach((producto, index) => {
        const row = createElement('div', 'flex items-center gap-3 px-5 py-3.5');
        const rank = createElement('span', 'flex h-7 w-7 shrink-0 items-center justify-center rounded-md bg-orange-50 text-xs font-semibold text-pan-600', String(index + 1));
        const details = createElement('div', 'min-w-0 flex-1');
        details.append(
            createElement('p', 'truncate font-medium text-stone-900', displayValue(producto.nombreProducto)),
            createElement('p', 'mt-0.5 text-xs text-slate-500', `${formatNumber(producto.cantidadVendida)} unidades`)
        );
        row.append(details, createElement('span', 'whitespace-nowrap text-sm font-semibold text-stone-900', formatMonto(producto.montoTotal)));
        row.prepend(rank);
        container.appendChild(row);
    });
}

function renderTopWorkers(trabajadores) {
    const container = document.getElementById('topWorkers');
    const items = Array.isArray(trabajadores) ? trabajadores : [];
    container.replaceChildren();

    if (items.length === 0) {
        appendEmptyMessage(container, 'A\u00fan no hay trabajadores con ventas registradas.', 'px-5 py-10 text-center text-sm text-slate-500');
        return;
    }

    items.forEach((trabajador) => {
        const row = createElement('div', 'flex items-center gap-3 px-5 py-3.5');
        const icon = createElement('span', 'flex h-8 w-8 shrink-0 items-center justify-center rounded-full bg-slate-100 text-slate-500');
        icon.appendChild(createElement('i', 'bi bi-person'));
        const details = createElement('div', 'min-w-0 flex-1');
        details.append(
            createElement('p', 'truncate font-medium text-stone-900', displayValue(trabajador.nombreTrabajador)),
            createElement('p', 'mt-0.5 text-xs text-slate-500', `${formatNumber(trabajador.ventasRegistradas)} ventas`)
        );
        row.append(icon, details, createElement('span', 'whitespace-nowrap text-sm font-semibold text-stone-900', formatMonto(trabajador.montoTotal)));
        container.appendChild(row);
    });
}

function renderRecentSales(ventas) {
    const container = document.getElementById('recentSales');
    const items = Array.isArray(ventas) ? ventas : [];
    container.replaceChildren();

    if (items.length === 0) {
        const row = document.createElement('tr');
        const cell = createElement('td', 'px-4 py-10 text-center text-sm text-slate-500', 'No hay ventas recientes para mostrar.');
        cell.colSpan = 6;
        row.appendChild(cell);
        container.appendChild(row);
        return;
    }

    items.forEach((venta) => {
        const row = createElement('tr', 'transition hover:bg-slate-50/70');
        appendCell(row, formatDate(venta.fecha), 'px-4 py-3 text-slate-600');
        appendCell(row, displayValue(venta.clienteNombre), 'px-4 py-3 font-medium text-stone-900');
        appendCell(row, displayValue(venta.trabajadorNombre), 'px-4 py-3 text-slate-600');
        appendCell(row, displayValue(venta.metodoPagoNombre), 'px-4 py-3 text-slate-600');
        appendCell(row, displayValue(venta.comprobanteNombre), 'px-4 py-3 text-slate-600');
        appendCell(row, formatMonto(venta.montoTotal), 'px-4 py-3 text-right font-semibold text-stone-900');
        container.appendChild(row);
    });
}

function renderWelcome(user) {
    const title = document.getElementById('welcomeTitle');
    if (user?.nombreUsuario) {
        title.textContent = `Bienvenido, ${user.nombreUsuario}`;
    }
}

function renderUserSummary(user, roles) {
    const container = document.getElementById('userSummary');
    const nombrePersona = user?.persona ? [user.persona.nombre, user.persona.apellido].filter(Boolean).join(' ') : '';
    const nombreRoles = Array.isArray(roles) && roles.length > 0
        ? roles.map((rol) => rol?.nombre).filter(Boolean).join(', ')
        : 'Sin roles asignados';

    container.replaceChildren(
        createSummaryRow('Usuario', user?.nombreUsuario || 'No disponible'),
        createSummaryRow('Persona', nombrePersona || 'Sin datos de persona'),
        createSummaryRow('Roles', nombreRoles, false)
    );
}

function renderPermissions(permissions) {
    const container = document.getElementById('permissionsSummary');
    container.replaceChildren();

    if (permissions.length === 0) {
        appendEmptyMessage(container, 'No hay permisos cargados en la sesi\u00f3n.', 'text-sm text-slate-500');
        return;
    }

    permissions.forEach((permission) => {
        container.appendChild(createElement('span', 'rounded-md bg-slate-100 px-2 py-1 text-xs font-medium text-slate-600', permission));
    });
}

function renderShortcuts(permissions) {
    const container = document.getElementById('dashboardShortcuts');
    const contextPath = window.PANADERIA_CONTEXT_PATH || '';
    const shortcuts = [
        ['ventas.crear', `${contextPath}/ventas/pos.jsp`, 'bi-cart-check', 'Nueva venta'],
        ['ventas.listar', `${contextPath}/ventas/historial.jsp`, 'bi-receipt', 'Historial'],
        ['reportes.listar', `${contextPath}/reportes/index.jsp`, 'bi-bar-chart', 'Reportes'],
        ['usuarios.listar', `${contextPath}/usuarios/index.jsp`, 'bi-person-gear', 'Usuarios'],
        ['roles.listar', `${contextPath}/roles/index.jsp`, 'bi-shield-lock', 'Roles']
    ];

    shortcuts.filter(([permission]) => permissions.includes(permission)).forEach(([, href, iconClass, label]) => {
        const link = createElement('a', 'inline-flex h-9 items-center justify-center gap-2 rounded-md border border-slate-200 bg-white px-3 text-sm font-medium text-slate-600 transition hover:border-pan-500/20 hover:bg-orange-50/60 hover:text-pan-600');
        link.href = href;
        link.append(createElement('i', `bi ${iconClass}`), document.createTextNode(label));
        container.appendChild(link);
    });
}

function setDashboardStatus(message, type) {
    const status = document.getElementById('dashboardStatus');
    status.className = 'mb-5 hidden rounded-lg border px-4 py-3 text-sm';
    status.textContent = message || '';

    if (!message) return;

    status.classList.remove('hidden');
    status.classList.add(...(type === 'error'
        ? ['border-red-200', 'bg-red-50', 'text-red-700']
        : ['border-slate-200', 'bg-slate-50', 'text-slate-600']));
}

function createSummaryRow(label, value, bordered = true) {
    const row = createElement('div', `flex justify-between gap-4 ${bordered ? 'border-b border-slate-100 pb-3' : ''}`);
    row.append(
        createElement('span', 'font-medium text-slate-500', label),
        createElement('span', 'text-right font-medium text-stone-900', value)
    );
    return row;
}

function appendCell(row, value, className) {
    row.appendChild(createElement('td', className, value));
}

function appendEmptyMessage(container, message, className) {
    container.appendChild(createElement('p', className, message));
}

function createElement(tagName, className, text) {
    const element = document.createElement(tagName);
    if (className) element.className = className;
    if (text !== undefined) element.textContent = text;
    return element;
}

function setText(id, value) {
    document.getElementById(id).textContent = value;
}

function displayValue(value) {
    return value == null || value === '' ? '-' : String(value);
}

function toNumber(value) {
    const number = Number(value);
    return Number.isFinite(number) ? number : 0;
}

function formatNumber(value) {
    return new Intl.NumberFormat('es-PE').format(toNumber(value));
}

function formatMonto(value) {
    return `S/ ${toNumber(value).toFixed(2)}`;
}

function formatDate(value) {
    const date = parseDate(value);
    return date ? new Intl.DateTimeFormat('es-PE', { dateStyle: 'short', timeStyle: 'short' }).format(date) : '-';
}

function formatShortDate(value) {
    const date = parseDate(value);
    return date ? new Intl.DateTimeFormat('es-PE', { weekday: 'short', day: 'numeric' }).format(date).replace('.', '') : '-';
}

function parseDate(value) {
    if (!value) return null;
    const dateOnly = typeof value === 'string' && /^\d{4}-\d{2}-\d{2}$/.test(value);
    const date = dateOnly ? new Date(`${value}T00:00:00`) : new Date(value);
    return Number.isNaN(date.getTime()) ? null : date;
}
