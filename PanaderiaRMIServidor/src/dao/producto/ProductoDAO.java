package dao.producto;

import config.ConexionBD;
import dto.producto.ProductoDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO base de productos. Los CRUD completos quedan para el responsable del modulo. */
public class ProductoDAO {

    public List<ProductoDTO> listar(String texto) throws SQLException {
        String filtro = texto == null ? "" : texto.trim();
        String sql = "SELECT p.ProductoId, p.Nombre, p.Descripcion, p.CategoriaId, c.Nombre AS CategoriaNombre, "
                + "p.Stock, p.UnidadVentaMinima, p.UnidadMedidaId, u.Nombre AS UnidadMedidaNombre, "
                + "u.Abreviatura AS UnidadMedidaAbreviatura, p.Medida, p.Foto, p.CreatedAt, p.UpdatedAt, p.DeletedAt "
                + "FROM Productos p "
                + "INNER JOIN Categorias c ON p.CategoriaId = c.CategoriaId "
                + "INNER JOIN UnidadesMedida u ON p.UnidadMedidaId = u.UnidadMedidaId "
                + "WHERE p.DeletedAt IS NULL AND (? = '' OR p.Nombre LIKE ? OR p.Descripcion LIKE ?) "
                + "ORDER BY p.Nombre";

        List<ProductoDTO> lista = new ArrayList<ProductoDTO>();
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, filtro);
            ps.setString(2, "%" + filtro + "%");
            ps.setString(3, "%" + filtro + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearProducto(rs));
                }
            }
        }
        return lista;
    }

    public ProductoDTO buscarPorId(int productoId) throws SQLException {
        String sql = "SELECT p.ProductoId, p.Nombre, p.Descripcion, p.CategoriaId, c.Nombre AS CategoriaNombre, "
                + "p.Stock, p.UnidadVentaMinima, p.UnidadMedidaId, u.Nombre AS UnidadMedidaNombre, "
                + "u.Abreviatura AS UnidadMedidaAbreviatura, p.Medida, p.Foto, p.CreatedAt, p.UpdatedAt, p.DeletedAt "
                + "FROM Productos p "
                + "INNER JOIN Categorias c ON p.CategoriaId = c.CategoriaId "
                + "INNER JOIN UnidadesMedida u ON p.UnidadMedidaId = u.UnidadMedidaId "
                + "WHERE p.ProductoId = ? AND p.DeletedAt IS NULL";

        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, productoId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearProducto(rs);
                }
            }
        }
        return null;
    }
    
    
    public ProductoDTO insertar(ProductoDTO producto) throws SQLException {

    String sql = "INSERT INTO Productos "
            + "(Nombre, Descripcion, CategoriaId, Stock, UnidadVentaMinima, "
            + "UnidadMedidaId, Medida, Foto, CreatedAt) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, GETDATE())";

    try (
        Connection cn = ConexionBD.obtenerConexion();
        PreparedStatement ps = cn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)
    ) {

        ps.setString(1, producto.getNombre());
        ps.setString(2, producto.getDescripcion());
        ps.setInt(3, producto.getCategoriaId());
        ps.setInt(4, producto.getStock());
        ps.setInt(5, producto.getUnidadVentaMinima());
        ps.setInt(6, producto.getUnidadMedidaId());
        ps.setBigDecimal(7, producto.getMedida());
        ps.setString(8, producto.getFoto());

        ps.executeUpdate();

        try (ResultSet rs = ps.getGeneratedKeys()) {

            if (rs.next()) {

                producto.setProductoId(rs.getInt(1));

            }

        }

    }

    return producto;

    }
    
    
    public boolean actualizar(ProductoDTO producto) throws SQLException {

    String sql = "UPDATE Productos SET "
            + "Nombre=?, "
            + "Descripcion=?, "
            + "CategoriaId=?, "
            + "Stock=?, "
            + "UnidadVentaMinima=?, "
            + "UnidadMedidaId=?, "
            + "Medida=?, "
            + "Foto=?, "
            + "UpdatedAt=GETDATE() "
            + "WHERE ProductoId=? AND DeletedAt IS NULL";

    try (
        Connection cn = ConexionBD.obtenerConexion();
        PreparedStatement ps = cn.prepareStatement(sql)
    ) {

        ps.setString(1, producto.getNombre());
        ps.setString(2, producto.getDescripcion());
        ps.setInt(3, producto.getCategoriaId());
        ps.setInt(4, producto.getStock());
        ps.setInt(5, producto.getUnidadVentaMinima());
        ps.setInt(6, producto.getUnidadMedidaId());
        ps.setBigDecimal(7, producto.getMedida());
        ps.setString(8, producto.getFoto());
        ps.setInt(9, producto.getProductoId());

        return ps.executeUpdate() > 0;
    }
    }
    
    public boolean eliminar(int productoId) throws SQLException {

    String sql = "UPDATE Productos "
            + "SET DeletedAt = GETDATE() "
            + "WHERE ProductoId=? AND DeletedAt IS NULL";

    try (
        Connection cn = ConexionBD.obtenerConexion();
        PreparedStatement ps = cn.prepareStatement(sql)
    ) {

        ps.setInt(1, productoId);

        return ps.executeUpdate() > 0;
    }
    }

    private ProductoDTO mapearProducto(ResultSet rs) throws SQLException {
        ProductoDTO dto = new ProductoDTO();
        dto.setProductoId(rs.getInt("ProductoId"));
        dto.setNombre(rs.getString("Nombre"));
        dto.setDescripcion(rs.getString("Descripcion"));
        dto.setCategoriaId(rs.getInt("CategoriaId"));
        dto.setCategoriaNombre(rs.getString("CategoriaNombre"));
        dto.setStock(rs.getInt("Stock"));
        dto.setUnidadVentaMinima(rs.getInt("UnidadVentaMinima"));
        dto.setUnidadMedidaId(rs.getInt("UnidadMedidaId"));
        dto.setUnidadMedidaNombre(rs.getString("UnidadMedidaNombre"));
        dto.setUnidadMedidaAbreviatura(rs.getString("UnidadMedidaAbreviatura"));
        dto.setMedida(rs.getBigDecimal("Medida"));
        dto.setFoto(rs.getString("Foto"));
        dto.setCreatedAt(rs.getTimestamp("CreatedAt"));
        dto.setUpdatedAt(rs.getTimestamp("UpdatedAt"));
        dto.setDeletedAt(rs.getTimestamp("DeletedAt"));
        return dto;
    }
}
