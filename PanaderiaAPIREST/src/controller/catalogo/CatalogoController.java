package controller.catalogo;

import com.sun.net.httpserver.HttpExchange;
import dto.catalogo.CategoriaDTO;
import http.JsonUtil;
import http.RequestUtil;
import http.ResponseUtil;
import java.io.IOException;
import rmi.RMIServiceLocator;
import security.AuthContext;
import security.PermissionGuard;
import security.Permisos;

/**
 * Controlador REST de catalogos compartidos.
 */
public class CatalogoController {

    private final RMIServiceLocator locator;

    public CatalogoController(RMIServiceLocator locator) {
        this.locator = locator;
    }

    public void handle(HttpExchange exchange, String path) throws IOException {

        try {

            String method = exchange.getRequestMethod();

            /* =========================
               LISTAR CATEGORIAS
            ========================== */
            if ("GET".equalsIgnoreCase(method)
                    && "/api/catalogos/categorias".equals(path)) {

                if (PermissionGuard.requirePermission(exchange,
                        Permisos.CATEGORIAS_LISTAR) == null) {
                    return;
                }

                if (RequestUtil.queryParam(exchange, "page") != null) {
                    ResponseUtil.ok(exchange,
                            locator.catalogoService().listarCategoriasPaginado(
                                    RequestUtil.queryParam(exchange, "texto"),
                                    RequestUtil.queryParam(exchange, "estado"),
                                    queryInteger(exchange, "page", 1),
                                    queryInteger(exchange, "size", 10),
                                    RequestUtil.queryParam(exchange, "sort"),
                                    RequestUtil.queryParam(exchange, "dir")));
                    return;
                }

                ResponseUtil.ok(exchange,
                        locator.catalogoService().listarCategorias());

                return;
            }

            if ("PUT".equalsIgnoreCase(method)
                    && path.startsWith("/api/catalogos/categorias/")
                    && path.endsWith("/activar")) {

                AuthContext auth = PermissionGuard.requirePermission(exchange,
                        Permisos.CATEGORIAS_ACTIVAR);

                if (auth == null) {
                    return;
                }

                int categoriaId = extractCategoriaId(path, "/activar");

                if (!locator.catalogoService().activarCategoria(categoriaId)) {
                    ResponseUtil.error(exchange, 404,
                            "Categoria no encontrada o ya esta activa.");
                    return;
                }

                ResponseUtil.ok(exchange,
                        "Categoria activada correctamente.");

                return;
            }


            /* =========================
               BUSCAR CATEGORIA POR ID
            ========================== */
            if ("GET".equalsIgnoreCase(method)
                    && path.startsWith("/api/catalogos/categorias/")) {

                if (PermissionGuard.requirePermission(exchange,
                        Permisos.CATEGORIAS_LISTAR) == null) {
                    return;
                }

                int categoriaId = extractCategoriaId(path);

                CategoriaDTO categoria =
                        locator.catalogoService()
                                .buscarCategoriaPorId(categoriaId);

                if (categoria == null) {

                    ResponseUtil.error(exchange, 404,
                            "Categoria no encontrada.");

                    return;
                }

                ResponseUtil.ok(exchange, categoria);

                return;
            }


            /* =========================
               REGISTRAR CATEGORIA
            ========================== */
            if ("POST".equalsIgnoreCase(method)
                    && "/api/catalogos/categorias".equals(path)) {

                AuthContext auth =
                        PermissionGuard.requirePermission(exchange,
                                Permisos.CATEGORIAS_CREAR);

                if (auth == null) {
                    return;
                }

                CategoriaDTO categoria =
                        parseCategoria(RequestUtil.readBody(exchange));

                ResponseUtil.created(exchange,
                        locator.catalogoService()
                                .registrarCategoria(categoria));

                return;
            }


            /* =========================
               ACTUALIZAR CATEGORIA
            ========================== */
            if ("PUT".equalsIgnoreCase(method)
                    && "/api/catalogos/categorias".equals(path)) {

                AuthContext auth =
                        PermissionGuard.requirePermission(exchange,
                                Permisos.CATEGORIAS_EDITAR);

                if (auth == null) {
                    return;
                }

                String body = RequestUtil.readBody(exchange);

                CategoriaDTO categoria =
                        parseCategoria(body);

                Integer categoriaId =
                        JsonUtil.getIntegerField(body, "categoriaId");

                if (categoriaId == null) {

                    ResponseUtil.error(exchange, 400,
                            "El id de la categoria es obligatorio.");

                    return;
                }

                categoria.setCategoriaId(categoriaId);

                CategoriaDTO actualizada =
                        locator.catalogoService()
                                .actualizarCategoria(categoria);

                if (actualizada == null) {

                    ResponseUtil.error(exchange, 404,
                            "Categoria no encontrada.");

                    return;
                }

                ResponseUtil.ok(exchange, actualizada);

                return;
            }


            /* =========================
               ELIMINAR CATEGORIA
            ========================== */
            if ("DELETE".equalsIgnoreCase(method)
                    && path.startsWith("/api/catalogos/categorias/")) {

                AuthContext auth =
                        PermissionGuard.requirePermission(exchange,
                                Permisos.CATEGORIAS_ELIMINAR);

                if (auth == null) {
                    return;
                }

                int categoriaId =
                        extractCategoriaId(path);

                boolean eliminado =
                        locator.catalogoService()
                                .eliminarCategoria(categoriaId);

                if (!eliminado) {

                    ResponseUtil.error(exchange, 404,
                            "Categoria no encontrada.");

                    return;
                }

                ResponseUtil.ok(exchange,
                        "Categoria desactivada correctamente.");

                return;
            }


            /* =========================
               UNIDADES DE MEDIDA
            ========================== */
            if ("PUT".equalsIgnoreCase(method)
                    && path.startsWith("/api/catalogos/unidades-medida/")
                    && path.endsWith("/activar")) {

                AuthContext auth = PermissionGuard.requirePermission(exchange,
                        Permisos.UNIDADES_ACTIVAR);

                if (auth == null) {
                    return;
                }

                int unidadMedidaId = extractUnidadMedidaId(path, "/activar");

                if (!locator.catalogoService().activarUnidadMedida(unidadMedidaId)) {
                    ResponseUtil.error(exchange, 404,
                            "Unidad de medida no encontrada o ya esta activa.");
                    return;
                }

                ResponseUtil.ok(exchange,
                        "Unidad de medida activada correctamente.");

                return;
            }

            if ("DELETE".equalsIgnoreCase(method)
                    && path.startsWith("/api/catalogos/unidades-medida/")) {

                AuthContext auth = PermissionGuard.requirePermission(exchange,
                        Permisos.UNIDADES_ELIMINAR);

                if (auth == null) {
                    return;
                }

                int unidadMedidaId = extractUnidadMedidaId(path, null);

                if (!locator.catalogoService().eliminarUnidadMedida(unidadMedidaId)) {
                    ResponseUtil.error(exchange, 404,
                            "Unidad de medida no encontrada o ya esta inactiva.");
                    return;
                }

                ResponseUtil.ok(exchange,
                        "Unidad de medida desactivada correctamente.");

                return;
            }

            if ("GET".equalsIgnoreCase(method)
                    && "/api/catalogos/unidades-medida".equals(path)) {

                if (PermissionGuard.requirePermission(exchange,
                        Permisos.UNIDADES_LISTAR) == null) {
                    return;
                }

                if (RequestUtil.queryParam(exchange, "page") != null) {
                    ResponseUtil.ok(exchange,
                            locator.catalogoService().listarUnidadesMedidaPaginado(
                                    RequestUtil.queryParam(exchange, "texto"),
                                    RequestUtil.queryParam(exchange, "estado"),
                                    queryInteger(exchange, "page", 1),
                                    queryInteger(exchange, "size", 10),
                                    RequestUtil.queryParam(exchange, "sort"),
                                    RequestUtil.queryParam(exchange, "dir")));
                    return;
                }

                ResponseUtil.ok(exchange,
                        locator.catalogoService()
                                .listarUnidadesMedida());

                return;
            }


            /* =========================
               METODOS DE PAGO
            ========================== */
            if ("GET".equalsIgnoreCase(method)
                    && "/api/catalogos/metodos-pago".equals(path)) {

                if (PermissionGuard.requirePermission(exchange,
                        Permisos.CATEGORIAS_LISTAR) == null) {
                    return;
                }

                ResponseUtil.ok(exchange,
                        locator.catalogoService()
                                .listarMetodosPago());

                return;
            }


            /* =========================
               COMPROBANTES
            ========================== */
            if ("GET".equalsIgnoreCase(method)
                    && "/api/catalogos/comprobantes".equals(path)) {

                if (PermissionGuard.requirePermission(exchange,
                        Permisos.CATEGORIAS_LISTAR) == null) {
                    return;
                }

                ResponseUtil.ok(exchange,
                        locator.catalogoService()
                                .listarComprobantes());

                return;
            }


            /* =========================
               TIPOS DOCUMENTO
            ========================== */
            if ("GET".equalsIgnoreCase(method)
                    && "/api/catalogos/tipos-documento".equals(path)) {

                if (!requireAnyPermission(exchange, Permisos.CATEGORIAS_LISTAR,
                        Permisos.CLIENTES_LISTAR, Permisos.TRABAJADORES_LISTAR)) {
                    return;
                }

                ResponseUtil.ok(exchange,
                        locator.catalogoService()
                                .listarTiposDocumento());

                return;
            }


            /* =========================
               CARGOS
            ========================== */
            if ("GET".equalsIgnoreCase(method)
                    && "/api/catalogos/cargos".equals(path)) {

                if (PermissionGuard.requirePermission(exchange,
                        Permisos.TRABAJADORES_LISTAR) == null) {
                    return;
                }

                ResponseUtil.ok(exchange,
                        locator.catalogoService()
                                .listarCargos());

                return;
            }


            /* =========================
               NOMBRES PRECIO
            ========================== */
            if ("GET".equalsIgnoreCase(method)
                    && "/api/catalogos/nombres-precio".equals(path)) {

                if (PermissionGuard.requirePermission(exchange,
                        Permisos.PRECIOS_LISTAR) == null) {
                    return;
                }

                ResponseUtil.ok(exchange,
                        locator.catalogoService()
                                .listarNombresPrecio());

                return;
            }


            ResponseUtil.error(exchange, 404,
                    "Endpoint de catalogo no encontrado.");


        } catch (NumberFormatException ex) {

            ResponseUtil.error(exchange, 400,
                    "El id de la categoria no es valido.");


        } catch (IllegalArgumentException ex) {

            ResponseUtil.error(exchange, 400,
                    ex.getMessage());


        } catch (Exception ex) {

            ResponseUtil.error(exchange, 500,
                    "Error al consultar catalogos: "
                    + ex.getMessage());

        }

    }


