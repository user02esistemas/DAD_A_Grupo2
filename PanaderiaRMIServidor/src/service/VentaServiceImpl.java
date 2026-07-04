package service;

import dao.venta.DetalleVentaDAO;
import dao.venta.VentaDAO;
import dto.venta.DetalleVentaDTO;
import dto.venta.VentaDTO;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;
import rmi.IVentaService;

/** Implementacion base de ventas. Publica el contrato para el modulo comercial. */
public class VentaServiceImpl extends UnicastRemoteObject implements IVentaService {

    private static final long serialVersionUID = 1L;
    private final VentaDAO ventaDAO = new VentaDAO();
    private final DetalleVentaDAO detalleVentaDAO = new DetalleVentaDAO();

    public VentaServiceImpl() throws RemoteException {
        super();
    }

    public VentaDTO registrarVenta(VentaDTO venta) throws RemoteException {
        throw new RemoteException("Pendiente: registrar venta transaccional sera completado por el responsable del modulo ventas.");
    }

    public List<VentaDTO> listarVentas(Date fechaInicio, Date fechaFin) throws RemoteException {
        try {
            return ventaDAO.listar(fechaInicio, fechaFin);
        } catch (SQLException ex) {
            throw new RemoteException("Error al listar ventas.", ex);
        }
    }

    public VentaDTO buscarVentaPorId(int ventaId) throws RemoteException {
        try {
            return ventaDAO.buscarPorId(ventaId);
        } catch (SQLException ex) {
            throw new RemoteException("Error al buscar venta.", ex);
        }
    }

    public List<DetalleVentaDTO> listarDetalleVenta(int ventaId) throws RemoteException {
        try {
            return detalleVentaDAO.listarPorVenta(ventaId);
        } catch (SQLException ex) {
            throw new RemoteException("Error al listar detalle de venta.", ex);
        }
    }
}
