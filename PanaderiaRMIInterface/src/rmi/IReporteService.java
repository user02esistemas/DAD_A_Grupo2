package rmi;

import dto.reporte.DashboardDTO;
import dto.reporte.ReporteVentaDTO;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.Date;
import java.util.List;

public interface IReporteService extends Remote {

    List<ReporteVentaDTO> obtenerReporteVentas(String fecha) throws RemoteException;

    List<ReporteVentaDTO> reporteVentasPorRango(String fechaInicio, String fechaFin) throws RemoteException;

    /**
     * Contrato anterior conservado para clientes RMI ya desplegados.
     */
    List<ReporteVentaDTO> reporteVentas(Date fechaInicio, Date fechaFin) throws RemoteException;

    DashboardDTO obtenerDashboard() throws RemoteException;
}
