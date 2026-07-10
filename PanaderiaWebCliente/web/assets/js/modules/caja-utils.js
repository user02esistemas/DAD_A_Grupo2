export function formatCurrency(value) {
    return new Intl.NumberFormat('es-PE', {
        style: 'currency',
        currency: 'PEN'
    }).format(Number(value || 0));
}

export function signedCurrency(value) {
    const number = Number(value || 0);
    const sign = number > 0 ? '+' : number < 0 ? '-' : '';
    return `${sign}${formatCurrency(Math.abs(number))}`;
}

export function formatDate(value) {
    if (!value) {
        return '-';
    }
    return new Intl.DateTimeFormat('es-PE', {
        dateStyle: 'short',
        timeStyle: 'short'
    }).format(new Date(value));
}

export function formatDateOnly(value) {
    if (!value) {
        return '-';
    }
    return new Intl.DateTimeFormat('es-PE', { dateStyle: 'short' }).format(new Date(value));
}

export function formatTimeOnly(value) {
    if (!value) {
        return '-';
    }
    return new Intl.DateTimeFormat('es-PE', { timeStyle: 'medium' }).format(new Date(value));
}

export function escapeHtml(value) {
    return String(value ?? '')
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#039;');
}

export function movementAmount(movement) {
    const amount = Number(movement?.monto || 0);
    return ['EGRESO', 'RETIRO', 'ANULACION'].includes(movement?.tipoMovimiento) ? -amount : amount;
}

export function movementTypeBadge(type) {
    const positive = ['VENTA', 'INGRESO', 'AJUSTE'].includes(type);
    const icon = positive ? 'bi-arrow-up' : 'bi-arrow-down';
    const classes = positive ? 'bg-emerald-50 text-emerald-700' : 'bg-red-50 text-red-700';
    return `<span class="badge ${classes}"><i class="bi ${icon} mr-1"></i>${escapeHtml(type || '-')}</span>`;
}

export function renderSummaryCards(summary) {
    if (!summary) {
        return '';
    }

    const totalEgresos = Number(summary.totalEgresos || 0) + Number(summary.totalRetiros || 0) + Number(summary.totalAnulaciones || 0);
    const neto = Number(summary.totalVentas || 0) + Number(summary.totalIngresos || 0) + Number(summary.totalAjustes || 0) - totalEgresos;
    const cards = [
        ['Total ingresos', Number(summary.totalVentas || 0) + Number(summary.totalIngresos || 0), 'text-emerald-700', 'bg-white'],
        ['Total egresos', totalEgresos, 'text-red-700', 'bg-white'],
        ['Neto movimientos', neto, 'text-emerald-700', 'bg-white'],
        ['Saldo actual', summary.montoEsperado, 'text-[#08285c]', 'bg-stone-100 border-stone-300']
    ];

    return cards.map(([label, value, valueClass, extraClass]) => `
        <article class="rounded-2xl border border-stone-200 ${extraClass} p-5 shadow-sm">
            <p class="text-xs font-black uppercase tracking-[0.14em] text-stone-500">${label}</p>
            <p class="mt-3 text-2xl font-black ${valueClass}">${formatCurrency(value)}</p>
        </article>
    `).join('');
}

export function renderCloseSystemPanel(summary) {
    if (!summary) {
        return '';
    }
    const ingresos = Number(summary.totalVentas || 0) + Number(summary.totalIngresos || 0);
    const egresos = Number(summary.totalEgresos || 0) + Number(summary.totalRetiros || 0) + Number(summary.totalAnulaciones || 0);
    const movimiento = ingresos - egresos + Number(summary.totalAjustes || 0);
    return `
        <div class="flex items-center gap-2 text-sm font-black uppercase tracking-wide text-stone-400">
            <i class="bi bi-calculator"></i>
            Calculo del sistema
        </div>
        <dl class="mt-5 space-y-3 text-stone-500">
            <div class="flex justify-between gap-4"><dt>Saldo inicial</dt><dd class="font-mono text-stone-900">${formatCurrency(summary.montoInicial)}</dd></div>
            <div class="flex justify-between gap-4"><dt><span class="mr-2 inline-block h-2 w-2 rounded-full bg-emerald-600"></span>Ingresos efectivo</dt><dd class="font-mono text-emerald-700">+ ${formatCurrency(ingresos)}</dd></div>
            <div class="flex justify-between gap-4"><dt><span class="mr-2 inline-block h-2 w-2 rounded-full bg-red-600"></span>Egresos efectivo</dt><dd class="font-mono text-red-700">- ${formatCurrency(egresos)}</dd></div>
        </dl>
        <div class="mt-5 flex items-center justify-between border-t border-dashed border-stone-200 pt-4">
            <p class="max-w-40 text-sm font-bold text-stone-400">Efectivo esperado en caja</p>
            <p class="rounded-xl bg-white px-4 py-2 text-3xl font-black text-stone-800 shadow-sm">${formatCurrency(summary.montoEsperado)}</p>
        </div>
        <p class="mt-4 text-center text-xs font-bold text-stone-400">Movimiento total del turno: ${formatCurrency(movimiento)}</p>
    `;
}
