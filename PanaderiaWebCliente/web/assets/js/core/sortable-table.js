export function nextSort(currentSort, currentDir, field) {
    if (currentSort === field) {
        return { sort: field, dir: currentDir === 'asc' ? 'desc' : 'asc' };
    }

    return { sort: field, dir: 'asc' };
}

export function updateSortHeaders(container, sort, dir) {
    if (!container) {
        return;
    }

    container.querySelectorAll('[data-sort-field]').forEach((button) => {
        const active = button.dataset.sortField === sort;
        const icon = button.querySelector('[data-sort-icon]');

        button.classList.toggle('text-pan-600', active);
        button.classList.toggle('text-slate-500', !active);

        if (icon) {
            icon.className = active
                ? `bi ${dir === 'asc' ? 'bi-arrow-up' : 'bi-arrow-down'} text-pan-600 text-[13px]`
                : 'bi bi-arrow-down-up text-slate-400 text-[13px] opacity-60';
        }
    });
}
