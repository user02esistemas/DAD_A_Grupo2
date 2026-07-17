package dao.reporte;

import config.ConexionBD;
import dto.reporte.DashboardDTO;
import dto.reporte.ReporteVentaDTO;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReporteDAO {

    /**
     * Reporte de ventas por fecha específica (yyyy-MM-dd).
     * Si fecha es null, devuelve las ventas del día actual.
     */
    public List<ReporteVentaDTO> obtenerReporteVentas(String fecha) throws SQLException {
        List<ReporteVentaDTO> lista = new ArrayList<>();

        String sql = "SELECT v.id AS ventaId, v.fecha, " +
                     "       ISNULL(per.nombre + ' ' + per.apellido, 'Sin cliente') AS clienteNombre, " +
                     "       trab.nombre + ' ' + trab.apellido AS trabajadorNombre, " +
                     "       mp.nombre AS metodoPagoNombre, " +
                     "       comp.nombre AS comprobanteNombre, " +
                     "       v.total AS montoTotal " +
                     "FROM Ventas v " +
                     "LEFT JOIN Personas per  ON v.clienteId = per.id " +
                     "JOIN Personas trab      ON v.trabajadorId = trab.id " +
                     "JOIN MetodosPago mp     ON v.metodoPagoId = mp.id " +
                     "JOIN Comprobantes comp  ON v.comprobanteId = comp.id " +
                     "WHERE CONVERT(date, v.fecha) = CONVERT(date, ISNULL(?, GETDATE())) " +
                     "ORDER BY v.fecha DESC";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fecha);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ReporteVentaDTO dto = new ReporteVentaDTO();
                    dto.setVentaId(rs.getInt("ventaId"));
                    dto.setFecha(rs.getDate("fecha"));
                    dto.setClienteNombre(rs.getString("clienteNombre"));
                    dto.setTrabajadorNombre(rs.getString("trabajadorNombre"));
                    dto.setMetodoPagoNombre(rs.getString("metodoPagoNombre"));
                    dto.setComprobanteNombre(rs.getString("comprobanteNombre"));
                    dto.setMontoTotal(rs.getBigDecimal("montoTotal"));
                    lista.add(dto);
                }
            }
        }
        return lista;
    }

    /**
     * Reporte de ventas por rango de fechas.
     */
    public List<ReporteVentaDTO> reporteVentasPorRango(String fechaInicio, String fechaFin) throws SQLException {
        List<ReporteVentaDTO> lista = new ArrayList<>();

        String sql = "SELECT v.id AS ventaId, v.fecha, " +
                     "       ISNULL(per.nombre + ' ' + per.apellido, 'Sin cliente') AS clienteNombre, " +
                     "       trab.nombre + ' ' + trab.apellido AS trabajadorNombre, " +
                     "       mp.nombre AS metodoPagoNombre, " +
                     "       comp.nombre AS comprobanteNombre, " +
                     "       v.total AS montoTotal " +
                     "FROM Ventas v " +
                     "LEFT JOIN Personas per  ON v.clienteId = per.id " +
                     "JOIN Personas trab      ON v.trabajadorId = trab.id " +
                     "JOIN MetodosPago mp     ON v.metodoPagoId = mp.id " +
                     "JOIN Comprobantes comp  ON v.comprobanteId = comp.id " +
                     "WHERE CONVERT(date, v.fecha) BETWEEN CONVERT(date, ?) AND CONVERT(date, ?) " +
                     "ORDER BY v.fecha DESC";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fechaInicio);
            ps.setString(2, fechaFin);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ReporteVentaDTO dto = new ReporteVentaDTO();
                    dto.setVentaId(rs.getInt("ventaId"));
                    dto.setFecha(rs.getDate("fecha"));
                    dto.setClienteNombre(rs.getString("clienteNombre"));
                    dto.setTrabajadorNombre(rs.getString("trabajadorNombre"));
                    dto.setMetodoPagoNombre(rs.getString("metodoPagoNombre"));
                    dto.setComprobanteNombre(rs.getString("comprobanteNombre"));
                    dto.setMontoTotal(rs.getBigDecimal("montoTotal"));
                    lista.add(dto);
                }
            }
        }
        return lista;
    }

    /**
     * Indicadores del dashboard administrativo.
     */
    public DashboardDTO obtenerDashboard() throws SQLException {
        DashboardDTO dto = new DashboardDTO();

        // Ventas del día
        String sqlVentas = "SELECT ISNULL(SUM(total), 0) AS ventasDelDia, " +
                           "       COUNT(*) AS ventasRegistradas " +
                           "FROM Ventas WHERE CONVERT(date, fecha) = CONVERT(date, GETDATE())";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlVentas);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                dto.setVentasDelDia(rs.getBigDecimal("ventasDelDia"));
                dto.setVentasRegistradas(rs.getInt("ventasRegistradas"));
            }
        }

        // Productos activos y bajo stock
        String sqlProductos = "SELECT " +
                              "  SUM(CASE WHEN activo = 1 THEN 1 ELSE 0 END) AS productosActivos, " +
                              "  SUM(CASE WHEN stock <= stockMinimo AND activo = 1 THEN 1 ELSE 0 END) AS productosBajoStock " +
                              "FROM Productos";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlProductos);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                dto.setProductosActivos(rs.getInt("productosActivos"));
                dto.setProductosBajoStock(rs.getInt("productosBajoStock"));
            }
        }

        return dto;
    }
}