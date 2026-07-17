package controller.seguridad;

import com.sun.net.httpserver.HttpExchange;
import dto.common.PageDTO;
import dto.seguridad.PermisoDTO;
import dto.seguridad.RolDTO;
import dto.seguridad.UsuarioDTO;
import http.JsonUtil;
import http.RequestUtil;
import http.ResponseUtil;
import http.UploadUtil;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import rmi.RMIServiceLocator;
import rmi.ValidationException;
import security.PermissionGuard;
import security.Permisos;

/** CRUD REST de usuarios y roles, y consultas de permisos. */
public class SeguridadController {

    private final RMIServiceLocator locator;

    public SeguridadController(RMIServiceLocator locator) {
        this.locator = locator;
    }

    public void handle(HttpExchange exchange, String path) throws IOException {
        try {
            if (path.startsWith("/api/usuarios")) {
                handleUsuarios(exchange, path);
                return;
            }
            if (path.startsWith("/api/roles")) {
                handleRoles(exchange, path);
                return;
            }
            if ("/api/permisos".equals(path)) {
                handlePermisos(exchange);
                return;
            }
            ResponseUtil.error(exchange, 404, "Recurso de seguridad no encontrado.");
        } catch (ValidationException ex) {
            ResponseUtil.error(exchange, 400, ex.getMessage());
        } catch (NumberFormatException ex) {
            ResponseUtil.error(exchange, 400, "El identificador debe ser un número válido.");
        } catch (IllegalArgumentException ex) {
            ResponseUtil.error(exchange, 400, ex.getMessage());
        } catch (Exception ex) {
            System.err.println("Error al procesar seguridad: " + ex.getMessage());
            ResponseUtil.error(exchange, 500, "No se pudo procesar la solicitud de seguridad.");
        }
    }