    private CategoriaDTO parseCategoria(String json) {

        CategoriaDTO dto = new CategoriaDTO();

        String nombre =
                JsonUtil.getStringField(json, "nombre");

        if (nombre == null || nombre.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "El nombre es obligatorio.");

        }

        dto.setNombre(nombre);

        dto.setDescripcion(
                JsonUtil.getStringField(json, "descripcion"));

        return dto;
    }


    private int extractCategoriaId(String path) {

        String value =
                path.substring(
                        "/api/catalogos/categorias/".length());

        return Integer.parseInt(value);
    }

    private int extractCategoriaId(String path, String suffix) {
        String value = path.substring("/api/catalogos/categorias/".length());
        value = value.substring(0, value.length() - suffix.length());
        return Integer.parseInt(value);
    }

    private int extractUnidadMedidaId(String path, String suffix) {
        String value = path.substring("/api/catalogos/unidades-medida/".length());
        if (suffix != null) {
            value = value.substring(0, value.length() - suffix.length());
        }
        return Integer.parseInt(value);
    }

    private boolean requireAnyPermission(HttpExchange exchange, String... permisos) throws IOException {
        AuthContext auth = PermissionGuard.requireAuth(exchange);
        if (auth == null) {
            return false;
        }
        for (String permiso : permisos) {
            if (auth.tienePermiso(permiso)) {
                return true;
            }
        }
        ResponseUtil.error(exchange, 403, "No tiene permiso para esta acción.");
        return false;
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

}
