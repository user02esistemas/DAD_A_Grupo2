package dao.catalogo;

import config.ConexionBD;
import dto.common.PageDTO;
import dto.catalogo.CargoDTO;
import dto.catalogo.CategoriaDTO;
import dto.catalogo.ComprobanteDTO;
import dto.catalogo.MetodoPagoDTO;
import dto.catalogo.NombrePrecioDTO;
import dto.catalogo.TipoDocumentoDTO;
import dto.catalogo.UnidadMedidaDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.sql.Statement;

/** DAO de consultas de catalogos comunes usados por varios modulos. */
public class CatalogoDAO {

    public List<CategoriaDTO> listarCategorias() throws SQLException {
        String sql = "SELECT CategoriaId, Nombre, Descripcion, CreatedAt, UpdatedAt, DeletedAt "
                + "FROM Categorias WHERE DeletedAt IS NULL ORDER BY Nombre";
        List<CategoriaDTO> lista = new ArrayList<CategoriaDTO>();
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                CategoriaDTO dto = new CategoriaDTO();
                dto.setCategoriaId(rs.getInt("CategoriaId"));
                dto.setNombre(rs.getString("Nombre"));
                dto.setDescripcion(rs.getString("Descripcion"));
                dto.setCreatedAt(rs.getTimestamp("CreatedAt"));
                dto.setUpdatedAt(rs.getTimestamp("UpdatedAt"));
                dto.setDeletedAt(rs.getTimestamp("DeletedAt"));
                lista.add(dto);
            }
        }
        return lista;
    }

    public PageDTO listarCategoriasPaginado(String texto, String estado, int page, int size, String sort, String dir) throws SQLException {
        String filtro = texto == null ? "" : texto.trim();
        int pagina = Math.max(page, 1);
        int tamanio = Math.max(1, Math.min(size, 100));
        int offset = (pagina - 1) * tamanio;
        String where = " FROM Categorias WHERE " + categoriaEstadoCondition(estado) + " "
                + "AND (? = '' OR Nombre LIKE ? OR Descripcion LIKE ?) ";
        String sql = "SELECT CategoriaId, Nombre, Descripcion, CreatedAt, UpdatedAt, DeletedAt "
                + where + " ORDER BY " + categoriaSort(sort) + " " + direction(dir)
                + " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        String countSql = "SELECT COUNT(*)" + where;
        List<CategoriaDTO> lista = new ArrayList<CategoriaDTO>();
        int total;

        try (Connection cn = ConexionBD.obtenerConexion()) {
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                setTextoParams(ps, filtro);
                ps.setInt(4, offset);
                ps.setInt(5, tamanio);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        CategoriaDTO dto = new CategoriaDTO();
                        dto.setCategoriaId(rs.getInt("CategoriaId"));
                        dto.setNombre(rs.getString("Nombre"));
                        dto.setDescripcion(rs.getString("Descripcion"));
                        dto.setCreatedAt(rs.getTimestamp("CreatedAt"));
                        dto.setUpdatedAt(rs.getTimestamp("UpdatedAt"));
                        dto.setDeletedAt(rs.getTimestamp("DeletedAt"));
                        lista.add(dto);
                    }
                }
            }

            try (PreparedStatement ps = cn.prepareStatement(countSql)) {
                setTextoParams(ps, filtro);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    total = rs.getInt(1);
                }
            }
        }

        return new PageDTO(lista, pagina, tamanio, total);
    }
    
    public CategoriaDTO buscarCategoriaPorId(Integer categoriaId) throws SQLException {

        String sql = "SELECT CategoriaId, Nombre, Descripcion, CreatedAt, UpdatedAt, DeletedAt "
                + "FROM Categorias "
                + "WHERE CategoriaId = ? "
                + "AND DeletedAt IS NULL";

        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, categoriaId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    CategoriaDTO dto = new CategoriaDTO();

                    dto.setCategoriaId(
                            rs.getInt("CategoriaId"));

                    dto.setNombre(
                            rs.getString("Nombre"));

                    dto.setDescripcion(
                            rs.getString("Descripcion"));

                    dto.setCreatedAt(
                            rs.getTimestamp("CreatedAt"));

                    dto.setUpdatedAt(
                            rs.getTimestamp("UpdatedAt"));

                    dto.setDeletedAt(
                            rs.getTimestamp("DeletedAt"));

                    return dto;
                }
            }
        }

        return null;
    }
    
    public CategoriaDTO registrarCategoria(CategoriaDTO categoria) throws SQLException {
        String sql = "INSERT INTO Categorias (Nombre, Descripcion, CreatedAt) "
                + "VALUES (?, ?, GETDATE())";

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, categoria.getNombre());
            ps.setString(2, categoria.getDescripcion());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    categoria.setCategoriaId(rs.getInt(1));
                }
            }

            return categoria;
        }
    }
    
    public CategoriaDTO actualizarCategoria(CategoriaDTO categoria) throws SQLException {
        String sql = "UPDATE Categorias "
                + "SET Nombre = ?, "
                + "Descripcion = ?, "
                + "UpdatedAt = GETDATE() "
                + "WHERE CategoriaId = ? "
                + "AND DeletedAt IS NULL";

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, categoria.getNombre());
            ps.setString(2, categoria.getDescripcion());
            ps.setInt(3, categoria.getCategoriaId());

            int filas = ps.executeUpdate();

            if (filas == 0) {
                return null;
            }

            return categoria;
        }
    }
    
    public boolean eliminarCategoria(Integer categoriaId) throws SQLException {

        String sql = "UPDATE Categorias "
                + "SET DeletedAt = GETDATE() "
                + "WHERE CategoriaId = ? "
                + "AND DeletedAt IS NULL";

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, categoriaId);

            return ps.executeUpdate() > 0;
        }
    }

    public List<UnidadMedidaDTO> listarUnidadesMedida() throws SQLException {
        String sql = "SELECT UnidadMedidaId, Nombre, Abreviatura, CreatedAt, UpdatedAt, DeletedAt "
                + "FROM UnidadesMedida WHERE DeletedAt IS NULL ORDER BY Nombre";
        List<UnidadMedidaDTO> lista = new ArrayList<UnidadMedidaDTO>();
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                UnidadMedidaDTO dto = new UnidadMedidaDTO();
                dto.setUnidadMedidaId(rs.getInt("UnidadMedidaId"));
                dto.setNombre(rs.getString("Nombre"));
                dto.setAbreviatura(rs.getString("Abreviatura"));
                dto.setCreatedAt(rs.getTimestamp("CreatedAt"));
                dto.setUpdatedAt(rs.getTimestamp("UpdatedAt"));
                dto.setDeletedAt(rs.getTimestamp("DeletedAt"));
                lista.add(dto);
            }
        }
        return lista;
    }

    public boolean activarCategoria(Integer categoriaId) throws SQLException {

        String sql = "UPDATE Categorias SET DeletedAt = NULL, UpdatedAt = GETDATE() "
                + "WHERE CategoriaId = ? AND DeletedAt IS NOT NULL";

        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, categoriaId);

            return ps.executeUpdate() > 0;
        }
    }

    public PageDTO listarUnidadesMedidaPaginado(String texto, String estado, int page, int size, String sort, String dir)
            throws SQLException {
        String filtro = texto == null ? "" : texto.trim();
        int pagina = Math.max(page, 1);
        int tamanio = Math.max(1, Math.min(size, 100));
        int offset = (pagina - 1) * tamanio;
        String where = " FROM UnidadesMedida WHERE " + unidadEstadoCondition(estado) + " "
                + "AND (? = '' OR Nombre LIKE ? OR Abreviatura LIKE ?) ";
        String sql = "SELECT UnidadMedidaId, Nombre, Abreviatura, CreatedAt, UpdatedAt, DeletedAt "
                + where + " ORDER BY " + unidadSort(sort) + " " + direction(dir)
                + " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        String countSql = "SELECT COUNT(*)" + where;
        List<UnidadMedidaDTO> lista = new ArrayList<UnidadMedidaDTO>();
        int total;

        try (Connection cn = ConexionBD.obtenerConexion()) {
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                setTextoParams(ps, filtro);
                ps.setInt(4, offset);
                ps.setInt(5, tamanio);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        UnidadMedidaDTO dto = new UnidadMedidaDTO();
                        dto.setUnidadMedidaId(rs.getInt("UnidadMedidaId"));
                        dto.setNombre(rs.getString("Nombre"));
                        dto.setAbreviatura(rs.getString("Abreviatura"));
                        dto.setCreatedAt(rs.getTimestamp("CreatedAt"));
                        dto.setUpdatedAt(rs.getTimestamp("UpdatedAt"));
                        dto.setDeletedAt(rs.getTimestamp("DeletedAt"));
                        lista.add(dto);
                    }
                }
            }

            try (PreparedStatement ps = cn.prepareStatement(countSql)) {
                setTextoParams(ps, filtro);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    total = rs.getInt(1);
                }
            }
        }

        return new PageDTO(lista, pagina, tamanio, total);
    }

    public boolean eliminarUnidadMedida(Integer unidadMedidaId) throws SQLException {
        String sql = "UPDATE UnidadesMedida SET DeletedAt = GETDATE(), UpdatedAt = GETDATE() "
                + "WHERE UnidadMedidaId = ? AND DeletedAt IS NULL";

        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, unidadMedidaId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean activarUnidadMedida(Integer unidadMedidaId) throws SQLException {
        String sql = "UPDATE UnidadesMedida SET DeletedAt = NULL, UpdatedAt = GETDATE() "
                + "WHERE UnidadMedidaId = ? AND DeletedAt IS NOT NULL";

        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, unidadMedidaId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<MetodoPagoDTO> listarMetodosPago() throws SQLException {
        String sql = "SELECT MetodoPagoId, Nombre, AfectaCaja, CreatedAt, UpdatedAt, DeletedAt "
                + "FROM MetodosPago WHERE DeletedAt IS NULL ORDER BY Nombre";
        List<MetodoPagoDTO> lista = new ArrayList<MetodoPagoDTO>();
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                MetodoPagoDTO dto = new MetodoPagoDTO();
                dto.setMetodoPagoId(rs.getInt("MetodoPagoId"));
                dto.setNombre(rs.getString("Nombre"));
                dto.setAfectaCaja(rs.getBoolean("AfectaCaja"));
                dto.setCreatedAt(rs.getTimestamp("CreatedAt"));
                dto.setUpdatedAt(rs.getTimestamp("UpdatedAt"));
                dto.setDeletedAt(rs.getTimestamp("DeletedAt"));
                lista.add(dto);
            }
        }
        return lista;
    }

    public List<ComprobanteDTO> listarComprobantes() throws SQLException {
        String sql = "SELECT ComprobanteId, Nombre, CreatedAt, UpdatedAt, DeletedAt "
                + "FROM Comprobantes WHERE DeletedAt IS NULL ORDER BY Nombre";
        List<ComprobanteDTO> lista = new ArrayList<ComprobanteDTO>();
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ComprobanteDTO dto = new ComprobanteDTO();
                dto.setComprobanteId(rs.getInt("ComprobanteId"));
                dto.setNombre(rs.getString("Nombre"));
                dto.setCreatedAt(rs.getTimestamp("CreatedAt"));
                dto.setUpdatedAt(rs.getTimestamp("UpdatedAt"));
                dto.setDeletedAt(rs.getTimestamp("DeletedAt"));
                lista.add(dto);
            }
        }
        return lista;
    }

    public List<TipoDocumentoDTO> listarTiposDocumento() throws SQLException {
        String sql = "SELECT TipoDocumentoId, Nombre, Longitud, CreatedAt, UpdatedAt, DeletedAt "
                + "FROM TipoDocumentos WHERE DeletedAt IS NULL ORDER BY Nombre";
        List<TipoDocumentoDTO> lista = new ArrayList<TipoDocumentoDTO>();
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                TipoDocumentoDTO dto = new TipoDocumentoDTO();
                dto.setTipoDocumentoId(rs.getInt("TipoDocumentoId"));
                dto.setNombre(rs.getString("Nombre"));
                dto.setLongitud(rs.getInt("Longitud"));
                dto.setCreatedAt(rs.getTimestamp("CreatedAt"));
                dto.setUpdatedAt(rs.getTimestamp("UpdatedAt"));
                dto.setDeletedAt(rs.getTimestamp("DeletedAt"));
                lista.add(dto);
            }
        }
        return lista;
    }

    public List<CargoDTO> listarCargos() throws SQLException {
        String sql = "SELECT CargoId, Nombre, CreatedAt, UpdatedAt, DeletedAt "
                + "FROM Cargos WHERE DeletedAt IS NULL ORDER BY Nombre";
        List<CargoDTO> lista = new ArrayList<CargoDTO>();
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                CargoDTO dto = new CargoDTO();
                dto.setCargoId(rs.getInt("CargoId"));
                dto.setNombre(rs.getString("Nombre"));
                dto.setCreatedAt(rs.getTimestamp("CreatedAt"));
                dto.setUpdatedAt(rs.getTimestamp("UpdatedAt"));
                dto.setDeletedAt(rs.getTimestamp("DeletedAt"));
                lista.add(dto);
            }
        }
        return lista;
    }

    public List<NombrePrecioDTO> listarNombresPrecio() throws SQLException {
        String sql = "SELECT NombreId, Nombre FROM NombrePrecios ORDER BY Nombre";
        List<NombrePrecioDTO> lista = new ArrayList<NombrePrecioDTO>();
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                NombrePrecioDTO dto = new NombrePrecioDTO();
                dto.setNombreId(rs.getInt("NombreId"));
                dto.setNombre(rs.getString("Nombre"));
                lista.add(dto);
            }
        }
        return lista;
    }

    private void setTextoParams(PreparedStatement ps, String filtro) throws SQLException {
        String like = "%" + filtro + "%";
        ps.setString(1, filtro);
        ps.setString(2, like);
        ps.setString(3, like);
    }

    private String categoriaSort(String sort) {
        if ("categoriaId".equalsIgnoreCase(sort)) {
            return "CategoriaId";
        }
        if ("updatedAt".equalsIgnoreCase(sort)) {
            return "UpdatedAt";
        }
        return "CategoriaId";
    }

    private String unidadSort(String sort) {
        if ("unidadMedidaId".equalsIgnoreCase(sort)) {
            return "UnidadMedidaId";
        }
        if ("abreviatura".equalsIgnoreCase(sort)) {
            return "Abreviatura";
        }
        return "UnidadMedidaId";
    }

    private String direction(String dir) {
        return "asc".equalsIgnoreCase(dir) ? "ASC" : "DESC";
    }

    private String categoriaEstadoCondition(String estado) {
        if ("inactivos".equalsIgnoreCase(estado)) {
            return "DeletedAt IS NOT NULL";
        }
        if ("todos".equalsIgnoreCase(estado)) {
            return "1 = 1";
        }
        return "DeletedAt IS NULL";
    }

    private String unidadEstadoCondition(String estado) {
        if ("inactivos".equalsIgnoreCase(estado)) {
            return "DeletedAt IS NOT NULL";
        }
        if ("todos".equalsIgnoreCase(estado)) {
            return "1 = 1";
        }
        return "DeletedAt IS NULL";
    }
}
