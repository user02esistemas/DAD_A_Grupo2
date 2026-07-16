export function renderPagination({ container, pageData, onPageChange }) {
    if (!container || !pageData) {
        return;
    }

    const page = Math.max(Number(pageData.page || 1), 1);
    const size = Math.max(Number(pageData.size || 10), 1);
    const total = Math.max(Number(pageData.total || 0), 0);
    const totalPages = Math.max(Number(pageData.totalPages || 0), 0);

    if (total === 0 || totalPages <= 1) {
        container.innerHTML = total === 0
            ? ''
            : `<nav class="flex items-center justify-between gap-4 border-t border-slate-200 bg-slate-50 px-4 py-3 shadow-sm rounded-b-lg w-full" role="navigation" aria-label="Paginación">
                <div class="text-xs tracking-wide text-slate-600 whitespace-nowrap">
                    Mostrando <span class="font-semibold text-slate-900">${total}</span> registro${total === 1 ? '' : 's'}
                </div>
            </nav>`;
        return;
    }

    const firstItem = ((page - 1) * size) + 1;
    const lastItem = Math.min(page * size, total);
    const pages = visiblePages(page, totalPages);

    container.innerHTML = `
        <nav class="flex w-full flex-col gap-3 border-t border-slate-200 bg-slate-50 px-4 py-3 shadow-sm rounded-b-lg md:flex-row md:items-center md:justify-between" role="navigation" aria-label="Paginación">
            <div class="text-xs tracking-wide text-slate-600 whitespace-nowrap">
                Mostrando <span class="font-semibold text-slate-900">${firstItem}</span> -
                <span class="font-semibold text-slate-900">${lastItem}</span>
                de <span class="font-semibold text-slate-900">${total}</span> registros
            </div>

            <div class="flex flex-wrap items-center gap-2 text-sm text-slate-600 md:flex-nowrap md:whitespace-nowrap">
                <span class="text-[11px] uppercase tracking-wider text-slate-500">
                    Página ${page} de ${totalPages}
                </span>

                <div class="flex items-center gap-1 rounded-lg border border-slate-300 bg-white p-1 shadow-sm">
                    ${navButton('firstPage', 'bi-chevron-double-left', page <= 1)}
                    ${navButton('prevPage', 'bi-chevron-left', page <= 1)}
                    ${pages.map((item) => pageButton(item, page)).join('')}
                    ${navButton('nextPage', 'bi-chevron-right', page >= totalPages)}
                    ${navButton('lastPage', 'bi-chevron-double-right', page >= totalPages)}
                </div>
            </div>
        </nav>
    `;

    bind(container, 'firstPage', () => onPageChange(1));
    bind(container, 'prevPage', () => onPageChange(page - 1));
    bind(container, 'nextPage', () => onPageChange(page + 1));
    bind(container, 'lastPage', () => onPageChange(totalPages));
    container.querySelectorAll('[data-pagination-page]').forEach((button) => {
        button.addEventListener('click', () => onPageChange(Number(button.dataset.paginationPage)));
    });
}

function visiblePages(currentPage, lastPage) {
    if (lastPage <= 7) {
        return Array.from({ length: lastPage }, (_, index) => index + 1);
    }

    if (currentPage <= 4) {
        return [1, 2, 3, 4, 5, '...', lastPage];
    }

    if (currentPage >= lastPage - 3) {
        return [1, '...', lastPage - 4, lastPage - 3, lastPage - 2, lastPage - 1, lastPage];
    }

    return [1, '...', currentPage - 1, currentPage, currentPage + 1, '...', lastPage];
}

function navButton(action, icon, disabled) {
    if (disabled) {
        return `
            <span class="px-2 py-1 text-xs font-semibold text-slate-500 opacity-40 cursor-not-allowed" aria-disabled="true">
                <i class="bi ${icon}"></i>
            </span>
        `;
    }

    return `
        <button type="button" data-pagination-action="${action}" class="px-2 py-1 text-xs font-semibold text-slate-500 transition-colors hover:text-pan-600">
            <i class="bi ${icon}"></i>
        </button>
    `;
}

function pageButton(item, currentPage) {
    if (item === '...') {
        return '<span class="rounded px-3 py-1 text-xs font-medium text-slate-400">...</span>';
    }

    if (item === currentPage) {
        return `<span class="rounded border border-pan-600 bg-pan-600 px-3 py-1 text-xs font-semibold text-white shadow-sm cursor-default">${item}</span>`;
    }

    return `
        <button type="button" data-pagination-page="${item}" class="rounded px-3 py-1 text-xs font-medium text-slate-600 transition-colors hover:bg-slate-100">
            ${item}
        </button>
    `;
}

function bind(container, action, handler) {
    const button = container.querySelector(`[data-pagination-action="${action}"]`);
    if (button) {
        button.addEventListener('click', handler);
    }
}
