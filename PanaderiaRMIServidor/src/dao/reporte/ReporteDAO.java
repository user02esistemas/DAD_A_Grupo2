package dao.reporte;

import config.ConexionBD;
import dto.reporte.DashboardDTO;
import dto.reporte.ReporteVentaDTO;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;


/** DAO base de reportes. Las consultas finales se completaran en el modulo de reportes. */
public class ReporteDAO {

    public DashboardDTO obtenerDashboard() throws SQLException {
        return new DashboardDTO();
    }

    public List<ReporteVentaDTO> reporteVentas(Date fechaInicio, Date fechaFin) throws SQLException {
        return new ArrayList<ReporteVentaDTO>();
    }

    public List<ReporteVentaDTO> obtenerReporteVentas(String fecha) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    } 
    
    public List<ReporteVentaDTO> obtenerVentasPorFecha(String fecha) throws SQLException {
        List<ReporteVentaDTO> lista = new ArrayList<>();
        String sql = "SELECT fecha, SUM(total) as total FROM Ventas WHERE CONVERT(date, fecha) = ? GROUP BY fecha";
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, fecha);
            ResultSet rs = ps.executeQuery();
            while(rs.next()) {
                lista.add(new ReporteVentaDTO(rs.getDate("fecha"), rs.getBigDecimal("total")));
            }
        }
        return lista;
    }
}

