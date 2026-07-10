package rmi;

import config.ApiConfig;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Localiza servicios RMI publicados por PanaderiaRMIServidor. La API REST no
 * accede a SQL Server directamente; siempre consume estos contratos remotos.
 */
public class RMIServiceLocator {

    private Registry registry;

    private Registry registry() throws RemoteException {
        if (registry == null) {
            registry = LocateRegistry.getRegistry(ApiConfig.RMI_HOST, ApiConfig.RMI_PORT);
        }
        return registry;
    }

    public ICatalogoService catalogoService() throws RemoteException, NotBoundException {
        return (ICatalogoService) registry().lookup("catalogoService");
    }

    public ICajaService cajaService() throws RemoteException, NotBoundException {
        return (ICajaService) registry().lookup("cajaService");
    }

    public IProductoService productoService() throws RemoteException, NotBoundException {
        return (IProductoService) registry().lookup("productoService");
    }

    public ISeguridadService seguridadService() throws RemoteException, NotBoundException {
        return (ISeguridadService) registry().lookup("seguridadService");
    }

    public IPersonaService personaService() throws RemoteException, NotBoundException {
        return (IPersonaService) registry().lookup("personaService");
    }

    public IVentaService ventaService() throws RemoteException, NotBoundException {
        return (IVentaService) registry().lookup("ventaService");
    }

    public IReporteService reporteService() throws RemoteException, NotBoundException {
        return (IReporteService) registry().lookup("reporteService");
    }
}
