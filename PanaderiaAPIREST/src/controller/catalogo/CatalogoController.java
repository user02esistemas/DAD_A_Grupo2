package controller.catalogo;

import com.sun.net.httpserver.HttpExchange;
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
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            ResponseUtil.error(exchange, 405, "Metodo no permitido.");
            return;
        }
        AuthContext auth = PermissionGuard.requireAuth(exchange);
        if (auth == null) {
            return;
        }

        try {
            if ("/api/catalogos/categorias".equals(path)) {
                if (!requireCatalogoPermission(exchange, auth, Permisos.CATEGORIAS_LISTAR)) {
                    return;
                }
                ResponseUtil.ok(exchange, locator.catalogoService().listarCategorias());
            } else if ("/api/catalogos/unidades-medida".equals(path)) {
                if (!requireCatalogoPermission(exchange, auth, Permisos.UNIDADES_LISTAR)) {
                    return;
                }
                ResponseUtil.ok(exchange, locator.catalogoService().listarUnidadesMedida());
            } else if ("/api/catalogos/metodos-pago".equals(path)) {
                if (!requireCatalogoPermission(exchange, auth, Permisos.CATEGORIAS_LISTAR)) {
                    return;
                }
                ResponseUtil.ok(exchange, locator.catalogoService().listarMetodosPago());
            } else if ("/api/catalogos/comprobantes".equals(path)) {
                if (!requireCatalogoPermission(exchange, auth, Permisos.CATEGORIAS_LISTAR)) {
                    return;
                }
                ResponseUtil.ok(exchange, locator.catalogoService().listarComprobantes());
            } else if ("/api/catalogos/tipos-documento".equals(path)) {
                if (!requireCatalogoPermission(exchange, auth, Permisos.CATEGORIAS_LISTAR)) {
                    return;
                }
                ResponseUtil.ok(exchange, locator.catalogoService().listarTiposDocumento());
            } else if ("/api/catalogos/cargos".equals(path)) {
                if (!requireCatalogoPermission(exchange, auth, Permisos.CATEGORIAS_LISTAR)) {
                    return;
                }
                ResponseUtil.ok(exchange, locator.catalogoService().listarCargos());
            } else if ("/api/catalogos/nombres-precio".equals(path)) {
                if (!requireCatalogoPermission(exchange, auth, Permisos.CATEGORIAS_LISTAR)) {
                    return;
                }
                ResponseUtil.ok(exchange, locator.catalogoService().listarNombresPrecio());
            } else {
                ResponseUtil.error(exchange, 404, "Endpoint de catalogo no encontrado.");
            }
        } catch (Exception ex) {
            ResponseUtil.error(exchange, 500, "Error al consultar catalogos: " + ex.getMessage());
        }
    }

    private boolean requireCatalogoPermission(HttpExchange exchange, AuthContext auth, String permiso) throws IOException {
        if (!auth.tienePermiso(permiso)) {
            ResponseUtil.error(exchange, 403, "No tiene permiso para esta accion.");
            return false;
        }
        return true;
    }
}
