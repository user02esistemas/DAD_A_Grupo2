package dao.venta;

import config.ConexionBD;
import dto.venta.DetalleVentaDTO;
import dto.venta.VentaDTO;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import dao.caja.CajaDAO;
import dto.caja.MovimientoCajaDTO;

/**
 * DAO de ventas con flujo transaccional completo: inserta cabecera, detalles y
 * descuenta stock en una sola transaccion.
 */
public class VentaDAO {

    private final CajaDAO cajaDAO = new CajaDAO();

    public VentaDTO registrar(VentaDTO venta) throws SQLException {
        Connection cn = null;
        try {
            cn = ConexionBD.obtenerConexion();
            cn.setAutoCommit(false);

            // 1. Insertar cabecera
            String sqlCabecera = "INSERT INTO Ventas (Fecha, ClienteId, TrabajadorId, MetodoPagoId, "
                    + "ComprobanteId, SesionCajaId, MontoTotal, Estado, CreatedAt) "
                    + "VALUES (GETDATE(), ?, ?, ?, ?, ?, ?, 'REGISTRADA', GETDATE())";

            int ventaId;
            try (PreparedStatement ps = cn.prepareStatement(sqlCabecera, Statement.RETURN_GENERATED_KEYS)) {
                if (venta.getClienteId() != null) {
                    ps.setInt(1, venta.getClienteId());
                } else {
                    ps.setNull(1, Types.INTEGER);
                }
                ps.setInt(2, venta.getTrabajadorId());
                ps.setInt(3, venta.getMetodoPagoId());
                ps.setInt(4, venta.getComprobanteId());
                if (venta.getSesionCajaId() != null) {
                    ps.setInt(5, venta.getSesionCajaId());
                } else {
                    ps.setNull(5, Types.INTEGER);
                }
                ps.setBigDecimal(6, calcularTotal(venta.getDetalles()));
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        ventaId = keys.getInt(1);
                    } else {
                        throw new SQLException("No se pudo obtener el ID de la venta insertada.");
                    }
                }
            }

            // 2. Insertar detalles y descontar stock
            String sqlDetalle = "INSERT INTO DetalleVentas (VentaId, ProductoId, Cantidad, PrecioUnitario, CreatedAt) "
                    + "VALUES (?, ?, ?, ?, GETDATE())";
            String sqlStock = "UPDATE Productos SET Stock = Stock - ? WHERE ProductoId = ? AND Stock >= ?";

            for (DetalleVentaDTO detalle : venta.getDetalles()) {
                try (PreparedStatement ps = cn.prepareStatement(sqlDetalle)) {
                    ps.setInt(1, ventaId);
                    ps.setInt(2, detalle.getProductoId());
                    ps.setInt(3, detalle.getCantidad());
                    ps.setBigDecimal(4, detalle.getPrecioUnitario());
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = cn.prepareStatement(sqlStock)) {
                    ps.setInt(1, detalle.getCantidad());
                    ps.setInt(2, detalle.getProductoId());
                    ps.setInt(3, detalle.getCantidad());
                    int rows = ps.executeUpdate();
                    if (rows == 0) {
                        throw new SQLException("Stock insuficiente para el producto ID " + detalle.getProductoId());
                    }
                }
            }

            // ============================================================
            // 3. Insertar movimiento en caja SOLO si el método de pago afecta caja
            // ============================================================
            String sqlAfectaCaja = "SELECT AfectaCaja FROM MetodosPago WHERE MetodoPagoId = ?";
            boolean afectaCaja = false;
            try (PreparedStatement ps = cn.prepareStatement(sqlAfectaCaja)) {
                ps.setInt(1, venta.getMetodoPagoId());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        afectaCaja = rs.getBoolean("AfectaCaja");
                    }
                }
            }

            if (afectaCaja && venta.getSesionCajaId() != null && venta.getSesionCajaId() > 0) {
                BigDecimal total = calcularTotal(venta.getDetalles());
                String sqlMovimiento = "INSERT INTO MovimientosCaja "
                        + "(SesionCajaId, VentaId, MetodoPagoId, UsuarioId, TipoMovimiento, Monto, Descripcion, Fecha, Estado) "
                        + "VALUES (?, ?, ?, ?, 'VENTA', ?, ?, GETDATE(), 'ACTIVO')";
                try (PreparedStatement ps = cn.prepareStatement(sqlMovimiento)) {
                    ps.setInt(1, venta.getSesionCajaId());
                    ps.setInt(2, ventaId);
                    ps.setInt(3, venta.getMetodoPagoId());
                    ps.setInt(4, venta.getUsuarioId());
                    ps.setBigDecimal(5, total);
                    ps.setString(6, "Venta #" + ventaId + " - Efectivo");
                    ps.executeUpdate();
                }
            }

            cn.commit();
            venta.setVentaId(ventaId);
            return venta;

        } catch (SQLException ex) {
            if (cn != null) {
                try {
                    cn.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw ex;
        } finally {
            if (cn != null) {
                try {
                    cn.setAutoCommit(true);
                    cn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    private BigDecimal calcularTotal(List<DetalleVentaDTO> detalles) {
        BigDecimal total = BigDecimal.ZERO;
        for (DetalleVentaDTO d : detalles) {
            BigDecimal precio = d.getPrecioUnitario() == null ? BigDecimal.ZERO : d.getPrecioUnitario();
            total = total.add(precio.multiply(new BigDecimal(d.getCantidad())));
        }
        return total;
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
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql.toString())) {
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
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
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
