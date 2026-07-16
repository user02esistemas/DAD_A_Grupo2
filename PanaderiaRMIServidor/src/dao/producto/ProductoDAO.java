package dao.producto;

import config.ConexionBD;
import dto.common.PageDTO;
import dto.producto.PrecioDTO;
import dto.producto.ProductoDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO base de productos. Los CRUD completos quedan para el responsable del
 * modulo.
 */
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

    public PageDTO listarPaginado(String texto, Integer categoriaId, Boolean stockBajo, String estado,
            int page, int size, String sort, String dir) throws SQLException {
        String filtro = texto == null ? "" : texto.trim();
        int pagina = Math.max(page, 1);
        int tamanio = Math.max(1, Math.min(size, 100));
        int offset = (pagina - 1) * tamanio;
        String where = " WHERE " + estadoCondition(estado) + " "
                + "AND (? = '' OR p.Nombre LIKE ? OR p.Descripcion LIKE ? OR c.Nombre LIKE ?) "
                + "AND (? IS NULL OR p.CategoriaId = ?) "
                + "AND (? = 0 OR ISNULL(p.Stock, 0) <= 5) ";
        String from = " FROM Productos p "
                + "INNER JOIN Categorias c ON p.CategoriaId = c.CategoriaId "
                + "INNER JOIN UnidadesMedida u ON p.UnidadMedidaId = u.UnidadMedidaId ";
        String select = "SELECT p.ProductoId, p.Nombre, p.Descripcion, p.CategoriaId, c.Nombre AS CategoriaNombre, "
                + "p.Stock, p.UnidadVentaMinima, p.UnidadMedidaId, u.Nombre AS UnidadMedidaNombre, "
                + "u.Abreviatura AS UnidadMedidaAbreviatura, p.Medida, p.Foto, p.CreatedAt, p.UpdatedAt, p.DeletedAt ";
        String sql = select + from + where + " ORDER BY " + productoSort(sort) + " " + direction(dir)
                + " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        String countSql = "SELECT COUNT(*)" + from + where;
        List<ProductoDTO> lista = new ArrayList<ProductoDTO>();
        int total;

        try (Connection cn = ConexionBD.obtenerConexion()) {
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                setProductoPagedParams(ps, filtro, categoriaId, stockBajo);
                ps.setInt(8, offset);
                ps.setInt(9, tamanio);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lista.add(mapearProducto(rs));
                    }
                }
            }

            try (PreparedStatement ps = cn.prepareStatement(countSql)) {
                setProductoPagedParams(ps, filtro, categoriaId, stockBajo);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    total = rs.getInt(1);
                }
            }
        }

        return new PageDTO(lista, pagina, tamanio, total);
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
                Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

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
                Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {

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

    public boolean actualizarFoto(int productoId, String foto) throws SQLException {

        String sql = "UPDATE Productos SET Foto = ?, UpdatedAt = GETDATE() "
                + "WHERE ProductoId = ? AND DeletedAt IS NULL";

        try (
                Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, foto);
            ps.setInt(2, productoId);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int productoId) throws SQLException {

        String sql = "UPDATE Productos "
                + "SET DeletedAt = GETDATE() "
                + "WHERE ProductoId=? AND DeletedAt IS NULL";

        try (
                Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {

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

    public boolean activar(int productoId) throws SQLException {

        String sql = "UPDATE Productos SET DeletedAt = NULL, UpdatedAt = GETDATE() "
                + "WHERE ProductoId = ? AND DeletedAt IS NOT NULL";

        try (
                Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, productoId);

            return ps.executeUpdate() > 0;
        }
    }

    private void setProductoPagedParams(PreparedStatement ps, String filtro, Integer categoriaId, Boolean stockBajo)
            throws SQLException {
        String like = "%" + filtro + "%";
        boolean bajo = stockBajo != null && stockBajo.booleanValue();
        ps.setString(1, filtro);
        ps.setString(2, like);
        ps.setString(3, like);
        ps.setString(4, like);
        if (categoriaId == null) {
            ps.setNull(5, java.sql.Types.INTEGER);
            ps.setNull(6, java.sql.Types.INTEGER);
        } else {
            ps.setInt(5, categoriaId);
            ps.setInt(6, categoriaId);
        }
        ps.setInt(7, bajo ? 1 : 0);
    }

    private String productoSort(String sort) {
        if ("productoId".equalsIgnoreCase(sort)) {
            return "p.ProductoId";
        }
        if ("stock".equalsIgnoreCase(sort)) {
            return "p.Stock";
        }
        if ("categoriaNombre".equalsIgnoreCase(sort)) {
            return "c.Nombre";
        }
        if ("updatedAt".equalsIgnoreCase(sort)) {
            return "p.UpdatedAt";
        }
        return "p.ProductoId";
    }

    private String direction(String dir) {
        return "asc".equalsIgnoreCase(dir) ? "ASC" : "DESC";
    }

    private String estadoCondition(String estado) {
        if ("inactivos".equalsIgnoreCase(estado)) {
            return "p.DeletedAt IS NOT NULL";
        }
        if ("todos".equalsIgnoreCase(estado)) {
            return "1 = 1";
        }
        return "p.DeletedAt IS NULL";
    }

    /**
     * Lista productos con sus precios asociados. Hace un LEFT JOIN con Precios
     * y NombrePrecios para obtener todos los precios de cada producto.
     */
    public List<ProductoDTO> listarConPrecios(String texto) throws SQLException {
        String filtro = texto == null ? "" : texto.trim();
        String sql = "SELECT p.ProductoId, p.Nombre, p.Descripcion, p.CategoriaId, c.Nombre AS CategoriaNombre, "
                + "p.Stock, p.UnidadVentaMinima, p.UnidadMedidaId, u.Nombre AS UnidadMedidaNombre, "
                + "u.Abreviatura AS UnidadMedidaAbreviatura, p.Medida, p.Foto, p.CreatedAt, p.UpdatedAt, p.DeletedAt, "
                + "pr.PrecioId, pr.NombreId, np.Nombre AS NombrePrecio, pr.Precio, pr.CreatedAt AS PrecioCreatedAt, pr.UpdatedAt AS PrecioUpdatedAt, pr.DeletedAt AS PrecioDeletedAt "
                + "FROM Productos p "
                + "INNER JOIN Categorias c ON p.CategoriaId = c.CategoriaId "
                + "INNER JOIN UnidadesMedida u ON p.UnidadMedidaId = u.UnidadMedidaId "
                + "LEFT JOIN Precios pr ON p.ProductoId = pr.ProductoId AND pr.DeletedAt IS NULL "
                + "LEFT JOIN NombrePrecios np ON pr.NombreId = np.NombreId "
                + "WHERE p.DeletedAt IS NULL AND (? = '' OR p.Nombre LIKE ? OR p.Descripcion LIKE ?) "
                + "ORDER BY p.Nombre, np.Nombre";

        Map<Integer, ProductoDTO> productoMap = new LinkedHashMap<>();
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, filtro);
            ps.setString(2, "%" + filtro + "%");
            ps.setString(3, "%" + filtro + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int productoId = rs.getInt("ProductoId");
                    ProductoDTO producto = productoMap.get(productoId);
                    if (producto == null) {
                        producto = mapearProducto(rs);
                        producto.setPrecios(new ArrayList<>());
                        productoMap.put(productoId, producto);
                    }
                    // Agregar precio si existe
                    int precioId = rs.getInt("PrecioId");
                    if (!rs.wasNull()) {
                        PrecioDTO precio = new PrecioDTO();
                        precio.setPrecioId(precioId);
                        precio.setProductoId(productoId);
                        precio.setNombreId(rs.getInt("NombreId"));
                        precio.setNombrePrecio(rs.getString("NombrePrecio"));
                        precio.setPrecio(rs.getBigDecimal("Precio"));
                        precio.setCreatedAt(rs.getTimestamp("PrecioCreatedAt"));
                        precio.setUpdatedAt(rs.getTimestamp("PrecioUpdatedAt"));
                        precio.setDeletedAt(rs.getTimestamp("PrecioDeletedAt"));
                        producto.getPrecios().add(precio);
                    }
                }
            }
        }
        return new ArrayList<>(productoMap.values());
    }
}
