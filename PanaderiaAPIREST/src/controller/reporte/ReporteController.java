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
        try {
            if (!PermissionGuard.check(exchange, Permisos.CAJA_REPORTES_LISTAR)) return;

            if ("GET".equals(exchange.getRequestMethod()) && "/api/reportes/ventas".equals(path)) {
                String fecha = RequestUtil.queryParam(exchange, "fecha");
                ResponseUtil.ok(exchange, locator.reporteService().obtenerReporteVentas(fecha));

            } else if ("GET".equals(exchange.getRequestMethod()) && "/api/reportes/ventas/rango".equals(path)) {
                String inicio = RequestUtil.queryParam(exchange, "fechaInicio");
                String fin    = RequestUtil.queryParam(exchange, "fechaFin");
                ResponseUtil.ok(exchange, locator.reporteService().reporteVentasPorRango(inicio, fin));

            } else if ("GET".equals(exchange.getRequestMethod()) && "/api/reportes/dashboard".equals(path)) {
                ResponseUtil.ok(exchange, locator.reporteService().obtenerDashboard());

            } else {
                // CORRECCIÓN: Se usa el código 404 explícito
                ResponseUtil.error(exchange, 404, "Recurso no encontrado");
            }
        } catch (Exception e) {
            // CORRECCIÓN: Se agrega el código 500 para errores de servidor
            ResponseUtil.error(exchange, 500, "Error en reportes: " + e.getMessage());
        }
    }
}