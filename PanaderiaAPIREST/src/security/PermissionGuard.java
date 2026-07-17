package security;

import com.sun.net.httpserver.HttpExchange;
import http.ResponseUtil;
import java.io.IOException;

/**
 * Valida autenticacion y permisos de forma reutilizable. Devuelve 401 cuando
 * no hay token valido y 403 cuando el token existe pero no tiene permiso.
 */
public final class PermissionGuard {

    public static boolean check(HttpExchange exchange, String permiso) throws IOException {
    // Reutilizamos la lógica que ya tienes en requirePermission
    AuthContext auth = requirePermission(exchange, permiso);
    
    // Si auth es distinto de null, significa que está autenticado y tiene permiso
    return auth != null;
    }   

    private PermissionGuard() {
    }

    public static AuthContext requireAuth(HttpExchange exchange) throws IOException {
        AuthContext auth = AuthFilter.authenticate(exchange);
        if (auth == null) {
            ResponseUtil.error(exchange, 401, "Token invalido o expirado.");
            return null;
        }
        return auth;
    }

    public static AuthContext requirePermission(HttpExchange exchange, String permiso) throws IOException {
        AuthContext auth = requireAuth(exchange);
        if (auth == null) {
            return null;
        }
        if (!auth.tienePermiso(permiso)) {
            ResponseUtil.error(exchange, 403, "No tiene permiso para esta accion.");
            return null;
        }
        return auth;
    }
}
