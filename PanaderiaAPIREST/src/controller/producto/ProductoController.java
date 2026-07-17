package controller.producto;

import com.sun.net.httpserver.HttpExchange;
import dto.producto.PrecioDTO;
import dto.producto.ProductoDTO;
import http.JsonUtil;
import http.RequestUtil;
import http.ResponseUtil;
import http.UploadUtil;
import java.io.IOException;
import java.math.BigDecimal;
import rmi.RMIServiceLocator;
import rmi.ValidationException;
import security.AuthContext;
import security.PermissionGuard;
import security.Permisos;

/**
 * Controlador REST del modulo productos. Consume IProductoService por RMI.
 */
public class ProductoController {

    private final RMIServiceLocator locator;

    public ProductoController(RMIServiceLocator locator) {
        this.locator = locator;
    }

    public void handle(HttpExchange exchange, String path) throws IOException {
        try {
            String method = exchange.getRequestMethod();

            if ("GET".equalsIgnoreCase(method) && "/api/productos".equals(path)) {
                String texto = RequestUtil.queryParam(exchange, "texto");
                String conPrecios = RequestUtil.queryParam(exchange, "conPrecios");

                if ("true".equalsIgnoreCase(conPrecios)) {
                    AuthContext auth = PermissionGuard.requireAuth(exchange);
                    if (auth == null) {
                        return;
                    }
                    if (!auth.tienePermiso(Permisos.PRODUCTOS_LISTAR)
                            && !auth.tienePermiso(Permisos.PRECIOS_LISTAR)) {
                        ResponseUtil.error(exchange, 403, "No tiene permiso para listar productos con precios.");
                        return;
                    }
                    ResponseUtil.ok(exchange, locator.productoService().listarProductosConPrecios(texto));
                    return;
                }

                if (PermissionGuard.requirePermission(exchange, Permisos.PRODUCTOS_LISTAR) == null) {
                    return;
                }

                // Si no, comportamiento original
                if (RequestUtil.queryParam(exchange, "page") != null) {
                    ResponseUtil.ok(exchange, locator.productoService().listarProductosPaginado(
                            texto,
                            queryInteger(exchange, "categoriaId"),
                            queryBoolean(exchange, "stockBajo"),
                            RequestUtil.queryParam(exchange, "estado"),
                            queryInteger(exchange, "page", 1),
                            queryInteger(exchange, "size", 10),
                            RequestUtil.queryParam(exchange, "sort"),
                            RequestUtil.queryParam(exchange, "dir")
                    ));
                    return;
                }

                ResponseUtil.ok(exchange, locator.productoService().listarProductos(texto));
                return;
            }

            if ("POST".equalsIgnoreCase(method) && "/api/productos".equals(path)) {
                AuthContext auth = PermissionGuard.requirePermission(exchange, Permisos.PRODUCTOS_CREAR);
                if (auth == null) {
                    return;
                }
                ProductoDTO producto = parseProducto(RequestUtil.readBody(exchange));
                ResponseUtil.created(exchange, locator.productoService().registrarProducto(producto));
                return;
            }

            if (path.startsWith("/api/productos/") && path.endsWith("/imagen")) {
                handleImagen(exchange, path, method);
                return;
            }

            if (path.startsWith("/api/productos/") && path.endsWith("/activar")) {
                handleActivarProducto(exchange, path, method);
                return;
            }

            if (isPrecioPorIdPath(path)) {
                handlePrecioPorId(exchange, path, method);
                return;
            }

            if (path.startsWith("/api/productos/") && path.endsWith("/precios")) {
                handlePrecios(exchange, path, method);
                return;
            }

            if (path.startsWith("/api/productos/") && path.endsWith("/stock")) {
                handleStock(exchange, path, method);
                return;
            }

            if (path.startsWith("/api/productos/")) {
                handleProductoPorId(exchange, path, method);
                return;
            }

            ResponseUtil.error(exchange, 404, "Endpoint de productos no encontrado.");
        } catch (ValidationException ex) {
            ResponseUtil.error(exchange, 400, ex.getMessage());
        } catch (NumberFormatException ex) {
            ResponseUtil.error(exchange, 400, "El id de producto no es valido.");
        } catch (IllegalArgumentException ex) {
            ResponseUtil.error(exchange, 400, ex.getMessage());
        } catch (Exception ex) {
            ResponseUtil.error(exchange, 500, "Error al procesar productos: " + ex.getMessage());
        }
    }

