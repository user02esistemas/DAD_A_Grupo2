// PanaderiaAPIREST/src/controller/venta/VentaController.java
package controller.venta;

import com.sun.net.httpserver.HttpExchange;
import dto.venta.DetalleVentaDTO;
import dto.venta.VentaDTO;
import http.JsonUtil;
import http.RequestUtil;
import http.ResponseUtil;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import rmi.RMIServiceLocator;
import security.AuthContext;
import security.PermissionGuard;
import security.Permisos;

/**
 * Controlador REST de ventas. Consume IVentaService por RMI.
 */
public class VentaController {

    private final RMIServiceLocator locator;

    public VentaController(RMIServiceLocator locator) {
        this.locator = locator;
    }

    public void handle(HttpExchange exchange, String path) throws IOException {
        try {
            String method = exchange.getRequestMethod();

            if ("POST".equalsIgnoreCase(method) && "/api/ventas".equals(path)) {
                AuthContext auth = PermissionGuard.requirePermission(exchange, Permisos.VENTAS_CREAR);
                if (auth == null) {
                    return;
                }
                // 1. Obtener el trabajadorId desde el token
                int usuarioId = auth.getUsuarioId();
                int trabajadorId = locator.personaService().obtenerTrabajadorIdPorUsuarioId(usuarioId);

                // 2. Parsear el JSON recibido
                VentaDTO venta = parseVenta(RequestUtil.readBody(exchange));

                // 3. SOBRESCRIBIR el trabajadorId (incluso si el cliente envió otro, lo ignoramos)
                venta.setTrabajadorId(trabajadorId);

                // 4. Registrar la venta
                ResponseUtil.created(exchange, locator.ventaService().registrarVenta(venta));
                return;
            }

            if ("GET".equalsIgnoreCase(method) && "/api/ventas".equals(path)) {
                if (PermissionGuard.requirePermission(exchange, Permisos.VENTAS_LISTAR) == null) {
                    return;
                }
                Date fechaInicio = parseDateQuery(exchange, "fechaInicio");
                Date fechaFin = parseDateQuery(exchange, "fechaFin");
                ResponseUtil.ok(exchange, locator.ventaService().listarVentas(fechaInicio, fechaFin));
                return;
            }

            if ("GET".equalsIgnoreCase(method) && path.startsWith("/api/ventas/") && path.endsWith("/detalle")) {
                if (PermissionGuard.requirePermission(exchange, Permisos.VENTAS_DETALLE) == null) {
                    return;
                }
                int ventaId = extractId(path, "/api/ventas/", "/detalle");
                ResponseUtil.ok(exchange, locator.ventaService().listarDetalleVenta(ventaId));
                return;
            }

            if ("GET".equalsIgnoreCase(method) && path.startsWith("/api/ventas/")) {
                if (PermissionGuard.requirePermission(exchange, Permisos.VENTAS_VER) == null) {
                    return;
                }
                int ventaId = extractId(path, "/api/ventas/", null);
                VentaDTO venta = locator.ventaService().buscarVentaPorId(ventaId);
                if (venta == null) {
                    ResponseUtil.error(exchange, 404, "Venta no encontrada.");
                    return;
                }
                ResponseUtil.ok(exchange, venta);
                return;
            }

            ResponseUtil.error(exchange, 404, "Endpoint de ventas no encontrado.");
        } catch (NumberFormatException ex) {
            ResponseUtil.error(exchange, 400, "El id de venta no es valido.");
        } catch (IllegalArgumentException ex) {
            ResponseUtil.error(exchange, 400, ex.getMessage());
        } catch (Exception ex) {
            ResponseUtil.error(exchange, 500, "Error al procesar ventas: " + ex.getMessage());
        }
    }

