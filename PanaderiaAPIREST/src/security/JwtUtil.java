package security;

import config.ApiConfig;
import dto.seguridad.PermisoDTO;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Genera y valida JWT compactos con HMAC-SHA256 usando solo librerias estandar
 * de Java. El token transporta usuarioId, nombreUsuario y expiracion.
 */
public final class JwtUtil {

    private JwtUtil() {
    }

    public static String generateToken(int usuarioId, String nombreUsuario, List<PermisoDTO> permisos) {
        long exp = (System.currentTimeMillis() / 1000L) + ApiConfig.JWT_EXPIRATION_SECONDS;
        String header = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
        String payload = "{\"usuarioId\":" + usuarioId
                + ",\"nombreUsuario\":\"" + escape(nombreUsuario)
                + "\",\"permisos\":" + permisosToJson(permisos)
                + ",\"exp\":" + exp + "}";

        String header64 = base64Url(header.getBytes(StandardCharsets.UTF_8));
        String payload64 = base64Url(payload.getBytes(StandardCharsets.UTF_8));
        String data = header64 + "." + payload64;
        return data + "." + hmacSha256(data);
    }

    public static AuthContext validateToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            return null;
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            return null;
        }

        String data = parts[0] + "." + parts[1];
        String expectedSignature = hmacSha256(data);
        if (!constantTimeEquals(expectedSignature, parts[2])) {
            return null;
        }

        String payload = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
        long exp = getLong(payload, "exp");
        if (exp <= 0 || exp < (System.currentTimeMillis() / 1000L)) {
            return null;
        }

        int usuarioId = (int) getLong(payload, "usuarioId");
        String nombreUsuario = getString(payload, "nombreUsuario");
        List<String> permisos = getStringArray(payload, "permisos");
        if (usuarioId <= 0 || nombreUsuario == null) {
            return null;
        }
        return new AuthContext(usuarioId, nombreUsuario, permisos);
    }

    private static String permisosToJson(List<PermisoDTO> permisos) {
        StringBuilder json = new StringBuilder("[");
        if (permisos != null) {
            for (int i = 0; i < permisos.size(); i++) {
                if (i > 0) {
                    json.append(',');
                }
                String nombre = permisos.get(i) == null ? "" : permisos.get(i).getNombre();
                json.append("\"").append(escape(nombre)).append("\"");
            }
        }
        json.append(']');
        return json.toString();
    }

    private static String hmacSha256(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec key = new SecretKeySpec(ApiConfig.JWT_SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(key);
            return base64Url(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo firmar JWT.", ex);
        }
    }

    private static String base64Url(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static boolean constantTimeEquals(String a, String b) {
        if (a == null || b == null) {
            return false;
        }
        int diff = a.length() ^ b.length();
        int max = Math.max(a.length(), b.length());
        for (int i = 0; i < max; i++) {
            char ca = i < a.length() ? a.charAt(i) : 0;
            char cb = i < b.length() ? b.charAt(i) : 0;
            diff |= ca ^ cb;
        }
        return diff == 0;
    }

    private static long getLong(String json, String field) {
        String key = "\"" + field + "\":";
        int index = json.indexOf(key);
        if (index < 0) {
            return -1;
        }
        int start = index + key.length();
        int end = start;
        while (end < json.length() && Character.isDigit(json.charAt(end))) {
            end++;
        }
        try {
            return Long.parseLong(json.substring(start, end));
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private static String getString(String json, String field) {
        String key = "\"" + field + "\":\"";
        int index = json.indexOf(key);
        if (index < 0) {
            return null;
        }
        int start = index + key.length();
        int end = json.indexOf('"', start);
        if (end < 0) {
            return null;
        }
        return json.substring(start, end).replace("\\\"", "\"");
    }

    private static List<String> getStringArray(String json, String field) {
        List<String> values = new ArrayList<String>();
        String key = "\"" + field + "\":[";
        int index = json.indexOf(key);
        if (index < 0) {
            return values;
        }
        int current = index + key.length();
        while (current < json.length()) {
            char c = json.charAt(current);
            if (c == ']') {
                return values;
            }
            if (c == '"') {
                int end = findStringEnd(json, current + 1);
                if (end < 0) {
                    return values;
                }
                values.add(json.substring(current + 1, end).replace("\\\"", "\""));
                current = end + 1;
            } else {
                current++;
            }
        }
        return values;
    }

    private static int findStringEnd(String text, int start) {
        boolean escape = false;
        for (int i = start; i < text.length(); i++) {
            char c = text.charAt(i);
            if (escape) {
                escape = false;
            } else if (c == '\\') {
                escape = true;
            } else if (c == '"') {
                return i;
            }
        }
        return -1;
    }

    private static String escape(String value) {
        return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
