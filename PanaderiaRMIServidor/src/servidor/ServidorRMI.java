package servidor;

import config.ServidorConfig;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import rmi.ICajaService;
import rmi.ICatalogoService;
import rmi.IPersonaService;
import rmi.IProductoService;
import rmi.IReporteService;
import rmi.ISeguridadService;
import rmi.IVentaService;
import service.CajaServiceImpl;
import service.CatalogoServiceImpl;
import service.PersonaServiceImpl;
import service.ProductoServiceImpl;
import service.ReporteServiceImpl;
import service.SeguridadServiceImpl;
import service.VentaServiceImpl;

/**
 * Punto de arranque real del servidor RMI. Crea el registry y publica todos los
 * servicios con nombres estables para que la API REST pueda localizarlos.
 */
public class ServidorRMI {

    public void iniciar() throws Exception {
        Registry registry = LocateRegistry.createRegistry(ServidorConfig.RMI_PORT);

        ICatalogoService catalogoService = new CatalogoServiceImpl();
        ICajaService cajaService = new CajaServiceImpl();
        IProductoService productoService = new ProductoServiceImpl();
        IPersonaService personaService = new PersonaServiceImpl();
        IVentaService ventaService = new VentaServiceImpl();
        ISeguridadService seguridadService = new SeguridadServiceImpl();
        IReporteService reporteService = new ReporteServiceImpl();

        registry.rebind(ServidorConfig.RMI_CATALOGO_SERVICE, catalogoService);
        registry.rebind(ServidorConfig.RMI_CAJA_SERVICE, cajaService);
        registry.rebind(ServidorConfig.RMI_PRODUCTO_SERVICE, productoService);
        registry.rebind(ServidorConfig.RMI_PERSONA_SERVICE, personaService);
        registry.rebind(ServidorConfig.RMI_VENTA_SERVICE, ventaService);
        registry.rebind(ServidorConfig.RMI_SEGURIDAD_SERVICE, seguridadService);
        registry.rebind(ServidorConfig.RMI_REPORTE_SERVICE, reporteService);

        System.out.println("Servidor RMI de Panaderia Don Andres iniciado.");
        System.out.println("Puerto RMI: " + ServidorConfig.RMI_PORT);
        System.out.println("Base de datos: " + ServidorConfig.DB_NAME);
        System.out.println("Servicios publicados: catalogoService, cajaService, productoService, personaService, ventaService, seguridadService, reporteService");
    }
}