    private void handleUsuarios(HttpExchange exchange, String path) throws Exception {
        String method = exchange.getRequestMethod();
        if ("GET".equalsIgnoreCase(method) && "/api/usuarios/personas-disponibles".equals(path)) {
            if (PermissionGuard.requirePermission(exchange, Permisos.USUARIOS_CREAR) == null) return;
            ResponseUtil.ok(exchange, locator.seguridadService().listarPersonasDisponibles(
                    RequestUtil.queryParam(exchange, "tipo"), RequestUtil.queryParam(exchange, "texto"),
                    queryInteger(exchange, "page", 1), queryInteger(exchange, "size", 10),
                    RequestUtil.queryParam(exchange, "sort"), RequestUtil.queryParam(exchange, "dir")));
            return;
        }
        if ("GET".equalsIgnoreCase(method) && "/api/usuarios".equals(path)) {
            if (PermissionGuard.requirePermission(exchange, Permisos.USUARIOS_LISTAR) == null) return;
            if (RequestUtil.queryParam(exchange, "page") != null) {
                PageDTO pagina = locator.seguridadService().listarUsuariosPaginado(
                        RequestUtil.queryParam(exchange, "texto"), RequestUtil.queryParam(exchange, "estado"),
                        queryInteger(exchange, "page", 1), queryInteger(exchange, "size", 10),
                        RequestUtil.queryParam(exchange, "sort"), RequestUtil.queryParam(exchange, "dir"));
                ResponseUtil.ok(exchange, paginaUsuarios(pagina));
            } else {
                ResponseUtil.ok(exchange, usuariosParaRespuesta(locator.seguridadService().listarUsuarios(
                        RequestUtil.queryParam(exchange, "texto"))));
            }
            return;
        }
        if ("POST".equalsIgnoreCase(method) && "/api/usuarios".equals(path)) {
            if (PermissionGuard.requirePermission(exchange, Permisos.USUARIOS_CREAR) == null) return;
            ResponseUtil.created(exchange, usuarioParaRespuesta(locator.seguridadService().registrarUsuario(
                    parseUsuario(RequestUtil.readBody(exchange), true))));
            return;
        }
        if (path.startsWith("/api/usuarios/") && path.endsWith("/imagen")) {
            handleImagenUsuario(exchange, path, method);
            return;
        }
        if (path.startsWith("/api/usuarios/") && path.endsWith("/activar")) {
            if (!"PUT".equalsIgnoreCase(method)) {
                ResponseUtil.error(exchange, 405, "Método no permitido para activar usuario.");
                return;
            }
            if (PermissionGuard.requirePermission(exchange, Permisos.USUARIOS_ELIMINAR) == null) return;
            int usuarioId = extractId(path, "/api/usuarios/", "/activar");
            if (!locator.seguridadService().activarUsuario(usuarioId)) {
                ResponseUtil.error(exchange, 404, "Usuario no encontrado, ya activo o con persona inactiva.");
                return;
            }
            ResponseUtil.ok(exchange, "Usuario activado correctamente.");
            return;
        }
        if (path.startsWith("/api/usuarios/") && path.endsWith("/permisos")) {
            if (!"GET".equalsIgnoreCase(method)) {
                ResponseUtil.error(exchange, 405, "Método no permitido para permisos de usuario.");
                return;
            }
            if (PermissionGuard.requirePermission(exchange, Permisos.USUARIOS_PERMISOS) == null) return;
            ResponseUtil.ok(exchange, locator.seguridadService().listarPermisosPorUsuario(
                    extractId(path, "/api/usuarios/", "/permisos")));
            return;
        }
        if (path.startsWith("/api/usuarios/") && path.endsWith("/roles")) {
            int usuarioId = extractId(path, "/api/usuarios/", "/roles");
            if ("GET".equalsIgnoreCase(method)) {
                if (PermissionGuard.requirePermission(exchange, Permisos.USUARIOS_ROLES) == null) return;
                ResponseUtil.ok(exchange, locator.seguridadService().listarRolesPorUsuario(usuarioId));
                return;
            }
            if ("PUT".equalsIgnoreCase(method)) {
                if (PermissionGuard.requirePermission(exchange, Permisos.USUARIOS_ROLES) == null) return;
                UsuarioDTO usuario = locator.seguridadService().buscarUsuarioPorId(usuarioId);
                if (usuario == null || usuario.getDeletedAt() != null) {
                    ResponseUtil.error(exchange, 404, "Usuario no encontrado o inactivo.");
                    return;
                }
                usuario.setRoles(rolesDesdeJson(RequestUtil.readBody(exchange)));
                UsuarioDTO actualizado = locator.seguridadService().actualizarUsuario(usuario);
                ResponseUtil.ok(exchange, usuarioParaRespuesta(actualizado));
                return;
            }
            ResponseUtil.error(exchange, 405, "Método no permitido para roles de usuario.");
            return;
        }
        if (path.startsWith("/api/usuarios/")) {
            int usuarioId = extractId(path, "/api/usuarios/", null);
            if ("GET".equalsIgnoreCase(method)) {
                if (PermissionGuard.requirePermission(exchange, Permisos.USUARIOS_LISTAR) == null) return;
                UsuarioDTO usuario = locator.seguridadService().buscarUsuarioPorId(usuarioId);
                if (usuario == null) ResponseUtil.error(exchange, 404, "Usuario no encontrado.");
                else ResponseUtil.ok(exchange, usuarioParaRespuesta(usuario));
                return;
            }
            if ("PUT".equalsIgnoreCase(method)) {
                if (PermissionGuard.requirePermission(exchange, Permisos.USUARIOS_EDITAR) == null) return;
                String body = RequestUtil.readBody(exchange);
                UsuarioDTO existente = locator.seguridadService().buscarUsuarioPorId(usuarioId);
                if (existente == null || existente.getDeletedAt() != null) {
                    ResponseUtil.error(exchange, 404, "Usuario no encontrado o inactivo.");
                    return;
                }
                UsuarioDTO usuario = parseUsuario(body, false);
                usuario.setUsuarioId(usuarioId);
                if (!hasJsonField(body, "foto")) usuario.setFoto(existente.getFoto());
                UsuarioDTO actualizado = locator.seguridadService().actualizarUsuario(usuario);
                if (actualizado == null) ResponseUtil.error(exchange, 404, "Usuario no encontrado o inactivo.");
                else ResponseUtil.ok(exchange, usuarioParaRespuesta(actualizado));
                return;
            }
            if ("DELETE".equalsIgnoreCase(method)) {
                if (PermissionGuard.requirePermission(exchange, Permisos.USUARIOS_ELIMINAR) == null) return;
                if (!locator.seguridadService().desactivarUsuario(usuarioId)) {
                    ResponseUtil.error(exchange, 404, "Usuario no encontrado o ya inactivo.");
                    return;
                }
                ResponseUtil.ok(exchange, "Usuario desactivado correctamente.");
                return;
            }
            ResponseUtil.error(exchange, 405, "Método no permitido para usuario.");
            return;
        }
        ResponseUtil.error(exchange, 404, "Endpoint de usuarios no encontrado.");
    }