    private void handleProductoPorId(HttpExchange exchange, String path, String method) throws Exception {
        int productoId = extractId(path, "/api/productos/", null);

        if ("GET".equalsIgnoreCase(method)) {
            if (PermissionGuard.requirePermission(exchange, Permisos.PRODUCTOS_VER) == null) {
                return;
            }
            ProductoDTO producto = locator.productoService().buscarProductoPorId(productoId);
            if (producto == null) {
                ResponseUtil.error(exchange, 404, "Producto no encontrado.");
                return;
            }
            ResponseUtil.ok(exchange, producto);
            return;
        }

        if ("PUT".equalsIgnoreCase(method)) {
            AuthContext auth = PermissionGuard.requirePermission(exchange, Permisos.PRODUCTOS_EDITAR);
            if (auth == null) {
                return;
            }
            ProductoDTO producto = parseProducto(RequestUtil.readBody(exchange));
            producto.setProductoId(productoId);
            ProductoDTO actualizado = locator.productoService().actualizarProducto(producto);
            if (actualizado == null) {
                ResponseUtil.error(exchange, 404, "Producto no encontrado.");
                return;
            }
            ResponseUtil.ok(exchange, actualizado);
            return;
        }

        if ("DELETE".equalsIgnoreCase(method)) {
            AuthContext auth = PermissionGuard.requirePermission(exchange, Permisos.PRODUCTOS_ELIMINAR);
            if (auth == null) {
                return;
            }
            boolean eliminado = locator.productoService().eliminarProducto(productoId);
            if (!eliminado) {
                ResponseUtil.error(exchange, 404, "Producto no encontrado.");
                return;
            }
            ResponseUtil.ok(exchange, "Producto desactivado correctamente.");
            return;
        }

        ResponseUtil.error(exchange, 405, "Metodo no permitido para productos.");
    }

    private void handleStock(HttpExchange exchange, String path, String method) throws Exception {
        int productoId = extractId(path, "/api/productos/", "/stock");

        if ("GET".equalsIgnoreCase(method)) {
            if (PermissionGuard.requirePermission(exchange, Permisos.PRODUCTOS_VER) == null) {
                return;
            }
            ProductoDTO producto = locator.productoService().buscarProductoPorId(productoId);
            if (producto == null) {
                ResponseUtil.error(exchange, 404, "Producto no encontrado.");
                return;
            }
            ResponseUtil.ok(exchange, locator.productoService().consultarStock(productoId));
            return;
        }

        if ("PUT".equalsIgnoreCase(method)) {
            AuthContext auth = PermissionGuard.requirePermission(exchange, Permisos.PRODUCTOS_EDITAR);
            if (auth == null) {
                return;
            }
            String body = RequestUtil.readBody(exchange);
            Integer stock = JsonUtil.getIntegerField(body, "stock");
            if (stock == null) {
                stock = JsonUtil.getIntegerField(body, "nuevoStock");
            }
            if (stock == null) {
                throw new IllegalArgumentException("El stock es obligatorio.");
            }
            if (stock < 0) {
                throw new IllegalArgumentException("El stock no puede ser negativo.");
            }
            boolean actualizado = locator.productoService().actualizarStock(productoId, stock);
            if (!actualizado) {
                ResponseUtil.error(exchange, 404, "Producto no encontrado.");
                return;
            }
            ResponseUtil.ok(exchange, locator.productoService().consultarStock(productoId));
            return;
        }

        ResponseUtil.error(exchange, 405, "Metodo no permitido para stock de producto.");
    }

