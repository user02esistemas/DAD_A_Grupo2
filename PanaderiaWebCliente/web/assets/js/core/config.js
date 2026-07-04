export const API_BASE_URL = window.PANADERIA_API_BASE_URL || 'http://localhost:8082';
export const CONTEXT_PATH = window.PANADERIA_CONTEXT_PATH || '';

export const routes = {
    login: `${CONTEXT_PATH}/login.jsp`,
    dashboard: `${CONTEXT_PATH}/dashboard.jsp`,
    unauthorized: `${CONTEXT_PATH}/errores/401.jsp`,
    forbidden: `${CONTEXT_PATH}/errores/403.jsp`
};
