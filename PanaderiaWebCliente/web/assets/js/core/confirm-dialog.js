export function confirmAction({
    title = 'Confirmar acción',
    message = '¿Desea continuar?',
    confirmLabel = 'Confirmar',
    variant = 'warning'
} = {}) {
    return new Promise((resolve) => {
        const modal = document.createElement('div');
        const isDanger = variant === 'danger';
        const icon = isDanger ? 'bi-ban' : 'bi-check-circle';
        const iconClasses = isDanger
            ? 'bg-red-50 text-red-600 ring-red-100'
            : 'bg-emerald-50 text-emerald-600 ring-emerald-100';
        const confirmClasses = isDanger
            ? 'bg-red-600 hover:bg-red-700 focus:ring-red-200'
            : 'bg-emerald-600 hover:bg-emerald-700 focus:ring-emerald-200';

        modal.className = 'fixed inset-0 z-[70] flex items-center justify-center bg-slate-950/45 p-4 opacity-0 transition-opacity duration-150';
        modal.setAttribute('role', 'dialog');
        modal.setAttribute('aria-modal', 'true');
        modal.setAttribute('aria-labelledby', 'confirmDialogTitle');
        modal.innerHTML = `
            <div class="w-full max-w-md scale-95 rounded-lg border border-slate-200 bg-white p-5 shadow-xl transition-transform duration-150 sm:p-6" data-confirm-panel>
                <div class="flex items-start gap-4">
                    <div class="flex h-10 w-10 shrink-0 items-center justify-center rounded-full ring-1 ${iconClasses}">
                        <i class="bi ${icon} text-lg"></i>
                    </div>
                    <div class="min-w-0 flex-1">
                        <h2 id="confirmDialogTitle" class="text-lg font-semibold tracking-[-0.01em] text-stone-900"></h2>
                        <p class="mt-2 text-sm leading-6 text-slate-600" data-confirm-message></p>
                    </div>
                </div>
                <div class="mt-6 flex flex-col-reverse gap-2 sm:flex-row sm:justify-end">
                    <button type="button" data-confirm-cancel class="inline-flex h-10 items-center justify-center rounded-md border border-slate-200 bg-white px-4 text-sm font-semibold text-slate-600 transition hover:bg-slate-50 focus:outline-none focus:ring-2 focus:ring-slate-200">
                        Cancelar
                    </button>
                    <button type="button" data-confirm-accept class="inline-flex h-10 items-center justify-center rounded-md px-4 text-sm font-semibold text-white transition focus:outline-none focus:ring-2 ${confirmClasses}">
                        ${escapeHtml(confirmLabel)}
                    </button>
                </div>
            </div>
        `;

        modal.querySelector('#confirmDialogTitle').textContent = title;
        modal.querySelector('[data-confirm-message]').textContent = message;
        document.body.appendChild(modal);

        const panel = modal.querySelector('[data-confirm-panel]');
        const accept = modal.querySelector('[data-confirm-accept]');
        const cancel = modal.querySelector('[data-confirm-cancel]');

        const close = (result) => {
            modal.classList.remove('opacity-100');
            panel.classList.remove('scale-100');
            window.setTimeout(() => {
                modal.remove();
                resolve(result);
            }, 150);
        };

        accept.addEventListener('click', () => close(true));
        cancel.addEventListener('click', () => close(false));
        modal.addEventListener('click', (event) => {
            if (event.target === modal) {
                close(false);
            }
        });
        modal.addEventListener('keydown', (event) => {
            if (event.key === 'Escape') {
                close(false);
            }
        });

        requestAnimationFrame(() => {
            modal.classList.add('opacity-100');
            panel.classList.add('scale-100');
            cancel.focus();
        });
    });
}

function escapeHtml(value) {
    return String(value ?? '')
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#039;');
}
