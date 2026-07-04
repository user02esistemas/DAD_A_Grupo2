package dao.reporte;

import dto.reporte.DashboardDTO;
import dto.reporte.ReporteVentaDTO;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/** DAO base de reportes. Las consultas finales se completaran en el modulo de reportes. */
public class ReporteDAO {

    public DashboardDTO obtenerDashboard() throws SQLException {
        return new DashboardDTO();
    }

    public List<ReporteVentaDTO> reporteVentas(Date fechaInicio, Date fechaFin) throws SQLException {
        return new ArrayList<ReporteVentaDTO>();
    }
}