    private void handleRoles(HttpExchange exchange, String path) throws Exception {
        String method = exchange.getRequestMethod();
        if ("GET".equalsIgnoreCase(method) && "/api/roles".equals(path)) {
            if (PermissionGuard.requirePermission(exchange, Permisos.ROLES_LISTAR) == null) return;
            if (RequestUtil.queryParam(exchange, "page") != null) {
                PageDTO pagina = locator.seguridadService().listarRolesPaginado(
                        RequestUtil.queryParam(exchange, "texto"), RequestUtil.queryParam(exchange, "estado"),
                        queryInteger(exchange, "page", 1), queryInteger(exchange, "size", 10),
                        RequestUtil.queryParam(exchange, "sort"), RequestUtil.queryParam(exchange, "dir"));
                ResponseUtil.ok(exchange, paginaRoles(pagina));
            } else {
                ResponseUtil.ok(exchange, rolesParaRespuesta(locator.seguridadService().listarRoles()));
            }
            return;
        }
        if ("POST".equalsIgnoreCase(method) && "/api/roles".equals(path)) {
            if (PermissionGuard.requirePermission(exchange, Permisos.ROLES_CREAR) == null) return;
            ResponseUtil.created(exchange, rolParaRespuesta(locator.seguridadService().registrarRol(
                    parseRol(RequestUtil.readBody(exchange)))));
            return;
        }
        if (path.startsWith("/api/roles/") && path.endsWith("/activar")) {
            if (!"PUT".equalsIgnoreCase(method)) {
                ResponseUtil.error(exchange, 405, "Método no permitido para activar rol.");
                return;
            }
            if (PermissionGuard.requirePermission(exchange, Permisos.ROLES_ACTIVAR) == null) return;
            int rolId = extractId(path, "/api/roles/", "/activar");
            if (!locator.seguridadService().activarRol(rolId)) {
                ResponseUtil.error(exchange, 404, "Rol no encontrado o ya activo.");
                return;
            }
            ResponseUtil.ok(exchange, "Rol activado correctamente.");
            return;
        }
        if (path.startsWith("/api/roles/") && path.endsWith("/permisos")) {
            if (!"GET".equalsIgnoreCase(method)) {
                ResponseUtil.error(exchange, 405, "Método no permitido para permisos de rol.");
                return;
            }
            if (PermissionGuard.requirePermission(exchange, Permisos.ROLES_LISTAR) == null) return;
            ResponseUtil.ok(exchange, locator.seguridadService().listarPermisosPorRol(
                    extractId(path, "/api/roles/", "/permisos")));
            return;
        }
        if (path.startsWith("/api/roles/")) {
            int rolId = extractId(path, "/api/roles/", null);
            if ("GET".equalsIgnoreCase(method)) {
                if (PermissionGuard.requirePermission(exchange, Permisos.ROLES_LISTAR) == null) return;
                RolDTO rol = locator.seguridadService().buscarRolPorId(rolId);
                if (rol == null) ResponseUtil.error(exchange, 404, "Rol no encontrado.");
                else ResponseUtil.ok(exchange, rolParaRespuesta(rol));
                return;
            }
            if ("PUT".equalsIgnoreCase(method)) {
                if (PermissionGuard.requirePermission(exchange, Permisos.ROLES_EDITAR) == null) return;
                RolDTO rol = parseRol(RequestUtil.readBody(exchange));
                rol.setRolId(rolId);
                RolDTO actualizado = locator.seguridadService().actualizarRol(rol);
                if (actualizado == null) ResponseUtil.error(exchange, 404, "Rol no encontrado o inactivo.");
                else ResponseUtil.ok(exchange, rolParaRespuesta(actualizado));
                return;
            }
            if ("DELETE".equalsIgnoreCase(method)) {
                if (PermissionGuard.requirePermission(exchange, Permisos.ROLES_ELIMINAR) == null) return;
                if (!locator.seguridadService().desactivarRol(rolId)) {
                    ResponseUtil.error(exchange, 404, "Rol no encontrado o ya inactivo.");
                    return;
                }
                ResponseUtil.ok(exchange, "Rol desactivado correctamente.");
                return;
            }
            ResponseUtil.error(exchange, 405, "Método no permitido para rol.");
            return;
        }
        ResponseUtil.error(exchange, 404, "Endpoint de roles no encontrado.");
    }

