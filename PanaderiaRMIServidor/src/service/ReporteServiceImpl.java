package service;

import dao.reporte.ReporteDAO;
import dto.reporte.DashboardDTO;
import dto.reporte.ReporteVentaDTO;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;
import rmi.IReporteService;

/** Implementacion base de reportes e indicadores. */
public class ReporteServiceImpl extends UnicastRemoteObject implements IReporteService {

    private static final long serialVersionUID = 1L;
    private final ReporteDAO reporteDAO = new ReporteDAO();

    public ReporteServiceImpl() throws RemoteException {
        super();
    }

    public DashboardDTO obtenerDashboard() throws RemoteException {
        try {
            return reporteDAO.obtenerDashboard();
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al obtener dashboard.", ex);
        }
    }

    public List<ReporteVentaDTO> reporteVentas(Date fechaInicio, Date fechaFin) throws RemoteException {
        try {
            return reporteDAO.reporteVentas(fechaInicio, fechaFin);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al generar reporte de ventas.", ex);
        }
    }

    @Override
    public List<ReporteVentaDTO> obtenerReporteVentas(String fecha) throws RemoteException {
        return reporteDAO.obtenerReporteVentas(fecha);
    } 
}
