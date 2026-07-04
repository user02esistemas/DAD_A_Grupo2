package http;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import response.ApiResponse;

/** Utilidad para enviar respuestas HTTP con JSON y codificacion UTF-8. */
public final class ResponseUtil {

    private ResponseUtil() {
    }

    public static void ok(HttpExchange exchange, Object data) throws IOException {
        json(exchange, 200, new ApiResponse(true, "OK", data));
    }

    public static void created(HttpExchange exchange, Object data) throws IOException {
        json(exchange, 201, new ApiResponse(true, "Creado", data));
    }

    public static void error(HttpExchange exchange, int status, String message) throws IOException {
        json(exchange, status, new ApiResponse(false, message, null));
    }

    public static void json(HttpExchange exchange, int status, ApiResponse response) throws IOException {
        CorsUtil.apply(exchange);
        byte[] bytes = JsonUtil.toJson(response).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
