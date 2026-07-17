package controller.reporte;

import com.sun.net.httpserver.HttpExchange;
import http.ResponseUtil;
import http.RequestUtil;
import java.io.IOException;
import java.time.LocalDate;
import rmi.RMIServiceLocator;
import security.PermissionGuard;
import security.Permisos;

public class ReporteController {

    private final RMIServiceLocator locator;

    public ReporteController(RMIServiceLocator locator) {
        this.locator = locator;
    }

    public void handle(HttpExchange exchange, String path) throws IOException {
        try {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                ResponseUtil.error(exchange, 405, "Método no permitido.");
                return;
            }

            if (!"/api/reportes/ventas".equals(path)
                    && !"/api/reportes/ventas/rango".equals(path)
                    && !"/api/reportes/dashboard".equals(path)) {
                ResponseUtil.error(exchange, 404, "Recurso no encontrado.");
                return;
            }

            if (PermissionGuard.requirePermission(exchange, Permisos.REPORTES_LISTAR) == null) {
                return;
            }

            if ("/api/reportes/ventas".equals(path)) {
                String fecha = optionalDate(RequestUtil.queryParam(exchange, "fecha"), "fecha");
                ResponseUtil.ok(exchange, locator.reporteService().obtenerReporteVentas(fecha));

            } else if ("/api/reportes/ventas/rango".equals(path)) {
                String inicio = requiredDate(RequestUtil.queryParam(exchange, "fechaInicio"), "fechaInicio");
                String fin = requiredDate(RequestUtil.queryParam(exchange, "fechaFin"), "fechaFin");
                if (LocalDate.parse(inicio).isAfter(LocalDate.parse(fin))) {
                    throw new IllegalArgumentException("La fecha de inicio no puede ser posterior a la fecha de fin.");
                }
                ResponseUtil.ok(exchange, locator.reporteService().reporteVentasPorRango(inicio, fin));

            } else {
                ResponseUtil.ok(exchange, locator.reporteService().obtenerDashboard());
            }
        } catch (IllegalArgumentException ex) {
            ResponseUtil.error(exchange, 400, ex.getMessage());
        } catch (Exception ex) {
            System.err.println("Error al procesar reportes: " + ex.getMessage());
            ResponseUtil.error(exchange, 500, "No se pudo procesar el reporte.");
        }
    }

    private String optionalDate(String value, String field) {
        return value == null ? null : requiredDate(value, field);
    }

    private String requiredDate(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " es obligatorio y debe tener formato yyyy-MM-dd.");
        }
        try {
            return LocalDate.parse(value.trim()).toString();
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException(field + " debe tener formato yyyy-MM-dd.");
        }
    }
}
