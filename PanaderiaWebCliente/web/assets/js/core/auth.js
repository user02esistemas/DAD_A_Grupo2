import { apiGet, apiPost } from './api.js';
import { routes } from './config.js';
import { clearSession, getToken, getUser, saveSession } from './storage.js';

export async function login(nombreUsuario, password) {
    const session = await apiPost('/api/auth/login', { nombreUsuario, password });
    saveSession(session);
    return session;
}

export function logout() {
    clearSession();
    window.location.href = routes.login;
}

export function isAuthenticated() {
    return Boolean(getToken());
}

export function requireAuth() {
    if (!isAuthenticated()) {
        window.location.href = routes.login;
        return false;
    }
    return true;
}

export function redirectIfAuthenticated() {
    if (isAuthenticated()) {
        window.location.href = routes.dashboard;
    }
}

export function currentUser() {
    return getUser();
}

export async function refreshCurrentUser() {
    return apiGet('/api/auth/me');
}
