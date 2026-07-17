package service;

import dao.reporte.ReporteDAO;
import dto.reporte.DashboardDTO;
import dto.reporte.ReporteVentaDTO;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import rmi.IReporteService;

public class ReporteServiceImpl extends UnicastRemoteObject implements IReporteService {

    private static final long serialVersionUID = 1L;
    private final ReporteDAO reporteDAO = new ReporteDAO();

    public ReporteServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public List<ReporteVentaDTO> obtenerReporteVentas(String fecha) throws RemoteException {
        try {
            return reporteDAO.obtenerReporteVentas(fecha);
        } catch (SQLException ex) {
            throw new RemoteException("Error al obtener reporte de ventas: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<ReporteVentaDTO> reporteVentasPorRango(String fechaInicio, String fechaFin) throws RemoteException {
        try {
            return reporteDAO.reporteVentasPorRango(fechaInicio, fechaFin);
        } catch (SQLException ex) {
            throw new RemoteException("Error al generar reporte por rango: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<ReporteVentaDTO> reporteVentas(Date fechaInicio, Date fechaFin) throws RemoteException {
        if (fechaInicio == null || fechaFin == null) {
            throw new RemoteException("Las fechas de inicio y fin son obligatorias.");
        }
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        return reporteVentasPorRango(format.format(fechaInicio), format.format(fechaFin));
    }

    @Override
    public DashboardDTO obtenerDashboard() throws RemoteException {
        try {
            return reporteDAO.obtenerDashboard();
        } catch (SQLException ex) {
            throw new RemoteException("Error al obtener dashboard: " + ex.getMessage(), ex);
        }
    }
}
