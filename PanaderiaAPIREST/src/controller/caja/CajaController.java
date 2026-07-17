package controller.caja;

import com.sun.net.httpserver.HttpExchange;
import dto.caja.MovimientoCajaDTO;
import dto.caja.SesionCajaDTO;
import http.JsonUtil;
import http.RequestUtil;
import http.ResponseUtil;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import rmi.RMIServiceLocator;
import security.AuthContext;
import security.PermissionGuard;
import security.Permisos;

/** Controlador REST del flujo de caja. Consume ICajaService por RMI. */
public class CajaController {

    private final RMIServiceLocator locator;

    public CajaController(RMIServiceLocator locator) {
        this.locator = locator;
    }

    public void handle(HttpExchange exchange, String path) throws IOException {
        try {
            String method = exchange.getRequestMethod();

            if ("GET".equalsIgnoreCase(method) && "/api/caja/cajas".equals(path)) {
                AuthContext auth = PermissionGuard.requireAuth(exchange);
                if (auth == null) {
                    return;
                }
                if (!hasAnyPermission(auth, Permisos.CAJA_ABRIR, Permisos.CAJA_CERRAR, Permisos.CAJA_REPORTES_LISTAR)) {
                    ResponseUtil.error(exchange, 403, "No tiene permiso para esta accion.");
                    return;
                }
                ResponseUtil.ok(exchange, locator.cajaService().listarCajas());
                return;
            }

            if ("GET".equalsIgnoreCase(method) && path.startsWith("/api/caja/cajas/") && path.endsWith("/sesion-abierta")) {
                AuthContext auth = PermissionGuard.requireAuth(exchange);
                if (auth == null) {
                    return;
                }
                if (!hasAnyPermission(auth, Permisos.CAJA_ABRIR, Permisos.CAJA_CERRAR, Permisos.CAJA_REPORTES_LISTAR)) {
                    ResponseUtil.error(exchange, 403, "No tiene permiso para esta accion.");
                    return;
                }
                int cajaId = extractId(path, "/api/caja/cajas/", "/sesion-abierta");
                ResponseUtil.ok(exchange, locator.cajaService().obtenerSesionAbierta(cajaId));
                return;
            }

            if ("GET".equalsIgnoreCase(method) && path.startsWith("/api/caja/cajas/")) {
                if (PermissionGuard.requirePermission(exchange, Permisos.CAJA_REPORTES_LISTAR) == null) {
                    return;
                }
                int cajaId = extractId(path, "/api/caja/cajas/", null);
                Object caja = locator.cajaService().buscarCajaPorId(cajaId);
                if (caja == null) {
                    ResponseUtil.error(exchange, 404, "Caja no encontrada.");
                    return;
                }
                ResponseUtil.ok(exchange, caja);
                return;
            }

            if ("POST".equalsIgnoreCase(method) && "/api/caja/sesiones".equals(path)) {
                AuthContext auth = PermissionGuard.requirePermission(exchange, Permisos.CAJA_ABRIR);
                if (auth == null) {
                    return;
                }
                SesionCajaDTO sesion = parseApertura(RequestUtil.readBody(exchange), auth.getUsuarioId());
                ResponseUtil.created(exchange, locator.cajaService().abrirCaja(sesion));
                return;
            }

            if ("PUT".equalsIgnoreCase(method) && path.startsWith("/api/caja/sesiones/") && path.endsWith("/cerrar")) {
                AuthContext auth = PermissionGuard.requirePermission(exchange, Permisos.CAJA_CERRAR);
                if (auth == null) {
                    return;
                }
                SesionCajaDTO sesion = parseCierre(RequestUtil.readBody(exchange), auth.getUsuarioId());
                sesion.setSesionCajaId(extractId(path, "/api/caja/sesiones/", "/cerrar"));
                ResponseUtil.ok(exchange, locator.cajaService().cerrarCaja(sesion));
                return;
            }

            if ("GET".equalsIgnoreCase(method) && "/api/caja/sesiones".equals(path)) {
                if (PermissionGuard.requirePermission(exchange, Permisos.CAJA_REPORTES_LISTAR) == null) {
                    return;
                }
                Date fechaInicio = parseDateQuery(exchange, "fechaInicio");
                Date fechaFin = parseDateQuery(exchange, "fechaFin");
                if (RequestUtil.queryParam(exchange, "page") != null) {
                    ResponseUtil.ok(exchange, locator.cajaService().listarSesionesCajaPaginado(
                            fechaInicio,
                            fechaFin,
                            RequestUtil.queryParam(exchange, "estado"),
                            queryInteger(exchange, "page", 1),
                            queryInteger(exchange, "size", 10)
                    ));
                    return;
                }
                ResponseUtil.ok(exchange, locator.cajaService().listarSesionesCaja(fechaInicio, fechaFin));
                return;
            }

            if ("GET".equalsIgnoreCase(method) && path.startsWith("/api/caja/sesiones/") && path.endsWith("/movimientos")) {
                if (PermissionGuard.requirePermission(exchange, Permisos.CAJA_REPORTES_LISTAR) == null) {
                    return;
                }
                int sesionCajaId = extractId(path, "/api/caja/sesiones/", "/movimientos");
                ResponseUtil.ok(exchange, locator.cajaService().listarMovimientosCaja(sesionCajaId));
                return;
            }

            if ("GET".equalsIgnoreCase(method) && path.startsWith("/api/caja/sesiones/") && path.endsWith("/resumen")) {
                AuthContext auth = PermissionGuard.requireAuth(exchange);
                if (auth == null) {
                    return;
                }
                if (!hasAnyPermission(auth, Permisos.CAJA_ABRIR, Permisos.CAJA_CERRAR, Permisos.CAJA_REPORTES_LISTAR)) {
                    ResponseUtil.error(exchange, 403, "No tiene permiso para esta accion.");
                    return;
                }
                int sesionCajaId = extractId(path, "/api/caja/sesiones/", "/resumen");
                ResponseUtil.ok(exchange, locator.cajaService().obtenerResumenCaja(sesionCajaId));
                return;
            }

            if ("POST".equalsIgnoreCase(method) && "/api/caja/movimientos".equals(path)) {
                AuthContext auth = PermissionGuard.requirePermission(exchange, Permisos.CAJA_MOVIMIENTOS_CREAR);
                if (auth == null) {
                    return;
                }
                MovimientoCajaDTO movimiento = parseMovimiento(RequestUtil.readBody(exchange), auth.getUsuarioId());
                ResponseUtil.created(exchange, locator.cajaService().registrarMovimientoCaja(movimiento));
                return;
            }

            if ("PUT".equalsIgnoreCase(method) && path.startsWith("/api/caja/movimientos/") && path.endsWith("/anular")) {
                AuthContext auth = PermissionGuard.requirePermission(exchange, Permisos.CAJA_CERRAR);
                if (auth == null) {
                    return;
                }
                int movimientoCajaId = extractId(path, "/api/caja/movimientos/", "/anular");
                String motivo = JsonUtil.getStringField(RequestUtil.readBody(exchange), "motivo");
                ResponseUtil.ok(exchange, locator.cajaService().anularMovimientoCaja(movimientoCajaId, auth.getUsuarioId(), motivo));
                return;
            }

            ResponseUtil.error(exchange, 404, "Endpoint de caja no encontrado.");
        } catch (NumberFormatException ex) {
            ResponseUtil.error(exchange, 400, "El id enviado no es valido.");
        } catch (IllegalArgumentException ex) {
            ResponseUtil.error(exchange, 400, ex.getMessage());
        } catch (Exception ex) {
            ResponseUtil.error(exchange, 500, "Error al procesar caja: " + ex.getMessage());
        }
    }

