package controller.persona;

import com.sun.net.httpserver.HttpExchange;
import dto.common.PageDTO;
import dto.persona.PersonaDTO;
import dto.persona.TrabajadorDTO;
import http.JsonUtil;
import http.RequestUtil;
import http.ResponseUtil;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import rmi.RMIServiceLocator;
import rmi.ValidationException;
import security.PermissionGuard;
import security.Permisos;

/** Controlador REST del modulo administrativo de trabajadores. */
public class TrabajadorController {

    private final RMIServiceLocator locator;

    public TrabajadorController(RMIServiceLocator locator) {
        this.locator = locator;
    }

    public void handle(HttpExchange exchange, String path) throws IOException {
        try {
            String method = exchange.getRequestMethod();

            if ("GET".equalsIgnoreCase(method) && "/api/trabajadores".equals(path)) {
                if (PermissionGuard.requirePermission(exchange, Permisos.TRABAJADORES_LISTAR) == null) {
                    return;
                }
                String texto = RequestUtil.queryParam(exchange, "texto");
                if (RequestUtil.queryParam(exchange, "page") != null) {
                    PageDTO pagina = locator.personaService().listarTrabajadoresPaginado(
                            texto,
                            queryInteger(exchange, "cargoId"),
                            RequestUtil.queryParam(exchange, "estado"),
                            queryInteger(exchange, "page", 1),
                            queryInteger(exchange, "size", 10),
                            RequestUtil.queryParam(exchange, "sort"),
                            RequestUtil.queryParam(exchange, "dir"));
                    ResponseUtil.ok(exchange, pagina);
                    return;
                }
                ResponseUtil.ok(exchange, locator.personaService().listarTrabajadores(texto));
                return;
            }

            if ("POST".equalsIgnoreCase(method) && "/api/trabajadores".equals(path)) {
                if (PermissionGuard.requirePermission(exchange, Permisos.TRABAJADORES_CREAR) == null) {
                    return;
                }
                ResponseUtil.created(exchange, locator.personaService().registrarTrabajador(
                        parseTrabajador(RequestUtil.readBody(exchange))));
                return;
            }

            if (path.startsWith("/api/trabajadores/") && path.endsWith("/activar")) {
                handleActivar(exchange, path, method);
                return;
            }

            if (path.startsWith("/api/trabajadores/")) {
                handlePorId(exchange, path, method);
                return;
            }

            ResponseUtil.error(exchange, 404, "Endpoint de trabajadores no encontrado.");
        } catch (ValidationException ex) {
            ResponseUtil.error(exchange, 400, ex.getMessage());
        } catch (NumberFormatException ex) {
            ResponseUtil.error(exchange, 400, "El identificador de trabajador no es válido.");
        } catch (IllegalArgumentException ex) {
            ResponseUtil.error(exchange, 400, ex.getMessage());
        } catch (Exception ex) {
            ResponseUtil.error(exchange, 500, "Error al procesar trabajadores: " + ex.getMessage());
        }
    }

    private void handlePorId(HttpExchange exchange, String path, String method) throws Exception {
        int trabajadorId = extractId(path, "/api/trabajadores/", null);
        if ("GET".equalsIgnoreCase(method)) {
            if (PermissionGuard.requirePermission(exchange, Permisos.TRABAJADORES_LISTAR) == null) {
                return;
            }
            TrabajadorDTO trabajador = locator.personaService().buscarTrabajadorPorId(trabajadorId);
            if (trabajador == null) {
                ResponseUtil.error(exchange, 404, "Trabajador no encontrado.");
                return;
            }
            ResponseUtil.ok(exchange, trabajador);
            return;
        }

        if ("PUT".equalsIgnoreCase(method)) {
            if (PermissionGuard.requirePermission(exchange, Permisos.TRABAJADORES_EDITAR) == null) {
                return;
            }
            TrabajadorDTO trabajador = parseTrabajador(RequestUtil.readBody(exchange));
            trabajador.setTrabajadorId(trabajadorId);
            TrabajadorDTO actualizado = locator.personaService().actualizarTrabajador(trabajador);
            if (actualizado == null) {
                ResponseUtil.error(exchange, 404, "Trabajador no encontrado o inactivo.");
                return;
            }
            ResponseUtil.ok(exchange, actualizado);
            return;
        }

        if ("DELETE".equalsIgnoreCase(method)) {
            if (PermissionGuard.requirePermission(exchange, Permisos.TRABAJADORES_DESACTIVAR) == null) {
                return;
            }
            if (!locator.personaService().desactivarTrabajador(trabajadorId)) {
                ResponseUtil.error(exchange, 404, "Trabajador no encontrado o ya inactivo.");
                return;
            }
            ResponseUtil.ok(exchange, "Trabajador desactivado correctamente.");
            return;
        }

        ResponseUtil.error(exchange, 405, "Método no permitido para trabajador.");
    }

