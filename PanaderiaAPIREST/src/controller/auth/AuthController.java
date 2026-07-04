package controller.auth;

import com.sun.net.httpserver.HttpExchange;
import dto.seguridad.LoginDTO;
import dto.seguridad.SesionDTO;
import dto.seguridad.UsuarioDTO;
import http.JsonUtil;
import http.RequestUtil;
import http.ResponseUtil;
import java.io.IOException;
import rmi.RMIServiceLocator;
import security.AuthContext;
import security.AuthFilter;
import security.JwtUtil;

/** Controlador de autenticacion. RMI valida credenciales y la API genera JWT. */
public class AuthController {

    private final RMIServiceLocator locator;

    public AuthController(RMIServiceLocator locator) {
        this.locator = locator;
    }

    public void login(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            ResponseUtil.error(exchange, 405, "Metodo no permitido.");
            return;
        }

        String body = RequestUtil.readBody(exchange);
        String nombreUsuario = JsonUtil.getStringField(body, "nombreUsuario");
        String password = JsonUtil.getStringField(body, "password");
        if (nombreUsuario == null || password == null) {
            ResponseUtil.error(exchange, 400, "Debe enviar nombreUsuario y password.");
            return;
        }

        try {
            SesionDTO sesion = locator.seguridadService().login(new LoginDTO(nombreUsuario, password));
            if (sesion == null || sesion.getUsuario() == null) {
                ResponseUtil.error(exchange, 401, "Credenciales invalidas.");
                return;
            }
            String token = JwtUtil.generateToken(
                    sesion.getUsuario().getUsuarioId(),
                    sesion.getUsuario().getNombreUsuario(),
                    sesion.getPermisos()
            );
            sesion.setToken(token);
            ResponseUtil.ok(exchange, sesion);
        } catch (Exception ex) {
            ResponseUtil.error(exchange, 500, "Error al autenticar: " + ex.getMessage());
        }
    }

    public void me(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            ResponseUtil.error(exchange, 405, "Metodo no permitido.");
            return;
        }

        AuthContext auth = AuthFilter.authenticate(exchange);
        if (auth == null) {
            ResponseUtil.error(exchange, 401, "Token invalido o expirado.");
            return;
        }

        try {
            UsuarioDTO usuario = locator.seguridadService().buscarUsuarioPorNombre(auth.getNombreUsuario());
            ResponseUtil.ok(exchange, usuario);
        } catch (Exception ex) {
            ResponseUtil.error(exchange, 500, "Error al obtener usuario autenticado: " + ex.getMessage());
        }
    }
}
