package controller.health;

import com.sun.net.httpserver.HttpExchange;
import config.ApiConfig;
import http.ResponseUtil;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Endpoint publico para comprobar que la API esta levantada. */
public class HealthController {

    public void handle(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            ResponseUtil.error(exchange, 405, "Metodo no permitido.");
            return;
        }
        Map<String, Object> data = new LinkedHashMap<String, Object>();
        data.put("api", "PanaderiaAPIREST");
        data.put("status", "UP");
        data.put("rmiHost", ApiConfig.RMI_HOST);
        data.put("rmiPort", ApiConfig.RMI_PORT);
        ResponseUtil.ok(exchange, data);
    }
}