    private void handlePrecios(HttpExchange exchange, String path, String method) throws Exception {
        int productoId = extractId(path, "/api/productos/", "/precios");

        if ("GET".equalsIgnoreCase(method)) {
            if (PermissionGuard.requirePermission(exchange, Permisos.PRECIOS_LISTAR) == null) {
                return;
            }
            ProductoDTO producto = locator.productoService().buscarProductoPorId(productoId);
            if (producto == null) {
                ResponseUtil.error(exchange, 404, "Producto no encontrado.");
                return;
            }
            ResponseUtil.ok(exchange, producto.getPrecios());
            return;
        }

        if ("POST".equalsIgnoreCase(method)) {
            AuthContext auth = PermissionGuard.requirePermission(exchange, Permisos.PRECIOS_CREAR);
            if (auth == null) {
                return;
            }
            if (locator.productoService().buscarProductoPorId(productoId) == null) {
                ResponseUtil.error(exchange, 404, "Producto no encontrado.");
                return;
            }
            PrecioDTO precio = parsePrecio(RequestUtil.readBody(exchange));
            precio.setProductoId(productoId);
            ResponseUtil.created(exchange, locator.productoService().guardarPrecio(precio));
            return;
        }

        ResponseUtil.error(exchange, 405, "Metodo no permitido para precios de producto.");
    }

    private void handlePrecioPorId(HttpExchange exchange, String path, String method) throws Exception {
        int productoId = extractId(path.substring(0, path.indexOf("/precios/")), "/api/productos/", null);
        int precioId = extractId(path, "/api/productos/" + productoId + "/precios/", null);

        if ("PUT".equalsIgnoreCase(method)) {
            AuthContext auth = PermissionGuard.requirePermission(exchange, Permisos.PRECIOS_EDITAR);
            if (auth == null) {
                return;
            }
            if (locator.productoService().buscarProductoPorId(productoId) == null) {
                ResponseUtil.error(exchange, 404, "Producto no encontrado.");
                return;
            }
            PrecioDTO precio = parsePrecio(RequestUtil.readBody(exchange));
            precio.setProductoId(productoId);
            precio.setPrecioId(precioId);
            PrecioDTO guardado = locator.productoService().guardarPrecio(precio);
            if (guardado == null) {
                ResponseUtil.error(exchange, 404, "Precio no encontrado.");
                return;
            }
            ResponseUtil.ok(exchange, guardado);
            return;
        }

        if ("DELETE".equalsIgnoreCase(method)) {
            AuthContext auth = PermissionGuard.requirePermission(exchange, Permisos.PRECIOS_ELIMINAR);
            if (auth == null) {
                return;
            }
            boolean eliminado = locator.productoService().eliminarPrecio(productoId, precioId);
            if (!eliminado) {
                ResponseUtil.error(exchange, 404, "Precio no encontrado.");
                return;
            }
            ResponseUtil.ok(exchange, "Precio desactivado correctamente.");
            return;
        }

        ResponseUtil.error(exchange, 405, "Metodo no permitido para precio de producto.");
    }

    private ProductoDTO parseProducto(String json) {
        ProductoDTO dto = new ProductoDTO();
        String nombre = JsonUtil.getStringField(json, "nombre");
        Integer categoriaId = JsonUtil.getIntegerField(json, "categoriaId");
        Integer unidadMedidaId = JsonUtil.getIntegerField(json, "unidadMedidaId");

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        if (categoriaId == null) {
            throw new IllegalArgumentException("La categoria es obligatoria.");
        }
        if (unidadMedidaId == null) {
            throw new IllegalArgumentException("La unidad de medida es obligatoria.");
        }

        dto.setNombre(nombre.trim());
        dto.setDescripcion(JsonUtil.getStringField(json, "descripcion"));
        dto.setCategoriaId(categoriaId);
        dto.setStock(defaultInteger(JsonUtil.getIntegerField(json, "stock")));
        dto.setUnidadVentaMinima(defaultInteger(JsonUtil.getIntegerField(json, "unidadVentaMinima")));
        dto.setUnidadMedidaId(unidadMedidaId);

        BigDecimal medida = JsonUtil.getBigDecimalField(json, "medida");
        dto.setMedida(medida);
        dto.setFoto(JsonUtil.getStringField(json, "foto"));
        return dto;
    }

    private int defaultInteger(Integer value) {
        return value == null ? 0 : value;
    }

