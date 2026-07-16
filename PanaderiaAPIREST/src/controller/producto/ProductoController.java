package controller.producto;

import com.sun.net.httpserver.HttpExchange;
import dto.producto.ProductoDTO;
import http.JsonUtil;
import http.RequestUtil;
import http.ResponseUtil;
import java.io.IOException;
import java.math.BigDecimal;
import rmi.RMIServiceLocator;
import security.AuthContext;
import security.PermissionGuard;
import security.Permisos;

/** Controlador REST del modulo productos. Consume IProductoService por RMI. */
public class ProductoController {

    private final RMIServiceLocator locator;

    public ProductoController(RMIServiceLocator locator) {
        this.locator = locator;
    }

    public void handle(HttpExchange exchange, String path) throws IOException {

        try {

            String method = exchange.getRequestMethod();

            /* =========================
               LISTAR PRODUCTOS
            ========================== */
            if ("GET".equalsIgnoreCase(method) && "/api/productos".equals(path)) {

                if (PermissionGuard.requirePermission(exchange, Permisos.PRODUCTOS_LISTAR) == null) {
                    return;
                }

                String texto = RequestUtil.queryParam(exchange, "texto");

                ResponseUtil.ok(exchange,
                        locator.productoService().listarProductos(texto));

                return;
            }

            /* =========================
               VER STOCK
            ========================== */
            if ("GET".equalsIgnoreCase(method)
                    && path.startsWith("/api/productos/")
                    && path.endsWith("/stock")) {

                if (PermissionGuard.requirePermission(exchange, Permisos.PRODUCTOS_VER) == null) {
                    return;
                }

                int productoId = extractProductId(path, true);

                ResponseUtil.ok(exchange,
                        locator.productoService().consultarStock(productoId));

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

            /* =========================
               VER PRODUCTO
            ========================== */
            if ("GET".equalsIgnoreCase(method)
                    && path.startsWith("/api/productos/")) {

                if (PermissionGuard.requirePermission(exchange, Permisos.PRODUCTOS_VER) == null) {
                    return;
                }

                int productoId = extractProductId(path, false);

                ProductoDTO producto =
                        locator.productoService().buscarProductoPorId(productoId);

                if (producto == null) {
                    ResponseUtil.error(exchange, 404,
                            "Producto no encontrado.");
                    return;
                }

                ResponseUtil.ok(exchange, producto);

                return;
            }

            /* =========================
               REGISTRAR PRODUCTO
            ========================== */
            if ("POST".equalsIgnoreCase(method)
                    && "/api/productos".equals(path)) {

                AuthContext auth =
                        PermissionGuard.requirePermission(exchange,
                                Permisos.PRODUCTOS_CREAR);

                if (auth == null) {
                    return;
                }

                ProductoDTO producto =
                        parseProducto(RequestUtil.readBody(exchange));

                ResponseUtil.created(exchange,
                        locator.productoService().registrarProducto(producto));

                return;
            }

            /* =========================
               ACTUALIZAR PRODUCTO
            ========================== */
            if ("PUT".equalsIgnoreCase(method)
                    && "/api/productos".equals(path)) {

                AuthContext auth =
                        PermissionGuard.requirePermission(exchange,
                                Permisos.PRODUCTOS_EDITAR);

                if (auth == null) {
                    return;
                }

                String body = RequestUtil.readBody(exchange);

                ProductoDTO producto = parseProducto(body);

                Integer productoId =
                        JsonUtil.getIntegerField(body, "productoId");

                if (productoId == null) {
                    ResponseUtil.error(exchange, 400,
                            "El id del producto es obligatorio.");
                    return;
                }

                producto.setProductoId(productoId);

                ProductoDTO actualizado =
                        locator.productoService().actualizarProducto(producto);

                if (actualizado == null) {
                    ResponseUtil.error(exchange, 404,
                            "Producto no encontrado.");
                    return;
                }

                ResponseUtil.ok(exchange, actualizado);

                return;
            }

            /* =========================
               ELIMINAR PRODUCTO
            ========================== */
            if ("DELETE".equalsIgnoreCase(method)
                    && path.startsWith("/api/productos/")) {

                AuthContext auth =
                        PermissionGuard.requirePermission(exchange,
                                Permisos.PRODUCTOS_ELIMINAR);

                if (auth == null) {
                    return;
                }

                int productoId = extractProductId(path, false);

                boolean eliminado =
                        locator.productoService().eliminarProducto(productoId);

                if (!eliminado) {
                    ResponseUtil.error(exchange, 404,
                            "Producto no encontrado.");
                    return;
                }

                ResponseUtil.ok(exchange,
                        "Producto eliminado correctamente.");

                return;
            }

            ResponseUtil.error(exchange, 404,
                    "Endpoint de productos no encontrado.");

        } catch (NumberFormatException ex) {

            ResponseUtil.error(exchange, 400,
                    "El id de producto no es valido.");

        } catch (IllegalArgumentException ex) {

            ResponseUtil.error(exchange, 400,
                    ex.getMessage());

        } catch (Exception ex) {

            ResponseUtil.error(exchange, 500,
                    "Error al procesar productos: " + ex.getMessage());

        }

    }

    private ProductoDTO parseProducto(String json) {

        ProductoDTO dto = new ProductoDTO();

        String nombre = JsonUtil.getStringField(json, "nombre");

        Integer categoriaId =
                JsonUtil.getIntegerField(json, "categoriaId");

        Integer unidadMedidaId =
                JsonUtil.getIntegerField(json, "unidadMedidaId");

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }

        if (categoriaId == null) {
            throw new IllegalArgumentException("La categoria es obligatoria.");
        }

        if (unidadMedidaId == null) {
            throw new IllegalArgumentException("La unidad de medida es obligatoria.");
        }

        dto.setNombre(nombre);
        dto.setDescripcion(JsonUtil.getStringField(json, "descripcion"));
        dto.setCategoriaId(categoriaId);

        dto.setStock(
                defaultInteger(JsonUtil.getIntegerField(json, "stock"))
        );

        dto.setUnidadVentaMinima(
                defaultInteger(JsonUtil.getIntegerField(json, "unidadVentaMinima"))
        );

        dto.setUnidadMedidaId(unidadMedidaId);

        BigDecimal medida =
                JsonUtil.getBigDecimalField(json, "medida");

        dto.setMedida(medida);

        dto.setFoto(JsonUtil.getStringField(json, "foto"));

        return dto;

    }

    private int defaultInteger(Integer value) {
        return value == null ? 0 : value;
    }

    private int extractProductId(String path, boolean stockPath) {

        String value = path.substring("/api/productos/".length());

        if (stockPath) {
            value = value.substring(0,
                    value.length() - "/stock".length());
        }

        return Integer.parseInt(value);

    }
}