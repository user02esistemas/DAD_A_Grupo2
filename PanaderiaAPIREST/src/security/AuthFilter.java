package security;

import com.sun.net.httpserver.HttpExchange;

/** Extrae y valida el header Authorization: Bearer TOKEN. */
public final class AuthFilter {

    private AuthFilter() {
    }

    public static AuthContext authenticate(HttpExchange exchange) {
        String header = exchange.getRequestHeaders().getFirst("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            return null;
        }
        String token = header.substring("Bearer ".length()).trim();
        return JwtUtil.validateToken(token);
    }
}
