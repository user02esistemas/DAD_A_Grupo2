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

/** Implementacion de ventas con flujo transaccional completo. */
public class VentaServiceImpl extends UnicastRemoteObject implements IVentaService {

    private static final long serialVersionUID = 1L;
    private final VentaDAO ventaDAO = new VentaDAO();
    private final DetalleVentaDAO detalleVentaDAO = new DetalleVentaDAO();

    public VentaServiceImpl() throws RemoteException {
        super();
    }

    public VentaDTO registrarVenta(VentaDTO venta) throws RemoteException {
        try {
            return ventaDAO.registrar(venta);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al registrar venta.", ex);
        }
    }

    public List<VentaDTO> listarVentas(Date fechaInicio, Date fechaFin) throws RemoteException {
        try {
            return ventaDAO.listar(fechaInicio, fechaFin);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar ventas.", ex);
        }
    }

    public VentaDTO buscarVentaPorId(int ventaId) throws RemoteException {
        try {
            return ventaDAO.buscarPorId(ventaId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al buscar venta.", ex);
        }
    }

    public List<DetalleVentaDTO> listarDetalleVenta(int ventaId) throws RemoteException {
        try {
            return detalleVentaDAO.listarPorVenta(ventaId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar detalle de venta.", ex);
        }
    }
}
