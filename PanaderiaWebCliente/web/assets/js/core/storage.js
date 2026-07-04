const TOKEN_KEY = 'panaderia.token';
const USER_KEY = 'panaderia.usuario';
const ROLES_KEY = 'panaderia.roles';
const PERMISSIONS_KEY = 'panaderia.permisos';

export function saveSession(session) {
    localStorage.setItem(TOKEN_KEY, session.token || '');
    localStorage.setItem(USER_KEY, JSON.stringify(session.usuario || null));
    localStorage.setItem(ROLES_KEY, JSON.stringify(session.roles || []));
    localStorage.setItem(PERMISSIONS_KEY, JSON.stringify(session.permisos || []));
}

export function getToken() {
    return localStorage.getItem(TOKEN_KEY);
}

export function getUser() {
    return readJson(USER_KEY, null);
}

export function getRoles() {
    return readJson(ROLES_KEY, []);
}

export function getPermissions() {
    return readJson(PERMISSIONS_KEY, []);
}

export function clearSession() {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    localStorage.removeItem(ROLES_KEY);
    localStorage.removeItem(PERMISSIONS_KEY);
}

function readJson(key, fallback) {
    try {
        const value = localStorage.getItem(key);
        return value ? JSON.parse(value) : fallback;
    } catch (error) {
        return fallback;
    }
}
