package dao.seguridad;

import config.ConexionBD;
import dto.common.PageDTO;
import dto.seguridad.PermisoDTO;
import dto.seguridad.RolDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Acceso transaccional a roles y sus permisos. */
public class RolDAO {

    public List<RolDTO> listar() throws SQLException {
        String sql = "SELECT RolId, Nombre, Descripcion, CreatedAt, UpdatedAt, DeletedAt "
                + "FROM Roles WHERE DeletedAt IS NULL ORDER BY Nombre";
        List<RolDTO> lista = new ArrayList<RolDTO>();
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapearRol(rs));
        }
        return lista;
    }

    public PageDTO listarPaginado(String texto, String estado, int page, int size, String sort, String dir)
            throws SQLException {
        String filtro = texto == null ? "" : texto.trim();
        int pagina = Math.max(page, 1);
        int tamanio = Math.max(1, Math.min(size, 100));
        String where = " WHERE " + estadoCondition(estado) + " AND (? = '' OR Nombre LIKE ? OR Descripcion LIKE ?) ";
        String orderBy = sortColumn(sort) + " " + direction(dir);
        if (!"RolId".equals(sortColumn(sort))) orderBy += ", RolId DESC";
        String sql = "SELECT RolId, Nombre, Descripcion, CreatedAt, UpdatedAt, DeletedAt FROM Roles" + where
                + " ORDER BY " + orderBy + " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        String countSql = "SELECT COUNT(*) FROM Roles" + where;
        List<RolDTO> lista = new ArrayList<RolDTO>();
        int total;
        try (Connection cn = ConexionBD.obtenerConexion()) {
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                setTextoParams(ps, filtro);
                ps.setInt(4, (pagina - 1) * tamanio);
                ps.setInt(5, tamanio);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) lista.add(mapearRol(rs));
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

    public RolDTO buscarPorId(int rolId) throws SQLException {
        String sql = "SELECT RolId, Nombre, Descripcion, CreatedAt, UpdatedAt, DeletedAt FROM Roles WHERE RolId = ?";
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, rolId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearRol(rs) : null;
            }
        }
    }

    public RolDTO registrar(RolDTO rol) throws SQLException {
        validarRol(rol);
        try (Connection cn = ConexionBD.obtenerConexion()) {
            cn.setAutoCommit(false);
            try {
                validarNombreDisponible(cn, rol.getNombre(), null);
                validarPermisosActivos(cn, rol.getPermisos());
                int rolId;
                try (PreparedStatement ps = cn.prepareStatement("INSERT INTO Roles (Nombre, Descripcion, CreatedAt, UpdatedAt) "
                        + "VALUES (?, ?, GETDATE(), GETDATE())", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, rol.getNombre().trim());
                    ps.setString(2, nullIfBlank(rol.getDescripcion()));
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) throw new SQLException("No se pudo obtener el identificador del rol.");
                        rolId = rs.getInt(1);
                    }
                }
                reemplazarPermisos(cn, rolId, rol.getPermisos());
                cn.commit();
                return buscarPorId(rolId);
            } catch (SQLException | RuntimeException ex) {
                cn.rollback();
                throw ex;
            } finally {
                cn.setAutoCommit(true);
            }
        }
    }

    public RolDTO actualizar(RolDTO rol) throws SQLException {
        validarRol(rol);
        try (Connection cn = ConexionBD.obtenerConexion()) {
            cn.setAutoCommit(false);
            try {
                if (!existeActivo(cn, rol.getRolId())) {
                    cn.rollback();
                    return null;
                }
                validarNombreDisponible(cn, rol.getNombre(), Integer.valueOf(rol.getRolId()));
                validarPermisosActivos(cn, rol.getPermisos());
                try (PreparedStatement ps = cn.prepareStatement("UPDATE Roles SET Nombre = ?, Descripcion = ?, UpdatedAt = GETDATE() "
                        + "WHERE RolId = ? AND DeletedAt IS NULL")) {
                    ps.setString(1, rol.getNombre().trim());
                    ps.setString(2, nullIfBlank(rol.getDescripcion()));
                    ps.setInt(3, rol.getRolId());
                    ps.executeUpdate();
                }
                reemplazarPermisos(cn, rol.getRolId(), rol.getPermisos());
                cn.commit();
                return buscarPorId(rol.getRolId());
            } catch (SQLException | RuntimeException ex) {
                cn.rollback();
                throw ex;
            } finally {
                cn.setAutoCommit(true);
            }
        }
    }

    public boolean desactivar(int rolId) throws SQLException {
        String sql = "UPDATE Roles SET DeletedAt = GETDATE(), UpdatedAt = GETDATE() WHERE RolId = ? AND DeletedAt IS NULL";
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, rolId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean activar(int rolId) throws SQLException {
        String sql = "UPDATE Roles SET DeletedAt = NULL, UpdatedAt = GETDATE() WHERE RolId = ? AND DeletedAt IS NOT NULL";
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, rolId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<RolDTO> listarPorUsuario(int usuarioId) throws SQLException {
        String sql = "SELECT r.RolId, r.Nombre, r.Descripcion, r.CreatedAt, r.UpdatedAt, r.DeletedAt "
                + "FROM Roles r INNER JOIN UsuarioRol ur ON r.RolId = ur.RolId "
                + "WHERE ur.UsuarioId = ? AND r.DeletedAt IS NULL AND ur.DeletedAt IS NULL ORDER BY r.Nombre";
        List<RolDTO> lista = new ArrayList<RolDTO>();
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapearRol(rs));
            }
        }
        return lista;
    }

    private void validarRol(RolDTO rol) {
        if (rol == null || isBlank(rol.getNombre())) throw new IllegalArgumentException("El nombre del rol es obligatorio.");
        if (rol.getNombre().trim().length() > 50) throw new IllegalArgumentException("El nombre del rol no puede superar 50 caracteres.");
        if (rol.getPermisos() == null) throw new IllegalArgumentException("Debe enviar la asignación completa de permisos.");
    }

    private void validarNombreDisponible(Connection cn, String nombre, Integer excluirRolId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Roles WHERE Nombre = ?" + (excluirRolId == null ? "" : " AND RolId <> ?");
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nombre.trim());
            if (excluirRolId != null) ps.setInt(2, excluirRolId.intValue());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                if (rs.getInt(1) > 0) throw new IllegalArgumentException("El nombre del rol ya está registrado.");
            }
        }
    }

    private boolean existeActivo(Connection cn, int rolId) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("SELECT COUNT(*) FROM Roles WHERE RolId = ? AND DeletedAt IS NULL")) {
            ps.setInt(1, rolId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    private void validarPermisosActivos(Connection cn, List<PermisoDTO> permisos) throws SQLException {
        Set<Integer> ids = idsPermisos(permisos);
        if (ids.isEmpty()) return;
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM Permisos WHERE DeletedAt IS NULL AND PermisoId IN (");
        appendPlaceholders(sql, ids.size());
        sql.append(')');
        try (PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            int index = 1;
            for (Integer id : ids) ps.setInt(index++, id.intValue());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                if (rs.getInt(1) != ids.size()) throw new IllegalArgumentException("Uno o más permisos no están disponibles.");
            }
        }
    }

    private void reemplazarPermisos(Connection cn, int rolId, List<PermisoDTO> permisos) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("UPDATE RolPermiso SET DeletedAt = GETDATE(), UpdatedAt = GETDATE() "
                + "WHERE RolId = ? AND DeletedAt IS NULL")) {
            ps.setInt(1, rolId);
            ps.executeUpdate();
        }
        for (Integer permisoId : idsPermisos(permisos)) {
            try (PreparedStatement ps = cn.prepareStatement("UPDATE RolPermiso SET DeletedAt = NULL, UpdatedAt = GETDATE() "
                    + "WHERE RolId = ? AND PermisoId = ? AND DeletedAt IS NOT NULL")) {
                ps.setInt(1, rolId);
                ps.setInt(2, permisoId.intValue());
                if (ps.executeUpdate() > 0) continue;
            }
            try (PreparedStatement ps = cn.prepareStatement("INSERT INTO RolPermiso (RolId, PermisoId, CreatedAt, UpdatedAt) "
                    + "VALUES (?, ?, GETDATE(), GETDATE())")) {
                ps.setInt(1, rolId);
                ps.setInt(2, permisoId.intValue());
                ps.executeUpdate();
            }
        }
    }

    private Set<Integer> idsPermisos(List<PermisoDTO> permisos) {
        Set<Integer> ids = new LinkedHashSet<Integer>();
        if (permisos == null) return ids;
        for (PermisoDTO permiso : permisos) {
            if (permiso == null || permiso.getPermisoId() <= 0) throw new IllegalArgumentException("Los permisos asignados no son válidos.");
            ids.add(Integer.valueOf(permiso.getPermisoId()));
        }
        return ids;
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
        return "RolId";
    }

    private String direction(String dir) {
        return "asc".equalsIgnoreCase(dir) ? "ASC" : "DESC";
    }

    private void appendPlaceholders(StringBuilder sql, int count) {
        for (int i = 0; i < count; i++) {
            if (i > 0) sql.append(',');
            sql.append('?');
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().length() == 0;
    }

    private String nullIfBlank(String value) {
        return isBlank(value) ? null : value.trim();
    }

    private RolDTO mapearRol(ResultSet rs) throws SQLException {
        RolDTO dto = new RolDTO();
        dto.setRolId(rs.getInt("RolId"));
        dto.setNombre(rs.getString("Nombre"));
        dto.setDescripcion(rs.getString("Descripcion"));
        dto.setCreatedAt(rs.getTimestamp("CreatedAt"));
        dto.setUpdatedAt(rs.getTimestamp("UpdatedAt"));
        dto.setDeletedAt(rs.getTimestamp("DeletedAt"));
        return dto;
    }
}