    private void handleActivar(HttpExchange exchange, String path, String method) throws Exception {
        if (!"PUT".equalsIgnoreCase(method)) {
            ResponseUtil.error(exchange, 405, "Método no permitido para activar trabajador.");
            return;
        }
        if (PermissionGuard.requirePermission(exchange, Permisos.TRABAJADORES_ACTIVAR) == null) {
            return;
        }
        int trabajadorId = extractId(path, "/api/trabajadores/", "/activar");
        if (!locator.personaService().activarTrabajador(trabajadorId)) {
            ResponseUtil.error(exchange, 404, "Trabajador no encontrado, ya activo o con cargo inactivo.");
            return;
        }
        ResponseUtil.ok(exchange, "Trabajador activado correctamente.");
    }

    private TrabajadorDTO parseTrabajador(String json) {
        PersonaDTO persona = new PersonaDTO();
        persona.setNombre(requiredString(json, "nombre", "El nombre es obligatorio."));
        persona.setApellido(requiredString(json, "apellido", "El apellido es obligatorio."));
        persona.setTipoDocumentoId(requiredInteger(json, "tipoDocumentoId", "El tipo de documento es obligatorio."));
        persona.setNumeroDocumento(requiredString(json, "numeroDocumento", "El número de documento es obligatorio."));
        persona.setEmail(optionalString(json, "email"));
        persona.setTelefono(optionalString(json, "telefono"));
        persona.setDireccion(optionalString(json, "direccion"));
        persona.setFechaNacimiento(parseRequiredDate(json, "fechaNacimiento", "La fecha de nacimiento es obligatoria."));

        TrabajadorDTO trabajador = new TrabajadorDTO();
        trabajador.setPersona(persona);
        trabajador.setCargoId(requiredInteger(json, "cargoId", "El cargo es obligatorio."));
        trabajador.setFechaInicio(parseRequiredDate(json, "fechaInicio", "La fecha de inicio es obligatoria."));
        trabajador.setFechaFin(parseDate(optionalString(json, "fechaFin"), "fechaFin"));
        BigDecimal salario = JsonUtil.getBigDecimalField(json, "salario");
        if (salario == null || salario.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El salario debe ser un valor no negativo.");
        }
        trabajador.setSalario(salario);
        if (trabajador.getFechaFin() != null && trabajador.getFechaFin().before(trabajador.getFechaInicio())) {
            throw new IllegalArgumentException("La fecha de fin no puede ser anterior a la fecha de inicio.");
        }
        return trabajador;
    }

    private String requiredString(String json, String field, String message) {
        String value = optionalString(json, field);
        if (value == null) throw new IllegalArgumentException(message);
        return value;
    }

    private String optionalString(String json, String field) {
        String value = JsonUtil.getStringField(json, field);
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }

    private int requiredInteger(String json, String field, String message) {
        Integer value = JsonUtil.getIntegerField(json, field);
        if (value == null || value.intValue() <= 0) throw new IllegalArgumentException(message);
        return value.intValue();
    }

    private Date parseRequiredDate(String json, String field, String message) {
        Date value = parseDate(optionalString(json, field), field);
        if (value == null) throw new IllegalArgumentException(message);
        return value;
    }

    private Date parseDate(String value, String field) {
        if (value == null) return null;
        try {
            return Date.valueOf(value);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(field + " debe tener formato yyyy-MM-dd.");
        }
    }

    private Integer queryInteger(HttpExchange exchange, String name) {
        String value = RequestUtil.queryParam(exchange, name);
        return value == null || value.trim().isEmpty() ? null : Integer.valueOf(value.trim());
    }

    private int queryInteger(HttpExchange exchange, String name, int defaultValue) {
        Integer value = queryInteger(exchange, name);
        return value == null ? defaultValue : value.intValue();
    }

    private int extractId(String path, String prefix, String suffix) {
        String value = path.substring(prefix.length());
        if (suffix != null) value = value.substring(0, value.length() - suffix.length());
        return Integer.parseInt(value);
    }
}
