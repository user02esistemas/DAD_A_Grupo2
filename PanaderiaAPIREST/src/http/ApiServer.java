package http;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import config.ApiConfig;
import controller.auth.AuthController;
import controller.caja.CajaController;
import controller.catalogo.CatalogoController;
import controller.health.HealthController;
import controller.producto.ProductoController;
import controller.producto.SurtidoController;
import controller.reporte.ReporteController; // Asegúrate de que este paquete exista
import controller.seguridad.SeguridadController;
import controller.venta.VentaController;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;
import rmi.RMIServiceLocator;
import controller.persona.ClienteController;
import controller.persona.TrabajadorController;

public class ApiServer {

    private final RMIServiceLocator locator = new RMIServiceLocator();
    private final HealthController healthController = new HealthController();
    private final AuthController authController = new AuthController(locator);
    private final CatalogoController catalogoController = new CatalogoController(locator);
    private final CajaController cajaController = new CajaController(locator);
    private final ProductoController productoController = new ProductoController(locator);
    private final SurtidoController surtidoController = new SurtidoController(locator);
    private final ReporteController reporteController = new ReporteController(locator);
    private final VentaController ventaController = new VentaController(locator);
    private final ClienteController clienteController = new ClienteController(locator);
    private final TrabajadorController trabajadorController = new TrabajadorController(locator);
    private final SeguridadController seguridadController = new SeguridadController(locator);
    public void start() throws IOException {
        validarConfiguracion();
        HttpServer server = HttpServer.create(new InetSocketAddress(ApiConfig.API_PORT), 0);
        server.createContext("/", this::dispatch);
        server.setExecutor(Executors.newFixedThreadPool(10));
        server.start();

        System.out.println("PanaderiaAPIREST iniciada en puerto " + ApiConfig.API_PORT);
        System.out.println("RMI destino: " + ApiConfig.RMI_HOST + ":" + ApiConfig.RMI_PORT);
    }

    private void validarConfiguracion() {
        if (ApiConfig.JWT_SECRET == null || ApiConfig.JWT_SECRET.trim().length() < 16) {
            throw new IllegalStateException("Configure JWT_SECRET con al menos 16 caracteres antes de iniciar la API.");
        }
    }

    private void dispatch(HttpExchange exchange) throws IOException {
        if (CorsUtil.handleOptions(exchange)) {
            return;
        }

        String path = exchange.getRequestURI().getPath();
        try {
            if (path.startsWith("/uploads/")) {
                UploadUtil.servir(exchange, path);
            } else if ("/api/health".equals(path)) {
                healthController.handle(exchange);
            } else if ("/api/auth/login".equals(path)) {
                authController.login(exchange);
            } else if ("/api/auth/me".equals(path)) {
                authController.me(exchange);
            } else if (path.startsWith("/api/catalogos")) {
                catalogoController.handle(exchange, path);
            } else if (path.startsWith("/api/caja")) {
                cajaController.handle(exchange, path);
            } else if (path.startsWith("/api/productos")) {
                productoController.handle(exchange, path);
            } else if (path.startsWith("/api/surtidos")) {
                surtidoController.handle(exchange, path);
            } else if (path.startsWith("/api/reportes")) {
                reporteController.handle(exchange, path);
            } else if (path.startsWith("/api/ventas")) {
                ventaController.handle(exchange, path);
            } else if (path.startsWith("/api/clientes")) {
                clienteController.handle(exchange, path);
            } else if (path.startsWith("/api/trabajadores")) {
                trabajadorController.handle(exchange, path);
            } else if (path.startsWith("/api/usuarios") || path.startsWith("/api/roles")
                    || path.startsWith("/api/permisos")) {
                seguridadController.handle(exchange, path);
            } else {
                ResponseUtil.error(exchange, 404, "Endpoint no encontrado.");
            }
        } catch (Exception ex) {
            System.err.println("Error interno de API: " + ex.getMessage());
            ResponseUtil.error(exchange, 500, "Error interno de API.");
        }
    }
}
