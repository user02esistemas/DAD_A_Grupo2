package rmi;

import dto.venta.DetalleVentaDTO;
import dto.venta.VentaDTO;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.Date;
import java.util.List;

/**
 * Contrato RMI del flujo comercial. La implementacion debe validar stock,
 * registrar cabecera/detalle y descontar inventario de forma transaccional.
 */
public interface IVentaService extends Remote {

    /** Registra una venta completa con su detalle. */
    VentaDTO registrarVenta(VentaDTO venta) throws RemoteException;

    /** Lista ventas en un rango de fechas opcional. */
    List<VentaDTO> listarVentas(Date fechaInicio, Date fechaFin) throws RemoteException;

    /** Obtiene una venta con sus datos principales. */
    VentaDTO buscarVentaPorId(int ventaId) throws RemoteException;

    /** Lista el detalle de productos de una venta. */
    List<DetalleVentaDTO> listarDetalleVenta(int ventaId) throws RemoteException;
}