    private VentaDTO parseVenta(String json) {
        Integer trabajadorId = JsonUtil.getIntegerField(json, "trabajadorId");
        Integer metodoPagoId = JsonUtil.getIntegerField(json, "metodoPagoId");
        Integer comprobanteId = JsonUtil.getIntegerField(json, "comprobanteId");
        if (trabajadorId == null || metodoPagoId == null || comprobanteId == null) {
            throw new IllegalArgumentException("trabajadorId, metodoPagoId y comprobanteId son obligatorios.");
        }

        List<DetalleVentaDTO> detalles = parseDetalles(json);
        if (detalles.isEmpty()) {
            throw new IllegalArgumentException("La venta debe tener al menos un detalle.");
        }

        VentaDTO venta = new VentaDTO(trabajadorId, metodoPagoId, comprobanteId);
        venta.setClienteId(JsonUtil.getIntegerField(json, "clienteId"));
        venta.setSesionCajaId(JsonUtil.getIntegerField(json, "sesionCajaId"));
        venta.setDetalles(detalles);
        return venta;
    }

    private List<DetalleVentaDTO> parseDetalles(String json) {
        List<DetalleVentaDTO> detalles = new ArrayList<DetalleVentaDTO>();
        String arrayContent = extractArrayField(json, "detalles");
        if (arrayContent == null) {
            return detalles;
        }
        for (String item : splitJsonObjects(arrayContent)) {
            Integer productoId = JsonUtil.getIntegerField(item, "productoId");
            Integer cantidad = JsonUtil.getIntegerField(item, "cantidad");
            BigDecimal precioUnitario = JsonUtil.getBigDecimalField(item, "precioUnitario");
            if (productoId == null || cantidad == null) {
                throw new IllegalArgumentException("Cada detalle debe tener productoId y cantidad.");
            }
            detalles.add(new DetalleVentaDTO(productoId, cantidad, precioUnitario == null ? BigDecimal.ZERO : precioUnitario));
        }
        return detalles;
    }

    /**
     * Extrae el contenido crudo (sin corchetes) de un array JSON de primer
     * nivel.
     */
    private String extractArrayField(String json, String fieldName) {
        if (json == null) {
            return null;
        }
        String key = "\"" + fieldName + "\"";
        int keyIndex = json.indexOf(key);
        if (keyIndex < 0) {
            return null;
        }
        int colonIndex = json.indexOf(':', keyIndex + key.length());
        if (colonIndex < 0) {
            return null;
        }
        int start = json.indexOf('[', colonIndex);
        if (start < 0) {
            return null;
        }
        int depth = 0;
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '[') {
                depth++;
            } else if (c == ']') {
                depth--;
                if (depth == 0) {
                    return json.substring(start + 1, i);
                }
            }
        }
        return null;
    }

    /**
     * Divide el contenido de un array JSON en sus objetos {..} de primer nivel.
     */
    private List<String> splitJsonObjects(String arrayContent) {
        List<String> result = new ArrayList<String>();
        int depth = 0;
        int start = -1;
        for (int i = 0; i < arrayContent.length(); i++) {
            char c = arrayContent.charAt(i);
            if (c == '{') {
                if (depth == 0) {
                    start = i;
                }
                depth++;
            } else if (c == '}') {
                depth--;
                if (depth == 0 && start >= 0) {
                    result.add(arrayContent.substring(start, i + 1));
                    start = -1;
                }
            }
        }
        return result;
    }

    private int extractId(String path, String prefix, String suffix) {
        String value = path.substring(prefix.length());
        if (suffix != null) {
            value = value.substring(0, value.length() - suffix.length());
        }
        return Integer.parseInt(value);
    }

    private Date parseDateQuery(HttpExchange exchange, String name) {
        String value = RequestUtil.queryParam(exchange, name);
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            Date date = new SimpleDateFormat("yyyy-MM-dd").parse(value.trim());
            if ("fechaFin".equals(name)) {
                return new Date(date.getTime() + 86400000L);
            }
            return date;
        } catch (ParseException ex) {
            throw new IllegalArgumentException(name + " debe tener formato yyyy-MM-dd.");
        }
    }
}