    private PrecioDTO parsePrecio(String json) {
        Integer nombreId = JsonUtil.getIntegerField(json, "nombreId");
        BigDecimal precioValor = JsonUtil.getBigDecimalField(json, "precio");

        if (nombreId == null) {
            throw new IllegalArgumentException("El nombre de precio es obligatorio.");
        }
        if (precioValor == null) {
            throw new IllegalArgumentException("El precio es obligatorio.");
        }
        if (precioValor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor a cero.");
        }

        PrecioDTO dto = new PrecioDTO();
        dto.setNombreId(nombreId);
        dto.setPrecio(precioValor);
        return dto;
    }

    private boolean isPrecioPorIdPath(String path) {
        return path.startsWith("/api/productos/") && path.indexOf("/precios/") > 0;
    }

    private int extractId(String path, String prefix, String suffix) {
        String value = path.substring(prefix.length());
        if (suffix != null) {
            value = value.substring(0, value.length() - suffix.length());
        }
        if (value.indexOf('/') >= 0 || value.trim().isEmpty()) {
            throw new NumberFormatException("Ruta de producto invalida.");
        }
        return Integer.parseInt(value);
    }

    private void handleImagen(HttpExchange exchange, String path, String method) throws Exception {
        int productoId = extractId(path, "/api/productos/", "/imagen");
        AuthContext auth = PermissionGuard.requirePermission(exchange, Permisos.PRODUCTOS_EDITAR);
        if (auth == null) {
            return;
        }

        ProductoDTO producto = locator.productoService().buscarProductoPorId(productoId);
        if (producto == null) {
            ResponseUtil.error(exchange, 404, "Producto no encontrado.");
            return;
        }

        if ("POST".equalsIgnoreCase(method)) {
            String dataUrl = JsonUtil.getStringField(RequestUtil.readBody(exchange), "imagen");
            String ruta = UploadUtil.guardarImagenProducto(productoId, dataUrl);
            if (!locator.productoService().actualizarFoto(productoId, ruta)) {
                UploadUtil.eliminarImagenLocal(ruta);
                ResponseUtil.error(exchange, 404, "Producto no encontrado.");
                return;
            }
            UploadUtil.eliminarImagenLocal(producto.getFoto());
            producto.setFoto(ruta);
            ResponseUtil.ok(exchange, producto);
            return;
        }

        if ("DELETE".equalsIgnoreCase(method)) {
            if (!locator.productoService().actualizarFoto(productoId, null)) {
                ResponseUtil.error(exchange, 404, "Producto no encontrado.");
                return;
            }
            UploadUtil.eliminarImagenLocal(producto.getFoto());
            producto.setFoto(null);
            ResponseUtil.ok(exchange, producto);
            return;
        }

        ResponseUtil.error(exchange, 405, "Metodo no permitido para imagen de producto.");
    }

    private void handleActivarProducto(HttpExchange exchange, String path, String method) throws Exception {
        if (!"PUT".equalsIgnoreCase(method)) {
            ResponseUtil.error(exchange, 405, "Metodo no permitido para activar producto.");
            return;
        }

        AuthContext auth = PermissionGuard.requirePermission(exchange, Permisos.PRODUCTOS_ACTIVAR);
        if (auth == null) {
            return;
        }

        int productoId = extractId(path, "/api/productos/", "/activar");
        if (!locator.productoService().activarProducto(productoId)) {
            ResponseUtil.error(exchange, 404, "Producto no encontrado o ya esta activo.");
            return;
        }

        ResponseUtil.ok(exchange, "Producto activado correctamente.");
    }

    private Integer queryInteger(HttpExchange exchange, String name) {
        String value = RequestUtil.queryParam(exchange, name);
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return Integer.valueOf(value.trim());
    }

    private int queryInteger(HttpExchange exchange, String name, int defaultValue) {
        Integer value = queryInteger(exchange, name);
        return value == null ? defaultValue : value.intValue();
    }

    private Boolean queryBoolean(HttpExchange exchange, String name) {
        String value = RequestUtil.queryParam(exchange, name);
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return Boolean.valueOf(value.trim());
    }
}
