const DEFAULT_DURATION = 4200;

const typeConfig = {
    success: {
        icon: 'bi-check-circle-fill',
        classes: 'border-emerald-200 bg-emerald-50 text-emerald-900',
        iconClasses: 'text-emerald-600'
    },
    error: {
        icon: 'bi-x-circle-fill',
        classes: 'border-red-200 bg-red-50 text-red-900',
        iconClasses: 'text-red-600'
    },
    warning: {
        icon: 'bi-exclamation-triangle-fill',
        classes: 'border-amber-200 bg-amber-50 text-amber-950',
        iconClasses: 'text-amber-600'
    },
    info: {
        icon: 'bi-info-circle-fill',
        classes: 'border-blue-200 bg-blue-50 text-blue-950',
        iconClasses: 'text-blue-600'
    }
};

export function showToast({ type = 'info', title = '', message = '', duration = DEFAULT_DURATION } = {}) {
    const container = ensureToastContainer();
    const config = typeConfig[type] || typeConfig.info;
    const toast = document.createElement('div');
    toast.className = `toast-message ${config.classes}`;
    toast.setAttribute('role', type === 'error' ? 'alert' : 'status');

    toast.innerHTML = `
        <div class="toast-icon ${config.iconClasses}">
            <i class="bi ${config.icon}"></i>
        </div>
        <div class="min-w-0 flex-1">
            ${title ? `<p class="text-sm font-black leading-5">${escapeHtml(title)}</p>` : ''}
            ${message ? `<p class="mt-0.5 text-sm leading-5 opacity-90">${escapeHtml(message)}</p>` : ''}
        </div>
        <button class="toast-close" type="button" aria-label="Cerrar aviso">
            <i class="bi bi-x-lg"></i>
        </button>
    `;

    container.appendChild(toast);
    requestAnimationFrame(() => toast.classList.add('is-visible'));

    const close = () => closeToast(toast);
    toast.querySelector('.toast-close').addEventListener('click', close);

    if (duration > 0) {
        window.setTimeout(close, duration);
    }

    return toast;
}

export function toastSuccess(message, title = 'Acci\u00f3n completada') {
    return showToast({ type: 'success', title, message });
}

export function toastError(message, title = 'Ocurri\u00f3 un error') {
    return showToast({ type: 'error', title, message, duration: 5600 });
}

export function toastWarning(message, title = 'Atenci\u00f3n') {
    return showToast({ type: 'warning', title, message });
}

export function toastInfo(message, title = 'Informaci\u00f3n') {
    return showToast({ type: 'info', title, message });
}

function ensureToastContainer() {
    let container = document.getElementById('toastContainer');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toastContainer';
        container.className = 'toast-container';
        document.body.appendChild(container);
    }
    return container;
}

function closeToast(toast) {
    toast.classList.remove('is-visible');
    toast.classList.add('is-leaving');
    window.setTimeout(() => toast.remove(), 180);
}

function escapeHtml(value) {
    return String(value ?? '')
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#039;');
}
