package dao.producto;

import config.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** DAO especifico para operaciones de stock almacenado en la tabla Productos. */
public class StockDAO {

    public int consultarStock(int productoId) throws SQLException {
        String sql = "SELECT Stock FROM Productos WHERE ProductoId = ? AND DeletedAt IS NULL";
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, productoId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("Stock");
                }
            }
        }
        return 0;
    }

    public boolean actualizarStock(int productoId, int nuevoStock) throws SQLException {
        String sql = "UPDATE Productos SET Stock = ?, UpdatedAt = GETDATE() "
                + "WHERE ProductoId = ? AND DeletedAt IS NULL";
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, nuevoStock);
            ps.setInt(2, productoId);
            return ps.executeUpdate() > 0;
        }
    }
}
