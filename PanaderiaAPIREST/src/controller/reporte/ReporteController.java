package controller.reporte;

import com.sun.net.httpserver.HttpExchange;
import http.ResponseUtil;
import http.RequestUtil;
import java.io.IOException;
import rmi.RMIServiceLocator;
import security.PermissionGuard;
import security.Permisos;

public class ReporteController {
    private final RMIServiceLocator locator;

    public ReporteController(RMIServiceLocator locator) {
        this.locator = locator;
    }

    public void handle(HttpExchange exchange, String path) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            ResponseUtil.error(exchange, 405, "Método no permitido.");
            return;
        }

        // Proteger el acceso
        if (PermissionGuard.requirePermission(exchange, Permisos.CAJA_REPORTES_LISTAR) == null) {
            return;
        }

        try {
            if ("/api/reportes/ventas".equals(path)) {
                // Aquí podrías capturar parámetros de fecha si los necesitas
                String fecha = RequestUtil.queryParam(exchange, "fecha");
                ResponseUtil.ok(exchange, locator.reporteService().obtenerReporteVentas(fecha));
            } else {
                ResponseUtil.error(exchange, 404, "Endpoint de reporte no encontrado.");
            }
        } catch (Exception ex) {
            ResponseUtil.error(exchange, 500, "Error en reporte: " + ex.getMessage());
        }
    }
}