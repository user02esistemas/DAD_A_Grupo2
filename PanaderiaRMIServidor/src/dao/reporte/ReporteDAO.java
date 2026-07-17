package dao.reporte;

import config.ConexionBD;
import dto.reporte.DashboardDTO;
import dto.reporte.ReporteVentaDTO;
import dto.reporte.TendenciaDiariaDTO;
import dto.reporte.TopProductoDTO;
import dto.reporte.TopTrabajadorDTO;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReporteDAO {

    /**
     * Reporte de ventas por fecha específica (yyyy-MM-dd).
     * Si fecha es null, devuelve las ventas del día actual.
     */
    public List<ReporteVentaDTO> obtenerReporteVentas(String fecha) throws SQLException {
        List<ReporteVentaDTO> lista = new ArrayList<>();

        String sql = "SELECT v.VentaId, v.Fecha, " +
                     "       COALESCE(NULLIF(LTRIM(RTRIM(ISNULL(pc.Nombre, N'') + N' ' + ISNULL(pc.Apellido, N''))), N''), N'Sin cliente') AS ClienteNombre, " +
                     "       LTRIM(RTRIM(ISNULL(pt.Nombre, N'') + N' ' + ISNULL(pt.Apellido, N''))) AS TrabajadorNombre, " +
                     "       mp.Nombre AS MetodoPagoNombre, " +
                     "       co.Nombre AS ComprobanteNombre, " +
                     "       v.MontoTotal " +
                     "FROM Ventas v " +
                     "LEFT JOIN Clientes cl ON cl.ClienteId = v.ClienteId AND cl.DeletedAt IS NULL " +
                     "LEFT JOIN Personas pc ON pc.PersonaId = cl.PersonaId AND pc.DeletedAt IS NULL " +
                     "INNER JOIN Trabajadores tr ON tr.TrabajadorId = v.TrabajadorId AND tr.DeletedAt IS NULL " +
                     "INNER JOIN Personas pt ON pt.PersonaId = tr.PersonaId AND pt.DeletedAt IS NULL " +
                     "INNER JOIN MetodosPago mp ON mp.MetodoPagoId = v.MetodoPagoId AND mp.DeletedAt IS NULL " +
                     "INNER JOIN Comprobantes co ON co.ComprobanteId = v.ComprobanteId AND co.DeletedAt IS NULL " +
                     "WHERE v.DeletedAt IS NULL AND v.Fecha >= ? AND v.Fecha < DATEADD(day, 1, ?) " +
                     "ORDER BY v.Fecha DESC";

        Date fechaReporte = fecha == null ? new Date(System.currentTimeMillis()) : parseDate(fecha, "fecha");
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, fechaReporte);
            ps.setDate(2, fechaReporte);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearReporteVenta(rs));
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

        String sql = "SELECT v.VentaId, v.Fecha, " +
                     "       COALESCE(NULLIF(LTRIM(RTRIM(ISNULL(pc.Nombre, N'') + N' ' + ISNULL(pc.Apellido, N''))), N''), N'Sin cliente') AS ClienteNombre, " +
                     "       LTRIM(RTRIM(ISNULL(pt.Nombre, N'') + N' ' + ISNULL(pt.Apellido, N''))) AS TrabajadorNombre, " +
                     "       mp.Nombre AS MetodoPagoNombre, " +
                     "       co.Nombre AS ComprobanteNombre, " +
                     "       v.MontoTotal " +
                     "FROM Ventas v " +
                     "LEFT JOIN Clientes cl ON cl.ClienteId = v.ClienteId AND cl.DeletedAt IS NULL " +
                     "LEFT JOIN Personas pc ON pc.PersonaId = cl.PersonaId AND pc.DeletedAt IS NULL " +
                     "INNER JOIN Trabajadores tr ON tr.TrabajadorId = v.TrabajadorId AND tr.DeletedAt IS NULL " +
                     "INNER JOIN Personas pt ON pt.PersonaId = tr.PersonaId AND pt.DeletedAt IS NULL " +
                     "INNER JOIN MetodosPago mp ON mp.MetodoPagoId = v.MetodoPagoId AND mp.DeletedAt IS NULL " +
                     "INNER JOIN Comprobantes co ON co.ComprobanteId = v.ComprobanteId AND co.DeletedAt IS NULL " +
                     "WHERE v.DeletedAt IS NULL AND v.Fecha >= ? AND v.Fecha < DATEADD(day, 1, ?) " +
                     "ORDER BY v.Fecha DESC";

        Date inicio = parseDate(fechaInicio, "fechaInicio");
        Date fin = parseDate(fechaFin, "fechaFin");
        if (inicio.after(fin)) {
            throw new SQLException("La fecha de inicio no puede ser posterior a la fecha de fin.");
        }

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, inicio);
            ps.setDate(2, fin);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearReporteVenta(rs));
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

        String sqlVentasHoy = "SELECT ISNULL(SUM(ISNULL(v.MontoTotal, 0)), 0) AS VentasDelDia, "
                + "COUNT(*) AS VentasRegistradas, "
                + "ISNULL(AVG(ISNULL(v.MontoTotal, 0)), 0) AS TicketPromedioHoy "
                + "FROM Ventas v "
                + "WHERE v.DeletedAt IS NULL "
                + "AND v.Fecha >= CONVERT(date, GETDATE()) "
                + "AND v.Fecha < DATEADD(day, 1, CONVERT(date, GETDATE()))";
        String sqlProductos = "SELECT COUNT(*) AS ProductosActivos, "
                + "COALESCE(SUM(CASE WHEN ISNULL(Stock, 0) <= 5 THEN 1 ELSE 0 END), 0) AS ProductosBajoStock "
                + "FROM Productos WHERE DeletedAt IS NULL";
        String sqlTendencia = "WITH Dias AS ("
                + "SELECT DATEADD(day, n.Valor, CONVERT(date, GETDATE())) AS Fecha "
                + "FROM (VALUES (-6), (-5), (-4), (-3), (-2), (-1), (0)) n(Valor)) "
                + "SELECT d.Fecha, ISNULL(SUM(ISNULL(v.MontoTotal, 0)), 0) AS Ventas, "
                + "COUNT(v.VentaId) AS VentasRegistradas "
                + "FROM Dias d "
                + "LEFT JOIN Ventas v ON v.DeletedAt IS NULL "
                + "AND v.Fecha >= d.Fecha AND v.Fecha < DATEADD(day, 1, d.Fecha) "
                + "GROUP BY d.Fecha ORDER BY d.Fecha";
        String sqlProductosMasVendidos = "SELECT TOP (5) p.ProductoId, p.Nombre AS NombreProducto, "
                + "SUM(dv.Cantidad) AS CantidadVendida, "
                + "ISNULL(SUM(dv.Cantidad * dv.PrecioUnitario), 0) AS MontoTotal "
                + "FROM DetalleVentas dv "
                + "INNER JOIN Ventas v ON v.VentaId = dv.VentaId AND v.DeletedAt IS NULL "
                + "INNER JOIN Productos p ON p.ProductoId = dv.ProductoId AND p.DeletedAt IS NULL "
                + "WHERE dv.DeletedAt IS NULL "
                + "AND v.Fecha >= DATEADD(day, -6, CONVERT(date, GETDATE())) "
                + "AND v.Fecha < DATEADD(day, 1, CONVERT(date, GETDATE())) "
                + "GROUP BY p.ProductoId, p.Nombre "
                + "ORDER BY SUM(dv.Cantidad) DESC, SUM(dv.Cantidad * dv.PrecioUnitario) DESC, p.Nombre ASC";
        String sqlTrabajadoresDestacados = "SELECT TOP (5) tr.TrabajadorId, "
                + "LTRIM(RTRIM(ISNULL(pt.Nombre, N'') + N' ' + ISNULL(pt.Apellido, N''))) AS NombreTrabajador, "
                + "COUNT(v.VentaId) AS VentasRegistradas, "
                + "ISNULL(SUM(ISNULL(v.MontoTotal, 0)), 0) AS MontoTotal "
                + "FROM Ventas v "
                + "INNER JOIN Trabajadores tr ON tr.TrabajadorId = v.TrabajadorId AND tr.DeletedAt IS NULL "
                + "INNER JOIN Personas pt ON pt.PersonaId = tr.PersonaId AND pt.DeletedAt IS NULL "
                + "WHERE v.DeletedAt IS NULL "
                + "AND v.Fecha >= DATEADD(day, -6, CONVERT(date, GETDATE())) "
                + "AND v.Fecha < DATEADD(day, 1, CONVERT(date, GETDATE())) "
                + "GROUP BY tr.TrabajadorId, pt.Nombre, pt.Apellido "
                + "ORDER BY COUNT(v.VentaId) DESC, SUM(ISNULL(v.MontoTotal, 0)) DESC, pt.Nombre ASC, pt.Apellido ASC";
        String sqlVentasRecientes = "SELECT TOP (8) v.VentaId, v.Fecha, "
                + "COALESCE(NULLIF(LTRIM(RTRIM(ISNULL(pc.Nombre, N'') + N' ' + ISNULL(pc.Apellido, N''))), N''), N'Sin cliente') AS ClienteNombre, "
                + "LTRIM(RTRIM(ISNULL(pt.Nombre, N'') + N' ' + ISNULL(pt.Apellido, N''))) AS TrabajadorNombre, "
                + "mp.Nombre AS MetodoPagoNombre, co.Nombre AS ComprobanteNombre, v.MontoTotal "
                + "FROM Ventas v "
                + "LEFT JOIN Clientes cl ON cl.ClienteId = v.ClienteId AND cl.DeletedAt IS NULL "
                + "LEFT JOIN Personas pc ON pc.PersonaId = cl.PersonaId AND pc.DeletedAt IS NULL "
                + "INNER JOIN Trabajadores tr ON tr.TrabajadorId = v.TrabajadorId AND tr.DeletedAt IS NULL "
                + "INNER JOIN Personas pt ON pt.PersonaId = tr.PersonaId AND pt.DeletedAt IS NULL "
                + "INNER JOIN MetodosPago mp ON mp.MetodoPagoId = v.MetodoPagoId AND mp.DeletedAt IS NULL "
                + "INNER JOIN Comprobantes co ON co.ComprobanteId = v.ComprobanteId AND co.DeletedAt IS NULL "
                + "WHERE v.DeletedAt IS NULL ORDER BY v.Fecha DESC, v.VentaId DESC";

        try (Connection conn = ConexionBD.obtenerConexion()) {
            cargarVentasHoy(conn, sqlVentasHoy, dto);
            cargarProductos(conn, sqlProductos, dto);
            cargarTendencia(conn, sqlTendencia, dto);
            cargarProductosMasVendidos(conn, sqlProductosMasVendidos, dto);
            cargarTrabajadoresDestacados(conn, sqlTrabajadoresDestacados, dto);
            cargarVentasRecientes(conn, sqlVentasRecientes, dto);
        }

        return dto;
    }

    private void cargarVentasHoy(Connection conn, String sql, DashboardDTO dto) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                dto.setVentasDelDia(rs.getBigDecimal("VentasDelDia"));
                dto.setVentasRegistradas(rs.getInt("VentasRegistradas"));
                dto.setTicketPromedioHoy(rs.getBigDecimal("TicketPromedioHoy"));
            }
        }
    }

    private void cargarProductos(Connection conn, String sql, DashboardDTO dto) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                dto.setProductosActivos(rs.getInt("ProductosActivos"));
                dto.setProductosBajoStock(rs.getInt("ProductosBajoStock"));
            }
        }
    }

    private void cargarTendencia(Connection conn, String sql, DashboardDTO dto) throws SQLException {
        List<TendenciaDiariaDTO> tendencia = new ArrayList<TendenciaDiariaDTO>();
        BigDecimal total = BigDecimal.ZERO;
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                TendenciaDiariaDTO dia = new TendenciaDiariaDTO();
                dia.setFecha(rs.getDate("Fecha"));
                dia.setVentas(rs.getBigDecimal("Ventas"));
                dia.setVentasRegistradas(rs.getInt("VentasRegistradas"));
                tendencia.add(dia);
                total = total.add(dia.getVentas());
            }
        }
        dto.setTendenciaUltimos7Dias(tendencia);
        dto.setVentasUltimos7Dias(total);
    }

    private void cargarProductosMasVendidos(Connection conn, String sql, DashboardDTO dto) throws SQLException {
        List<TopProductoDTO> productos = new ArrayList<TopProductoDTO>();
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                TopProductoDTO producto = new TopProductoDTO();
                producto.setProductoId(rs.getInt("ProductoId"));
                producto.setNombreProducto(rs.getString("NombreProducto"));
                producto.setCantidadVendida(rs.getInt("CantidadVendida"));
                producto.setMontoTotal(rs.getBigDecimal("MontoTotal"));
                productos.add(producto);
            }
        }
        dto.setProductosMasVendidos(productos);
    }

    private void cargarTrabajadoresDestacados(Connection conn, String sql, DashboardDTO dto) throws SQLException {
        List<TopTrabajadorDTO> trabajadores = new ArrayList<TopTrabajadorDTO>();
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                TopTrabajadorDTO trabajador = new TopTrabajadorDTO();
                trabajador.setTrabajadorId(rs.getInt("TrabajadorId"));
                trabajador.setNombreTrabajador(rs.getString("NombreTrabajador"));
                trabajador.setVentasRegistradas(rs.getInt("VentasRegistradas"));
                trabajador.setMontoTotal(rs.getBigDecimal("MontoTotal"));
                trabajadores.add(trabajador);
            }
        }
        dto.setTrabajadoresDestacados(trabajadores);
    }

    private void cargarVentasRecientes(Connection conn, String sql, DashboardDTO dto) throws SQLException {
        List<ReporteVentaDTO> ventas = new ArrayList<ReporteVentaDTO>();
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ventas.add(mapearReporteVenta(rs));
            }
        }
        dto.setVentasRecientes(ventas);
    }

    private ReporteVentaDTO mapearReporteVenta(ResultSet rs) throws SQLException {
        ReporteVentaDTO dto = new ReporteVentaDTO();
        dto.setVentaId(rs.getInt("VentaId"));
        dto.setFecha(rs.getTimestamp("Fecha"));
        dto.setClienteNombre(rs.getString("ClienteNombre"));
        dto.setTrabajadorNombre(rs.getString("TrabajadorNombre"));
        dto.setMetodoPagoNombre(rs.getString("MetodoPagoNombre"));
        dto.setComprobanteNombre(rs.getString("ComprobanteNombre"));
        dto.setMontoTotal(rs.getBigDecimal("MontoTotal"));
        return dto;
    }

    private Date parseDate(String value, String field) throws SQLException {
        if (value == null || value.trim().isEmpty()) {
            throw new SQLException(field + " es obligatorio y debe tener formato yyyy-MM-dd.");
        }
        try {
            return Date.valueOf(LocalDate.parse(value));
        } catch (RuntimeException ex) {
            throw new SQLException(field + " debe tener formato yyyy-MM-dd.", ex);
        }
    }
}
