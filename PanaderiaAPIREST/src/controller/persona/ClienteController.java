/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller.persona;
import com.sun.net.httpserver.HttpExchange;
import dto.persona.ClienteDTO;
import dto.persona.PersonaDTO;
import http.JsonUtil;
import http.RequestUtil;
import http.ResponseUtil;
import java.io.IOException;
import java.util.List;
import rmi.RMIServiceLocator;
import security.PermissionGuard;
import security.Permisos;
/**
 *
 * @author LENOVO
 */
public class ClienteController {
    private final RMIServiceLocator locator;

    public ClienteController(RMIServiceLocator locator) {
        this.locator = locator;
    }

    public void handle(HttpExchange exchange, String path) throws IOException {
        try {
            String method = exchange.getRequestMethod();

            // GET /api/clientes - Listar Clientes
            if ("GET".equalsIgnoreCase(method) && "/api/clientes".equals(path)) {
                if (PermissionGuard.requirePermission(exchange, Permisos.CLIENTES_LISTAR) == null) {
                    return;
                }
                String texto = RequestUtil.queryParam(exchange, "texto");
                List<ClienteDTO> lista = locator.personaService().listarClientes(texto);
                // ✅ Pasar la lista directamente a ResponseUtil.ok
                ResponseUtil.ok(exchange, lista);
                return;
            }

            // GET /api/clientes/{id} - Buscar Cliente por ID
            if ("GET".equalsIgnoreCase(method) && path.startsWith("/api/clientes/")) {
                if (PermissionGuard.requirePermission(exchange, Permisos.CLIENTES_LISTAR) == null) {
                    return;
                }
                int clienteId = extractId(path, "/api/clientes/", null);
                ClienteDTO cliente = locator.personaService().buscarClientePorId(clienteId);
                if (cliente == null) {
                    ResponseUtil.error(exchange, 404, "Cliente no encontrado.");
                } else {
                    // ✅ Pasar el objeto cliente directamente
                    ResponseUtil.ok(exchange, cliente);
                }
                return;
            }

            // POST /api/clientes - Registrar Cliente
            if ("POST".equalsIgnoreCase(method) && "/api/clientes".equals(path)) {
                if (PermissionGuard.requirePermission(exchange, Permisos.CLIENTES_CREAR) == null) {
                    return;
                }
                String body = RequestUtil.readBody(exchange);
                ClienteDTO cliente = parseCliente(body);
                ClienteDTO registrado = locator.personaService().registrarCliente(cliente);
                // ✅ Pasar el objeto registrado
                ResponseUtil.created(exchange, registrado);
                return;
            }

            // PUT /api/clientes/{id} - Actualizar Cliente
            if ("PUT".equalsIgnoreCase(method) && path.startsWith("/api/clientes/")) {
                if (PermissionGuard.requirePermission(exchange, Permisos.CLIENTES_EDITAR) == null) {
                    return;
                }
                int clienteId = extractId(path, "/api/clientes/", null);
                String body = RequestUtil.readBody(exchange);
                ClienteDTO cliente = parseCliente(body);
                cliente.setClienteId(clienteId);
                ClienteDTO actualizado = locator.personaService().actualizarCliente(cliente);
                // ✅ Pasar el objeto actualizado
                ResponseUtil.ok(exchange, actualizado);
                return;
            }

            // DELETE /api/clientes/{id} - Eliminar Cliente
            if ("DELETE".equalsIgnoreCase(method) && path.startsWith("/api/clientes/")) {
                if (PermissionGuard.requirePermission(exchange, Permisos.CLIENTES_ELIMINAR) == null) {
                    return;
                }
                int clienteId = extractId(path, "/api/clientes/", null);
                boolean eliminado = locator.personaService().eliminarCliente(clienteId);
                if (eliminado) {
                    // ✅ Para DELETE, pasamos null (o un mensaje, pero null es suficiente)
                    ResponseUtil.ok(exchange, null);
                } else {
                    ResponseUtil.error(exchange, 400, "No se pudo eliminar el cliente.");
                }
                return;
            }

            ResponseUtil.error(exchange, 405, "Método no permitido.");

        } catch (Exception ex) {
            ResponseUtil.error(exchange, 500, "Error en controlador de clientes: " + ex.getMessage());
        }
    }

    private ClienteDTO parseCliente(String body) {
        ClienteDTO cliente = new ClienteDTO();
        Integer clienteId = JsonUtil.getIntegerField(body, "clienteId");
        if (clienteId != null) {
            cliente.setClienteId(clienteId);
        }
        Integer personaId = JsonUtil.getIntegerField(body, "personaId");
        if (personaId != null) {
            cliente.setPersonaId(personaId);
        }

        PersonaDTO persona = new PersonaDTO();
        if (personaId != null) {
            persona.setPersonaId(personaId);
        }
        persona.setNombre(JsonUtil.getStringField(body, "nombre"));
        persona.setApellido(JsonUtil.getStringField(body, "apellido"));
        persona.setNumeroDocumento(JsonUtil.getStringField(body, "numeroDocumento"));
        persona.setEmail(JsonUtil.getStringField(body, "email"));
        persona.setTelefono(JsonUtil.getStringField(body, "telefono"));
        persona.setDireccion(JsonUtil.getStringField(body, "direccion"));
        Integer tipoDocId = JsonUtil.getIntegerField(body, "tipoDocumentoId");
        if (tipoDocId != null) {
            persona.setTipoDocumentoId(tipoDocId);
        }

        cliente.setPersona(persona);
        return cliente;
    }

    private int extractId(String path, String prefix, String suffix) {
        String value = path.substring(prefix.length());
        if (suffix != null) {
            value = value.substring(0, value.length() - suffix.length());
        }
        return Integer.parseInt(value);
    }
}
