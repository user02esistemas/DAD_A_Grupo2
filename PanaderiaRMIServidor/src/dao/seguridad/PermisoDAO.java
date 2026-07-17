package dao.seguridad;

import config.ConexionBD;
import dto.common.PageDTO;
import dto.seguridad.PermisoDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO de permisos efectivos usados por la API REST para autorizacion. */
public class PermisoDAO {

    public List<PermisoDTO> listarPorUsuario(int usuarioId) throws SQLException {
        String sql = "SELECT DISTINCT p.PermisoId, p.Nombre, p.Descripcion, p.CreatedAt, p.UpdatedAt, p.DeletedAt "
                + "FROM Permisos p "
                + "INNER JOIN RolPermiso rp ON p.PermisoId = rp.PermisoId "
                + "INNER JOIN UsuarioRol ur ON rp.RolId = ur.RolId "
                + "WHERE ur.UsuarioId = ? AND p.DeletedAt IS NULL AND rp.DeletedAt IS NULL AND ur.DeletedAt IS NULL "
                + "ORDER BY p.Nombre";
        List<PermisoDTO> lista = new ArrayList<PermisoDTO>();
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PermisoDTO dto = new PermisoDTO();
                    dto.setPermisoId(rs.getInt("PermisoId"));
                    dto.setNombre(rs.getString("Nombre"));
                    dto.setDescripcion(rs.getString("Descripcion"));
                    dto.setCreatedAt(rs.getTimestamp("CreatedAt"));
                    dto.setUpdatedAt(rs.getTimestamp("UpdatedAt"));
                    dto.setDeletedAt(rs.getTimestamp("DeletedAt"));
                    lista.add(dto);
                }
            }
        }
        return lista;
    }

    public List<PermisoDTO> listarPorRol(int rolId) throws SQLException {
        String sql = "SELECT p.PermisoId, p.Nombre, p.Descripcion, p.CreatedAt, p.UpdatedAt, p.DeletedAt "
                + "FROM Permisos p INNER JOIN RolPermiso rp ON p.PermisoId = rp.PermisoId "
                + "WHERE rp.RolId = ? AND p.DeletedAt IS NULL AND rp.DeletedAt IS NULL ORDER BY p.Nombre";
        List<PermisoDTO> lista = new ArrayList<PermisoDTO>();
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, rolId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapearPermiso(rs));
            }
        }
        return lista;
    }

    public PageDTO listarPaginado(String texto, String estado, int page, int size, String sort, String dir)
            throws SQLException {
        String filtro = texto == null ? "" : texto.trim();
        int pagina = Math.max(page, 1);
        int tamanio = Math.max(1, Math.min(size, 100));
        String where = " WHERE " + estadoCondition(estado) + " AND (? = '' OR Nombre LIKE ? OR Descripcion LIKE ?) ";
        String sortColumn = sortColumn(sort);
        String orderBy = sortColumn + " " + direction(dir);
        if (!"PermisoId".equals(sortColumn)) orderBy += ", PermisoId DESC";
        String sql = "SELECT PermisoId, Nombre, Descripcion, CreatedAt, UpdatedAt, DeletedAt FROM Permisos" + where
                + " ORDER BY " + orderBy + " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        String countSql = "SELECT COUNT(*) FROM Permisos" + where;
        List<PermisoDTO> lista = new ArrayList<PermisoDTO>();
        int total;
        try (Connection cn = ConexionBD.obtenerConexion()) {
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                setTextoParams(ps, filtro);
                ps.setInt(4, (pagina - 1) * tamanio);
                ps.setInt(5, tamanio);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) lista.add(mapearPermiso(rs));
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

    private void setTextoParams(PreparedStatement ps, String filtro) throws SQLException {
        String like = "%" + filtro + "%";
        ps.setString(1, filtro);
        ps.setString(2, like);
        ps.setString(3, like);
    }

    private String estadoCondition(String estado) {
        if ("inactivos".equalsIgnoreCase(estado)) return "DeletedAt IS NOT NULL";
        if ("todos".equalsIgnoreCase(estado)) return "1 = 1";
        return "DeletedAt IS NULL";
    }

    private String sortColumn(String sort) {
        if ("nombre".equalsIgnoreCase(sort)) return "Nombre";
        if ("descripcion".equalsIgnoreCase(sort)) return "Descripcion";
        if ("updatedAt".equalsIgnoreCase(sort)) return "UpdatedAt";
        return "PermisoId";
    }

    private String direction(String dir) {
        return "asc".equalsIgnoreCase(dir) ? "ASC" : "DESC";
    }

    private PermisoDTO mapearPermiso(ResultSet rs) throws SQLException {
        PermisoDTO dto = new PermisoDTO();
        dto.setPermisoId(rs.getInt("PermisoId"));
        dto.setNombre(rs.getString("Nombre"));
        dto.setDescripcion(rs.getString("Descripcion"));
        dto.setCreatedAt(rs.getTimestamp("CreatedAt"));
        dto.setUpdatedAt(rs.getTimestamp("UpdatedAt"));
        dto.setDeletedAt(rs.getTimestamp("DeletedAt"));
        return dto;
    }
}
