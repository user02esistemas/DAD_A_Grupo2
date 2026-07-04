import { API_BASE_URL, routes } from './config.js';
import { clearSession, getToken } from './storage.js';
import { toastWarning } from './toast.js';

export class ApiError extends Error {
    constructor(status, message, data = null) {
        super(message);
        this.status = status;
        this.data = data;
    }
}

export async function apiGet(path) {
    return request('GET', path);
}

export async function apiPost(path, body) {
    return request('POST', path, body);
}

export async function apiPut(path, body) {
    return request('PUT', path, body);
}

export async function apiDelete(path) {
    return request('DELETE', path);
}

async function request(method, path, body) {
    const headers = {
        Accept: 'application/json'
    };

    if (body !== undefined) {
        headers['Content-Type'] = 'application/json';
    }

    const token = getToken();
    if (token) {
        headers.Authorization = `Bearer ${token}`;
    }

    const response = await fetch(`${API_BASE_URL}${path}`, {
        method,
        headers,
        body: body !== undefined ? JSON.stringify(body) : undefined
    });

    const payload = await parsePayload(response);

    if (response.status === 401) {
        clearSession();
        toastWarning(payload.message || 'Sesi\u00f3n expirada. Inicia sesi\u00f3n nuevamente.');
        window.location.href = routes.login;
        throw new ApiError(401, payload.message || 'Sesi\u00f3n expirada');
    }

    if (!response.ok || payload.success === false) {
        throw new ApiError(response.status, payload.message || 'Error de API', payload.data);
    }

    return payload.data;
}

async function parsePayload(response) {
    try {
        return await response.json();
    } catch (error) {
        return { success: false, message: 'Respuesta no valida del servidor', data: null };
    }
}
