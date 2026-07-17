package dao.producto;

import config.ConexionBD;
import dto.producto.PrecioDTO;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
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

    public PrecioDTO guardar(PrecioDTO precio) throws SQLException {
        validarPrecio(precio);
        validarTipoNoDuplicado(precio);
        if (precio.getPrecioId() > 0) {
            return actualizar(precio) ? buscarPorId(precio.getPrecioId()) : null;
        }
        return insertar(precio);
    }

    public boolean eliminar(int productoId, int precioId) throws SQLException {
        String sql = "UPDATE Precios SET DeletedAt = GETDATE() "
                + "WHERE PrecioId = ? AND ProductoId = ? AND DeletedAt IS NULL";

        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, precioId);
            ps.setInt(2, productoId);
            return ps.executeUpdate() > 0;
        }
    }

    private PrecioDTO insertar(PrecioDTO precio) throws SQLException {
        String sql = "INSERT INTO Precios (ProductoId, NombreId, Precio, CreatedAt) "
                + "VALUES (?, ?, ?, GETDATE())";

        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, precio.getProductoId());
            ps.setInt(2, precio.getNombreId());
            ps.setBigDecimal(3, precio.getPrecio());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    precio.setPrecioId(rs.getInt(1));
                }
            }
        }

        return buscarPorId(precio.getPrecioId());
    }

    private boolean actualizar(PrecioDTO precio) throws SQLException {
        String sql = "UPDATE Precios SET NombreId = ?, Precio = ?, UpdatedAt = GETDATE() "
                + "WHERE PrecioId = ? AND ProductoId = ? AND DeletedAt IS NULL";

        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, precio.getNombreId());
            ps.setBigDecimal(2, precio.getPrecio());
            ps.setInt(3, precio.getPrecioId());
            ps.setInt(4, precio.getProductoId());
            return ps.executeUpdate() > 0;
        }
    }

    private PrecioDTO buscarPorId(int precioId) throws SQLException {
        String sql = "SELECT pr.PrecioId, pr.ProductoId, pr.NombreId, np.Nombre AS NombrePrecio, "
                + "pr.Precio, pr.CreatedAt, pr.UpdatedAt, pr.DeletedAt "
                + "FROM Precios pr INNER JOIN NombrePrecios np ON pr.NombreId = np.NombreId "
                + "WHERE pr.PrecioId = ? AND pr.DeletedAt IS NULL";

        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, precioId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    PrecioDTO dto = new PrecioDTO();
                    dto.setPrecioId(rs.getInt("PrecioId"));
                    dto.setProductoId(rs.getInt("ProductoId"));
                    dto.setNombreId(rs.getInt("NombreId"));
                    dto.setNombrePrecio(rs.getString("NombrePrecio"));
                    dto.setPrecio(rs.getBigDecimal("Precio"));
                    dto.setCreatedAt(rs.getTimestamp("CreatedAt"));
                    dto.setUpdatedAt(rs.getTimestamp("UpdatedAt"));
                    dto.setDeletedAt(rs.getTimestamp("DeletedAt"));
                    return dto;
                }
            }
        }

        return null;
    }

    private void validarPrecio(PrecioDTO precio) {
        if (precio == null || precio.getProductoId() <= 0 || precio.getNombreId() <= 0) {
            throw new IllegalArgumentException("El producto y el tipo de precio son obligatorios.");
        }
        if (precio.getPrecio() == null || precio.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor a cero.");
        }
    }

    private void validarTipoNoDuplicado(PrecioDTO precio) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Precios "
                + "WHERE ProductoId = ? AND NombreId = ? AND DeletedAt IS NULL AND PrecioId <> ?";
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, precio.getProductoId());
            ps.setInt(2, precio.getNombreId());
            ps.setInt(3, precio.getPrecioId());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                if (rs.getInt(1) > 0) {
                    throw new IllegalArgumentException("Ya existe un precio activo con ese tipo para el producto.");
                }
            }
        }
    }
}