    private SesionCajaDTO parseApertura(String json, int usuarioId) {
        Integer cajaId = JsonUtil.getIntegerField(json, "cajaId");
        if (cajaId == null) {
            throw new IllegalArgumentException("cajaId es obligatorio.");
        }
        BigDecimal montoInicial = JsonUtil.getBigDecimalField(json, "montoInicial");
        SesionCajaDTO dto = new SesionCajaDTO(cajaId, usuarioId);
        dto.setMontoInicial(montoInicial == null ? BigDecimal.ZERO : montoInicial);
        dto.setObservacionApertura(JsonUtil.getStringField(json, "observacionApertura"));
        return dto;
    }

    private SesionCajaDTO parseCierre(String json, int usuarioId) {
        BigDecimal montoContado = JsonUtil.getBigDecimalField(json, "montoContado");
        if (montoContado == null) {
            throw new IllegalArgumentException("montoContado es obligatorio.");
        }
        SesionCajaDTO dto = new SesionCajaDTO();
        dto.setUsuarioCierreId(usuarioId);
        dto.setMontoContado(montoContado);
        dto.setObservacionCierre(JsonUtil.getStringField(json, "observacionCierre"));
        return dto;
    }

    private MovimientoCajaDTO parseMovimiento(String json, int usuarioId) {
        Integer sesionCajaId = JsonUtil.getIntegerField(json, "sesionCajaId");
        Integer metodoPagoId = JsonUtil.getIntegerField(json, "metodoPagoId");
        BigDecimal monto = JsonUtil.getBigDecimalField(json, "monto");
        String tipoMovimiento = JsonUtil.getStringField(json, "tipoMovimiento");
        if (sesionCajaId == null || metodoPagoId == null || monto == null || tipoMovimiento == null) {
            throw new IllegalArgumentException("sesionCajaId, metodoPagoId, tipoMovimiento y monto son obligatorios.");
        }
        MovimientoCajaDTO dto = new MovimientoCajaDTO(sesionCajaId, metodoPagoId, usuarioId, tipoMovimiento, monto);
        dto.setVentaId(JsonUtil.getIntegerField(json, "ventaId"));
        dto.setDescripcion(JsonUtil.getStringField(json, "descripcion"));
        return dto;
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

    private boolean hasAnyPermission(AuthContext auth, String... permisos) {
        for (String permiso : permisos) {
            if (auth.tienePermiso(permiso)) {
                return true;
            }
        }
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
