package controller.producto;

import com.sun.net.httpserver.HttpExchange;
import dto.producto.ProductoDTO;
import dto.producto.SurtidoDTO;
import http.JsonUtil;
import http.RequestUtil;
import http.ResponseUtil;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import rmi.RMIServiceLocator;
import rmi.ValidationException;
import security.PermissionGuard;
import security.Permisos;

/** Endpoints REST administrativos y de POS para surtidos. */
public class SurtidoController {

    private final RMIServiceLocator locator;

    public SurtidoController(RMIServiceLocator locator) {
        this.locator = locator;
    }

    public void handle(HttpExchange exchange, String path) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            if ("GET".equalsIgnoreCase(method) && "/api/surtidos/disponibles".equals(path)) {
                if (PermissionGuard.requirePermission(exchange, Permisos.VENTAS_CREAR) == null) return;
                ResponseUtil.ok(exchange, locator.productoService().listarSurtidos());
                return;
            }
            if ("GET".equalsIgnoreCase(method) && "/api/surtidos/productos-disponibles".equals(path)) {
                if (PermissionGuard.requirePermission(exchange, Permisos.SURTIDOS_LISTAR) == null) return;
                List<ProductoDTO> productos = locator.productoService().listarProductos(RequestUtil.queryParam(exchange, "texto"));
                ResponseUtil.ok(exchange, productos);
                return;
            }
            if (path.startsWith("/api/surtidos/") && path.endsWith("/sugerencia")) {
                handleSugerencia(exchange, path, method);
                return;
            }
            if (path.startsWith("/api/surtidos/") && path.endsWith("/activar")) {
                handleActivar(exchange, path, method);
                return;
            }
            if ("GET".equalsIgnoreCase(method) && "/api/surtidos".equals(path)) {
                if (PermissionGuard.requirePermission(exchange, Permisos.SURTIDOS_LISTAR) == null) return;
                if (RequestUtil.queryParam(exchange, "page") != null) {
                    ResponseUtil.ok(exchange, locator.productoService().listarSurtidosPaginado(
                            RequestUtil.queryParam(exchange, "texto"), RequestUtil.queryParam(exchange, "estado"),
                            queryInteger(exchange, "page", 1), queryInteger(exchange, "size", 10),
                            RequestUtil.queryParam(exchange, "sort"), RequestUtil.queryParam(exchange, "dir")));
                } else {
                    ResponseUtil.ok(exchange, locator.productoService().listarSurtidos());
                }
                return;
            }
            if ("POST".equalsIgnoreCase(method) && "/api/surtidos".equals(path)) {
                if (PermissionGuard.requirePermission(exchange, Permisos.SURTIDOS_CREAR) == null) return;
                ResponseUtil.created(exchange, locator.productoService().registrarSurtido(parseSurtido(RequestUtil.readBody(exchange))));
                return;
            }
            if (path.startsWith("/api/surtidos/")) {
                handlePorId(exchange, path, method);
                return;
            }
            ResponseUtil.error(exchange, 404, "Endpoint de surtidos no encontrado.");
        } catch (ValidationException ex) {
            ResponseUtil.error(exchange, 400, ex.getMessage());
        } catch (NumberFormatException ex) {
            ResponseUtil.error(exchange, 400, "El identificador de surtido no es valido.");
        } catch (IllegalArgumentException ex) {
            ResponseUtil.error(exchange, 400, ex.getMessage());
        } catch (Exception ex) {
            ResponseUtil.error(exchange, 500, "Error al procesar surtidos: " + ex.getMessage());
        }
    }

    private void handlePorId(HttpExchange exchange, String path, String method) throws Exception {
        int surtidoId = extractId(path, "/api/surtidos/", null);
        if ("GET".equalsIgnoreCase(method)) {
            if (PermissionGuard.requirePermission(exchange, Permisos.SURTIDOS_LISTAR) == null) return;
            SurtidoDTO surtido = locator.productoService().buscarSurtidoPorId(surtidoId);
            if (surtido == null) { ResponseUtil.error(exchange, 404, "Surtido no encontrado."); return; }
            ResponseUtil.ok(exchange, surtido);
            return;
        }
        if ("PUT".equalsIgnoreCase(method)) {
            if (PermissionGuard.requirePermission(exchange, Permisos.SURTIDOS_EDITAR) == null) return;
            SurtidoDTO surtido = parseSurtido(RequestUtil.readBody(exchange));
            surtido.setSurtidoId(surtidoId);
            SurtidoDTO actualizado = locator.productoService().actualizarSurtido(surtido);
            if (actualizado == null) { ResponseUtil.error(exchange, 404, "Surtido no encontrado o inactivo."); return; }
            ResponseUtil.ok(exchange, actualizado);
            return;
        }
        if ("DELETE".equalsIgnoreCase(method)) {
            if (PermissionGuard.requirePermission(exchange, Permisos.SURTIDOS_DESACTIVAR) == null) return;
            if (!locator.productoService().desactivarSurtido(surtidoId)) { ResponseUtil.error(exchange, 404, "Surtido no encontrado o ya inactivo."); return; }
            ResponseUtil.ok(exchange, "Surtido desactivado correctamente.");
            return;
        }
        ResponseUtil.error(exchange, 405, "Metodo no permitido para surtido.");
    }

    private void handleActivar(HttpExchange exchange, String path, String method) throws Exception {
        if (!"PUT".equalsIgnoreCase(method)) { ResponseUtil.error(exchange, 405, "Metodo no permitido para activar surtido."); return; }
        if (PermissionGuard.requirePermission(exchange, Permisos.SURTIDOS_ACTIVAR) == null) return;
        int surtidoId = extractId(path, "/api/surtidos/", "/activar");
        if (!locator.productoService().activarSurtido(surtidoId)) { ResponseUtil.error(exchange, 404, "Surtido no encontrado o ya activo."); return; }
        ResponseUtil.ok(exchange, "Surtido activado correctamente.");
    }

    private void handleSugerencia(HttpExchange exchange, String path, String method) throws Exception {
        if (!"POST".equalsIgnoreCase(method)) { ResponseUtil.error(exchange, 405, "Metodo no permitido para sugerencia de surtido."); return; }
        if (PermissionGuard.requirePermission(exchange, Permisos.VENTAS_CREAR) == null) return;
        int surtidoId = extractId(path, "/api/surtidos/", "/sugerencia");
        String body = RequestUtil.readBody(exchange);
        BigDecimal presupuesto = JsonUtil.getBigDecimalField(body, "presupuesto");
        Integer nombrePrecioId = JsonUtil.getIntegerField(body, "nombrePrecioId");
        if (presupuesto == null || presupuesto.compareTo(BigDecimal.ZERO) <= 0 || nombrePrecioId == null || nombrePrecioId <= 0) {
            throw new IllegalArgumentException("El presupuesto y la lista de precio son obligatorios.");
        }
        ResponseUtil.ok(exchange, locator.productoService().sugerirSurtido(surtidoId, presupuesto, nombrePrecioId));
    }

    private SurtidoDTO parseSurtido(String json) {
        String nombre = JsonUtil.getStringField(json, "nombre");
        if (nombre == null || nombre.trim().isEmpty()) throw new IllegalArgumentException("El nombre del surtido es obligatorio.");
        SurtidoDTO surtido = new SurtidoDTO();
        surtido.setNombre(nombre.trim());
        surtido.setProductoIds(parseIntegerArray(json, "productoIds"));
        return surtido;
    }

    private List<Integer> parseIntegerArray(String json, String field) {
        String key = "\"" + field + "\"";
        int keyIndex = json == null ? -1 : json.indexOf(key);
        if (keyIndex < 0) return new ArrayList<Integer>();
        int start = json.indexOf('[', keyIndex + key.length());
        int end = start < 0 ? -1 : json.indexOf(']', start);
        if (start < 0 || end < 0) throw new IllegalArgumentException(field + " debe ser un arreglo de identificadores.");
        String content = json.substring(start + 1, end).trim();
        List<Integer> ids = new ArrayList<Integer>();
        if (content.isEmpty()) return ids;
        for (String value : content.split(",")) ids.add(Integer.valueOf(value.trim()));
        return ids;
    }

    private int extractId(String path, String prefix, String suffix) {
        String value = path.substring(prefix.length());
        if (suffix != null) value = value.substring(0, value.length() - suffix.length());
        if (value.indexOf('/') >= 0 || value.trim().isEmpty()) throw new NumberFormatException();
        return Integer.parseInt(value);
    }

    private int queryInteger(HttpExchange exchange, String name, int defaultValue) {
        String value = RequestUtil.queryParam(exchange, name);
        return value == null || value.trim().isEmpty() ? defaultValue : Integer.parseInt(value.trim());
    }
}
