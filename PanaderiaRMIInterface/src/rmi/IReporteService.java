package rmi;

import dto.reporte.DashboardDTO;
import dto.reporte.ReporteVentaDTO;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.Date;
import java.util.List;

/**
 * Contrato RMI para indicadores y reportes. Mantiene las consultas analiticas
 * en el servidor para que web y movil no dupliquen calculos.
 */
public interface IReporteService extends Remote {

    /** Devuelve indicadores generales para el dashboard principal. */
    DashboardDTO obtenerDashboard() throws RemoteException;

    /** Devuelve ventas resumidas dentro de un rango de fechas opcional. */
    List<ReporteVentaDTO> reporteVentas(Date fechaInicio, Date fechaFin) throws RemoteException;
    
    List<ReporteVentaDTO> obtenerReporteVentas(String fecha) throws java.rmi.RemoteException;
    
}
