package dao.venta;

import config.ConexionBD;
import dto.venta.VentaDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * DAO base de ventas. El flujo transaccional venta-detalle-stock sera completado
 * por el responsable del modulo comercial.
 */
public class VentaDAO {

    public VentaDTO registrar(VentaDTO venta) throws SQLException {
        return venta;
    }

    public List<VentaDTO> listar(Date fechaInicio, Date fechaFin) throws SQLException {
        StringBuilder sql = new StringBuilder(selectVentaBase());
        sql.append("WHERE v.DeletedAt IS NULL ");
        if (fechaInicio != null) {
            sql.append("AND v.Fecha >= ? ");
        }
        if (fechaFin != null) {
            sql.append("AND v.Fecha <= ? ");
        }
        sql.append("ORDER BY v.Fecha DESC");

        List<VentaDTO> lista = new ArrayList<VentaDTO>();
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            int index = 1;
            if (fechaInicio != null) {
                ps.setTimestamp(index++, new Timestamp(fechaInicio.getTime()));
            }
            if (fechaFin != null) {
                ps.setTimestamp(index++, new Timestamp(fechaFin.getTime()));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapVenta(rs));
                }
            }
        }
        return lista;
    }

    public VentaDTO buscarPorId(int ventaId) throws SQLException {
        String sql = selectVentaBase() + "WHERE v.VentaId = ? AND v.DeletedAt IS NULL";
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, ventaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapVenta(rs);
                }
            }
        }
        return null;
    }

    private String selectVentaBase() {
        return "SELECT v.VentaId, v.Fecha, v.ClienteId, "
                + "LTRIM(RTRIM(ISNULL(pc.Nombre, N'') + N' ' + ISNULL(pc.Apellido, N''))) AS ClienteNombre, "
                + "v.TrabajadorId, LTRIM(RTRIM(ISNULL(pt.Nombre, N'') + N' ' + ISNULL(pt.Apellido, N''))) AS TrabajadorNombre, "
                + "v.MetodoPagoId, mp.Nombre AS MetodoPagoNombre, v.ComprobanteId, co.Nombre AS ComprobanteNombre, "
                + "v.Numeracion, v.MontoTotal, v.SesionCajaId, cj.Nombre AS CajaNombre, v.Estado, "
                + "v.CreatedAt, v.UpdatedAt, v.DeletedAt "
                + "FROM Ventas v "
                + "LEFT JOIN Clientes cl ON cl.ClienteId = v.ClienteId "
                + "LEFT JOIN Personas pc ON pc.PersonaId = cl.PersonaId "
                + "INNER JOIN Trabajadores tr ON tr.TrabajadorId = v.TrabajadorId "
                + "INNER JOIN Personas pt ON pt.PersonaId = tr.PersonaId "
                + "INNER JOIN MetodosPago mp ON mp.MetodoPagoId = v.MetodoPagoId "
                + "INNER JOIN Comprobantes co ON co.ComprobanteId = v.ComprobanteId "
                + "LEFT JOIN SesionesCaja sc ON sc.SesionCajaId = v.SesionCajaId "
                + "LEFT JOIN Cajas cj ON cj.CajaId = sc.CajaId ";
    }

    private VentaDTO mapVenta(ResultSet rs) throws SQLException {
        VentaDTO dto = new VentaDTO();
        dto.setVentaId(rs.getInt("VentaId"));
        dto.setFecha(rs.getTimestamp("Fecha"));
        int clienteId = rs.getInt("ClienteId");
        dto.setClienteId(rs.wasNull() ? null : clienteId);
        dto.setClienteNombre(rs.getString("ClienteNombre"));
        dto.setTrabajadorId(rs.getInt("TrabajadorId"));
        dto.setTrabajadorNombre(rs.getString("TrabajadorNombre"));
        dto.setMetodoPagoId(rs.getInt("MetodoPagoId"));
        dto.setMetodoPagoNombre(rs.getString("MetodoPagoNombre"));
        dto.setComprobanteId(rs.getInt("ComprobanteId"));
        dto.setComprobanteNombre(rs.getString("ComprobanteNombre"));
        dto.setNumeracion(rs.getString("Numeracion"));
        dto.setMontoTotal(rs.getBigDecimal("MontoTotal"));
        int sesionCajaId = rs.getInt("SesionCajaId");
        dto.setSesionCajaId(rs.wasNull() ? null : sesionCajaId);
        dto.setCajaNombre(rs.getString("CajaNombre"));
        dto.setEstado(rs.getString("Estado"));
        dto.setCreatedAt(rs.getTimestamp("CreatedAt"));
        dto.setUpdatedAt(rs.getTimestamp("UpdatedAt"));
        dto.setDeletedAt(rs.getTimestamp("DeletedAt"));
        return dto;
    }
}