    private void handleImagenUsuario(HttpExchange exchange, String path, String method) throws Exception {
        if (PermissionGuard.requirePermission(exchange, Permisos.USUARIOS_EDITAR) == null) return;
        int usuarioId = extractId(path, "/api/usuarios/", "/imagen");
        UsuarioDTO usuario = locator.seguridadService().buscarUsuarioPorId(usuarioId);
        if (usuario == null || usuario.getDeletedAt() != null) {
            ResponseUtil.error(exchange, 404, "Usuario no encontrado o inactivo.");
            return;
        }

        if ("POST".equalsIgnoreCase(method)) {
            String ruta = UploadUtil.guardarImagenUsuario(usuarioId,
                    JsonUtil.getStringField(RequestUtil.readBody(exchange), "imagen"));
            String fotoAnterior = usuario.getFoto();
            usuario.setFoto(ruta);
            UsuarioDTO actualizado = locator.seguridadService().actualizarUsuario(usuario);
            if (actualizado == null) {
                UploadUtil.eliminarImagenLocal(ruta);
                ResponseUtil.error(exchange, 404, "Usuario no encontrado o inactivo.");
                return;
            }
            UploadUtil.eliminarImagenLocal(fotoAnterior);
            ResponseUtil.ok(exchange, usuarioParaRespuesta(actualizado));
            return;
        }

        if ("DELETE".equalsIgnoreCase(method)) {
            String fotoAnterior = usuario.getFoto();
            usuario.setFoto(null);
            UsuarioDTO actualizado = locator.seguridadService().actualizarUsuario(usuario);
            if (actualizado == null) {
                ResponseUtil.error(exchange, 404, "Usuario no encontrado o inactivo.");
                return;
            }
            UploadUtil.eliminarImagenLocal(fotoAnterior);
            ResponseUtil.ok(exchange, usuarioParaRespuesta(actualizado));
            return;
        }

        ResponseUtil.error(exchange, 405, "Método no permitido para imagen de usuario.");
    }

