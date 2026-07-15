package controller.producto;

import com.sun.net.httpserver.HttpExchange;
import http.RequestUtil;
import http.ResponseUtil;
import java.io.IOException;
import rmi.RMIServiceLocator;
import security.Permisos;
import security.PermissionGuard;

/** Controlador REST base de productos. Consume IProductoService por RMI. */
public class ProductoController {

    private final RMIServiceLocator locator;

    public ProductoController(RMIServiceLocator locator) {
        this.locator = locator;
    }

    public void handle(HttpExchange exchange, String path) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            ResponseUtil.error(exchange, 405, "Metodo no permitido.");
            return;
        }
        try {
            if ("/api/productos".equals(path)) {
                if (PermissionGuard.requirePermission(exchange, Permisos.PRODUCTOS_LISTAR) == null) {
                    return;
                }
                String texto = RequestUtil.queryParam(exchange, "texto");
                ResponseUtil.ok(exchange, locator.productoService().listarProductos(texto));
                return;
            }

            if (path.startsWith("/api/productos/") && path.endsWith("/precios")) {
                if (PermissionGuard.requirePermission(exchange, Permisos.PRECIOS_LISTAR) == null) {
                    return;
                }
                int productoId = extractId(path, "/api/productos/", "/precios");
                ResponseUtil.ok(exchange, locator.productoService().listarPreciosPorProducto(productoId));
                return;
            }

            if (path.startsWith("/api/productos/") && path.endsWith("/stock")) {
                if (PermissionGuard.requirePermission(exchange, Permisos.PRODUCTOS_VER) == null) {
                    return;
                }
                int productoId = extractId(path, "/api/productos/", "/stock");
                ResponseUtil.ok(exchange, locator.productoService().consultarStock(productoId));
                return;
            }

            if (path.startsWith("/api/productos/")) {
                if (PermissionGuard.requirePermission(exchange, Permisos.PRODUCTOS_VER) == null) {
                    return;
                }
                int productoId = extractId(path, "/api/productos/", null);
                Object producto = locator.productoService().buscarProductoPorId(productoId);
                if (producto == null) {
                    ResponseUtil.error(exchange, 404, "Producto no encontrado.");
                    return;
                }
                ResponseUtil.ok(exchange, producto);
                return;
            }

            ResponseUtil.error(exchange, 404, "Endpoint de productos no encontrado.");
        } catch (NumberFormatException ex) {
            ResponseUtil.error(exchange, 400, "El id de producto no es valido.");
        } catch (Exception ex) {
            ResponseUtil.error(exchange, 500, "Error al consultar productos: " + ex.getMessage());
        }
    }

    private int extractId(String path, String prefix, String suffix) {
        String value = path.substring(prefix.length());
        if (suffix != null) {
            value = value.substring(0, value.length() - suffix.length());
        }
        return Integer.parseInt(value);
    }
}