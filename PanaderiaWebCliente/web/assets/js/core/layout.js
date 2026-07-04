import { logout, requireAuth } from './auth.js';
import { applyPermissionVisibility } from './permissions.js';
import { getRoles, getUser } from './storage.js';

const publicPages = ['/login.jsp', '/index.jsp'];

document.addEventListener('DOMContentLoaded', () => {
    if (!isPublicPage() && !requireAuth()) {
        return;
    }

    setupSidebar();
    setupLogout();
    renderUserInfo();
    applyPermissionVisibility();
    markActiveLink();
});

function isPublicPage() {
    return publicPages.some((page) => window.location.pathname.endsWith(page));
}

function setupSidebar() {
    const sidebar = document.getElementById('sidebar');
    const toggle = document.getElementById('sidebarToggle');
    const collapse = document.getElementById('sidebarCollapse');
    const overlay = document.getElementById('sidebarOverlay');
    const collapsed = localStorage.getItem('panaderia.sidebarCollapsed') === 'true';

    if (collapsed && isDesktop()) {
        document.body.classList.add('sidebar-collapsed');
    }
    updateCollapseIcon(collapse);

    if (!sidebar || !toggle) {
        setupCollapseButton(collapse);
        return;
    }

    toggle.addEventListener('click', () => {
        openMobileSidebar(sidebar, overlay);
    });

    if (overlay) {
        overlay.addEventListener('click', () => closeMobileSidebar(sidebar, overlay));
    }

    sidebar.querySelectorAll('a[href]').forEach((link) => {
        link.addEventListener('click', () => {
            if (!isDesktop()) {
                closeMobileSidebar(sidebar, overlay);
            }
        });
    });

    window.addEventListener('resize', () => {
        if (isDesktop()) {
            closeMobileSidebar(sidebar, overlay);
            document.body.classList.toggle('sidebar-collapsed', localStorage.getItem('panaderia.sidebarCollapsed') === 'true');
        } else {
            document.body.classList.remove('sidebar-collapsed');
        }
        updateCollapseIcon(collapse);
    });

    setupCollapseButton(collapse);
}

function setupCollapseButton(collapse) {
    if (!collapse) {
        return;
    }

    collapse.addEventListener('click', () => {
        if (!isDesktop()) {
            return;
        }
        document.body.classList.toggle('sidebar-collapsed');
        localStorage.setItem('panaderia.sidebarCollapsed', String(document.body.classList.contains('sidebar-collapsed')));
        updateCollapseIcon(collapse);
    });
}

function openMobileSidebar(sidebar, overlay) {
    document.body.classList.remove('sidebar-collapsed');
    sidebar.classList.remove('-translate-x-full');
    if (overlay) {
        overlay.classList.remove('hidden');
    }
}

function closeMobileSidebar(sidebar, overlay) {
    sidebar.classList.add('-translate-x-full');
    if (overlay) {
        overlay.classList.add('hidden');
    }
}

function updateCollapseIcon(collapse) {
    if (!collapse) {
        return;
    }
    const icon = collapse.querySelector('i');
    const collapsed = document.body.classList.contains('sidebar-collapsed');
    collapse.title = collapsed ? 'Mostrar men\u00fa' : 'Ocultar men\u00fa';
    if (icon) {
        icon.classList.toggle('bi-chevron-left', !collapsed);
        icon.classList.toggle('bi-chevron-right', collapsed);
    }
}

function isDesktop() {
    return window.matchMedia('(min-width: 1024px)').matches;
}

function setupLogout() {
    const button = document.getElementById('logoutButton');
    if (button) {
        button.addEventListener('click', logout);
    }
}

function renderUserInfo() {
    const user = getUser();
    const roles = getRoles();
    const userElement = document.getElementById('topbarUser');
    const roleElement = document.getElementById('topbarRole');

    if (userElement && user) {
        userElement.textContent = user.nombreUsuario || 'Usuario';
    }

    if (roleElement) {
        roleElement.textContent = roles.map((role) => role.nombre).join(', ') || 'Sesi\u00f3n activa';
    }
}

function markActiveLink() {
    document.querySelectorAll('.nav-link[href]').forEach((link) => {
        const href = link.getAttribute('href');
        if (!href || href === '#') {
            return;
        }

        const linkUrl = new URL(link.href, window.location.origin);
        if (normalizePath(linkUrl.pathname) === normalizePath(window.location.pathname)) {
            link.classList.add('is-active');
        }
    });
}

function normalizePath(path) {
    return path.replace(/\/index\.jsp$/, '/').replace(/\/$/, '');
}