    private void handlePermisos(HttpExchange exchange) throws Exception {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            ResponseUtil.error(exchange, 405, "Método no permitido para permisos.");
            return;
        }
        if (PermissionGuard.requirePermission(exchange, Permisos.PERMISOS_LISTAR) == null) return;
        ResponseUtil.ok(exchange, locator.seguridadService().listarPermisosPaginado(
                RequestUtil.queryParam(exchange, "texto"), RequestUtil.queryParam(exchange, "estado"),
                queryInteger(exchange, "page", 1), queryInteger(exchange, "size", 10),
                RequestUtil.queryParam(exchange, "sort"), RequestUtil.queryParam(exchange, "dir")));
    }

    private UsuarioDTO parseUsuario(String json, boolean crear) {
        UsuarioDTO usuario = new UsuarioDTO();
        if (crear) usuario.setPersonaId(requiredInteger(json, "personaId", "La persona es obligatoria."));
        usuario.setNombreUsuario(requiredString(json, "nombreUsuario", "El nombre de usuario es obligatorio."));
        String password = optionalString(json, "password");
        if (password == null) password = optionalString(json, "passwordHash");
        if (crear && password == null) throw new IllegalArgumentException("La contraseña es obligatoria.");
        usuario.setPasswordHash(password);
        usuario.setFoto(optionalString(json, "foto"));
        usuario.setRoles(rolesDesdeJson(json));
        return usuario;
    }

    private List<RolDTO> rolesDesdeJson(String json) {
        List<Integer> rolIds = JsonUtil.getIntegerArrayField(json, "rolIds");
        if (rolIds == null) throw new IllegalArgumentException("Debe enviar rolIds, incluso si está vacío.");
        if (rolIds.isEmpty()) throw new IllegalArgumentException("Debe asignar al menos un rol.");
        List<RolDTO> roles = new ArrayList<RolDTO>();
        for (Integer rolId : rolIds) roles.add(new RolDTO(rolId.intValue(), null));
        return roles;
    }

    private RolDTO parseRol(String json) {
        RolDTO rol = new RolDTO();
        rol.setNombre(requiredString(json, "nombre", "El nombre del rol es obligatorio."));
        rol.setDescripcion(optionalString(json, "descripcion"));
        List<Integer> permisoIds = JsonUtil.getIntegerArrayField(json, "permisoIds");
        if (permisoIds == null) throw new IllegalArgumentException("Debe enviar permisoIds, incluso si está vacío.");
        if (permisoIds.isEmpty()) throw new IllegalArgumentException("Debe asignar al menos un permiso.");
        List<PermisoDTO> permisos = new ArrayList<PermisoDTO>();
        for (Integer permisoId : permisoIds) permisos.add(new PermisoDTO(permisoId.intValue(), null));
        rol.setPermisos(permisos);
        return rol;
    }

    private Map<String, Object> usuarioParaRespuesta(UsuarioDTO usuario) {
        Map<String, Object> item = new LinkedHashMap<String, Object>();
        item.put("usuarioId", usuario.getUsuarioId());
        item.put("personaId", usuario.getPersonaId());
        item.put("persona", usuario.getPersona());
        item.put("personaNombre", usuario.getPersona() == null ? "Sin vincular"
                : nombreCompleto(usuario.getPersona().getNombre(), usuario.getPersona().getApellido()));
        item.put("nombreUsuario", usuario.getNombreUsuario());
        item.put("foto", usuario.getFoto());
        item.put("roles", nombresRoles(usuario.getRoles()));
        item.put("rolIds", idsRoles(usuario.getRoles()));
        item.put("activo", usuario.getDeletedAt() == null);
        item.put("createdAt", usuario.getCreatedAt());
        item.put("updatedAt", usuario.getUpdatedAt());
        item.put("deletedAt", usuario.getDeletedAt());
        return item;
    }

    private Map<String, Object> rolParaRespuesta(RolDTO rol) {
        Map<String, Object> item = new LinkedHashMap<String, Object>();
        item.put("rolId", rol.getRolId());
        item.put("nombre", rol.getNombre());
        item.put("descripcion", rol.getDescripcion());
        item.put("permisos", rol.getPermisos());
        item.put("permisoIds", idsPermisos(rol.getPermisos()));
        item.put("activo", rol.getDeletedAt() == null);
        item.put("createdAt", rol.getCreatedAt());
        item.put("updatedAt", rol.getUpdatedAt());
        item.put("deletedAt", rol.getDeletedAt());
        return item;
    }

    private List<Map<String, Object>> usuariosParaRespuesta(List<UsuarioDTO> usuarios) {
        List<Map<String, Object>> respuesta = new ArrayList<Map<String, Object>>();
        for (UsuarioDTO usuario : usuarios) respuesta.add(usuarioParaRespuesta(usuario));
        return respuesta;
    }

    private List<Map<String, Object>> rolesParaRespuesta(List<RolDTO> roles) {
        List<Map<String, Object>> respuesta = new ArrayList<Map<String, Object>>();
        for (RolDTO rol : roles) respuesta.add(rolParaRespuesta(rol));
        return respuesta;
    }

    private Map<String, Object> paginaUsuarios(PageDTO pagina) {
        Map<String, Object> respuesta = paginaMeta(pagina);
        respuesta.put("items", usuariosParaRespuesta(pagina.getItems()));
        return respuesta;
    }

    private Map<String, Object> paginaRoles(PageDTO pagina) {
        Map<String, Object> respuesta = paginaMeta(pagina);
        respuesta.put("items", rolesParaRespuesta(pagina.getItems()));
        return respuesta;
    }

    private Map<String, Object> paginaMeta(PageDTO pagina) {
        Map<String, Object> respuesta = new LinkedHashMap<String, Object>();
        respuesta.put("page", pagina.getPage());
        respuesta.put("size", pagina.getSize());
        respuesta.put("total", pagina.getTotal());
        respuesta.put("totalPages", pagina.getTotalPages());
        return respuesta;
    }

    private List<String> nombresRoles(List<RolDTO> roles) {
        List<String> nombres = new ArrayList<String>();
        if (roles != null) for (RolDTO rol : roles) nombres.add(rol.getNombre());
        return nombres;
    }

    private List<Integer> idsRoles(List<RolDTO> roles) {
        List<Integer> ids = new ArrayList<Integer>();
        if (roles != null) for (RolDTO rol : roles) ids.add(Integer.valueOf(rol.getRolId()));
        return ids;
    }

    private List<Integer> idsPermisos(List<PermisoDTO> permisos) {
        List<Integer> ids = new ArrayList<Integer>();
        if (permisos != null) for (PermisoDTO permiso : permisos) ids.add(Integer.valueOf(permiso.getPermisoId()));
        return ids;
    }

    private String nombreCompleto(String nombre, String apellido) {
        return ((nombre == null ? "" : nombre) + " " + (apellido == null ? "" : apellido)).trim();
    }

    private String requiredString(String json, String field, String message) {
        String value = optionalString(json, field);
        if (value == null) throw new IllegalArgumentException(message);
        return value;
    }

    private String optionalString(String json, String field) {
        String value = JsonUtil.getStringField(json, field);
        return value == null || value.trim().length() == 0 ? null : value.trim();
    }

    private int requiredInteger(String json, String field, String message) {
        Integer value = JsonUtil.getIntegerField(json, field);
        if (value == null || value.intValue() <= 0) throw new IllegalArgumentException(message);
        return value.intValue();
    }

    private Integer queryInteger(HttpExchange exchange, String name) {
        String value = RequestUtil.queryParam(exchange, name);
        return value == null || value.trim().length() == 0 ? null : Integer.valueOf(value.trim());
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

    private boolean hasJsonField(String json, String field) {
        return json != null && json.indexOf("\"" + field + "\"") >= 0;
    }
}
