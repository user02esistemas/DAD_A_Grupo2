package dao.venta;

import config.ConexionBD;
import dto.venta.DetalleVentaDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO del detalle de ventas. */
public class DetalleVentaDAO {

    public List<DetalleVentaDTO> listarPorVenta(int ventaId) throws SQLException {
        String sql = "SELECT dv.VentaId, dv.ProductoId, p.Nombre AS ProductoNombre, "
                + "dv.Cantidad, dv.PrecioUnitario, dv.Subtotal, "
                + "dv.CreatedAt, dv.UpdatedAt, dv.DeletedAt "
                + "FROM DetalleVentas dv "
                + "INNER JOIN Productos p ON p.ProductoId = dv.ProductoId "
                + "WHERE dv.VentaId = ? AND dv.DeletedAt IS NULL "
                + "ORDER BY p.Nombre";

        List<DetalleVentaDTO> lista = new ArrayList<DetalleVentaDTO>();
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, ventaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetalleVentaDTO dto = new DetalleVentaDTO();
                    dto.setVentaId(rs.getInt("VentaId"));
                    dto.setProductoId(rs.getInt("ProductoId"));
                    dto.setProductoNombre(rs.getString("ProductoNombre"));
                    dto.setCantidad(rs.getInt("Cantidad"));
                    dto.setPrecioUnitario(rs.getBigDecimal("PrecioUnitario"));
                    dto.setSubtotal(rs.getBigDecimal("Subtotal"));
                    dto.setCreatedAt(rs.getTimestamp("CreatedAt"));
                    dto.setUpdatedAt(rs.getTimestamp("UpdatedAt"));
                    dto.setDeletedAt(rs.getTimestamp("DeletedAt"));
                    lista.add(dto);
                }
            }
        }
        return lista;
    }
}