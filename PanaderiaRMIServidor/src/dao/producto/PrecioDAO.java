package dao.producto;

import config.ConexionBD;
import dto.producto.PrecioDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO base de precios asociados a productos. */
public class PrecioDAO {

    public List<PrecioDTO> listarPorProducto(int productoId) throws SQLException {
        String sql = "SELECT pr.PrecioId, pr.ProductoId, pr.NombreId, np.Nombre AS NombrePrecio, "
                + "pr.Precio, pr.CreatedAt, pr.UpdatedAt, pr.DeletedAt "
                + "FROM Precios pr INNER JOIN NombrePrecios np ON pr.NombreId = np.NombreId "
                + "WHERE pr.ProductoId = ? AND pr.DeletedAt IS NULL ORDER BY np.Nombre";
        List<PrecioDTO> lista = new ArrayList<PrecioDTO>();
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, productoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PrecioDTO dto = new PrecioDTO();
                    dto.setPrecioId(rs.getInt("PrecioId"));
                    dto.setProductoId(rs.getInt("ProductoId"));
                    dto.setNombreId(rs.getInt("NombreId"));
                    dto.setNombrePrecio(rs.getString("NombrePrecio"));
                    dto.setPrecio(rs.getBigDecimal("Precio"));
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
