package dao.seguridad;

import config.ConexionBD;
import dto.common.PageDTO;
import dto.persona.PersonaDTO;
import dto.seguridad.RolDTO;
import dto.seguridad.UsuarioDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Acceso transaccional a usuarios, sus roles y personas elegibles. */
public class UsuarioDAO {

    public UsuarioDTO buscarPorNombreUsuario(String nombreUsuario) throws SQLException {
        String sql = selectBase() + " WHERE u.NombreUsuario = ? AND u.DeletedAt IS NULL";
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nombreUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearUsuario(rs) : null;
            }
        }
    }

    public UsuarioDTO buscarPorId(int usuarioId) throws SQLException {
        String sql = selectBase() + " WHERE u.UsuarioId = ?";
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearUsuario(rs) : null;
            }
        }
    }

    public List<UsuarioDTO> listar(String texto) throws SQLException {
        String filtro = texto == null ? "" : texto.trim();
        String sql = selectBase() + " WHERE u.DeletedAt IS NULL " + textoWhere() + " ORDER BY u.NombreUsuario";
        List<UsuarioDTO> lista = new ArrayList<UsuarioDTO>();
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            setTextoParams(ps, filtro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapearUsuario(rs));
            }
        }
        return lista;
    }

    public PageDTO listarPaginado(String texto, String estado, int page, int size, String sort, String dir)
            throws SQLException {
        String filtro = texto == null ? "" : texto.trim();
        int pagina = Math.max(page, 1);
        int tamanio = Math.max(1, Math.min(size, 100));
        String where = " WHERE " + estadoCondition(estado) + textoWhere();
        String orderBy = sortColumn(sort) + " " + direction(dir);
        if (!"u.UsuarioId".equals(sortColumn(sort))) orderBy += ", u.UsuarioId DESC";
        String sql = selectBase() + where + " ORDER BY " + orderBy + " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        String countSql = "SELECT COUNT(*) " + fromBase() + where;
        List<UsuarioDTO> lista = new ArrayList<UsuarioDTO>();
        int total;
        try (Connection cn = ConexionBD.obtenerConexion()) {
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                setTextoParams(ps, filtro);
                ps.setInt(5, (pagina - 1) * tamanio);
                ps.setInt(6, tamanio);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) lista.add(mapearUsuario(rs));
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

    public UsuarioDTO registrar(UsuarioDTO usuario) throws SQLException {
        validarUsuario(usuario, true);
        try (Connection cn = ConexionBD.obtenerConexion()) {
            cn.setAutoCommit(false);
            try {
                validarPersonaDisponible(cn, usuario.getPersonaId());
                validarNombreDisponible(cn, usuario.getNombreUsuario(), null);
                validarRolesActivos(cn, usuario.getRoles());
                String sql = "INSERT INTO Usuarios (PersonaId, NombreUsuario, PasswordHash, Foto, CreatedAt, UpdatedAt) "
                        + "VALUES (?, ?, ?, ?, GETDATE(), GETDATE())";
                int usuarioId;
                try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, usuario.getPersonaId());
                    ps.setString(2, usuario.getNombreUsuario().trim());
                    ps.setString(3, usuario.getPasswordHash());
                    ps.setString(4, nullIfBlank(usuario.getFoto()));
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) throw new SQLException("No se pudo obtener el identificador del usuario.");
                        usuarioId = rs.getInt(1);
                    }
                }
                reemplazarRoles(cn, usuarioId, usuario.getRoles());
                cn.commit();
                return buscarPorId(usuarioId);
            } catch (SQLException | RuntimeException ex) {
                cn.rollback();
                throw ex;
            } finally {
                cn.setAutoCommit(true);
            }
        }
    }

    public UsuarioDTO actualizar(UsuarioDTO usuario) throws SQLException {
        validarUsuario(usuario, false);
        try (Connection cn = ConexionBD.obtenerConexion()) {
            cn.setAutoCommit(false);
            try {
                if (!existeActivo(cn, usuario.getUsuarioId())) {
                    cn.rollback();
                    return null;
                }
                validarNombreDisponible(cn, usuario.getNombreUsuario(), Integer.valueOf(usuario.getUsuarioId()));
                validarRolesActivos(cn, usuario.getRoles());
                String sql = "UPDATE Usuarios SET NombreUsuario = ?, Foto = ?, UpdatedAt = GETDATE()"
                        + (isBlank(usuario.getPasswordHash()) ? "" : ", PasswordHash = ?")
                        + " WHERE UsuarioId = ? AND DeletedAt IS NULL";
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setString(1, usuario.getNombreUsuario().trim());
                    ps.setString(2, nullIfBlank(usuario.getFoto()));
                    int index = 3;
                    if (!isBlank(usuario.getPasswordHash())) ps.setString(index++, usuario.getPasswordHash());
                    ps.setInt(index, usuario.getUsuarioId());
                    ps.executeUpdate();
                }
                reemplazarRoles(cn, usuario.getUsuarioId(), usuario.getRoles());
                cn.commit();
                return buscarPorId(usuario.getUsuarioId());
            } catch (SQLException | RuntimeException ex) {
                cn.rollback();
                throw ex;
            } finally {
                cn.setAutoCommit(true);
            }
        }
    }

    public boolean desactivar(int usuarioId) throws SQLException {
        String sql = "UPDATE Usuarios SET DeletedAt = GETDATE(), UpdatedAt = GETDATE() "
                + "WHERE UsuarioId = ? AND DeletedAt IS NULL";
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean activar(int usuarioId) throws SQLException {
        String sql = "UPDATE u SET u.DeletedAt = NULL, u.UpdatedAt = GETDATE() FROM Usuarios u "
                + "INNER JOIN Personas p ON p.PersonaId = u.PersonaId "
                + "WHERE u.UsuarioId = ? AND u.DeletedAt IS NOT NULL AND p.DeletedAt IS NULL";
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            return ps.executeUpdate() > 0;
        }
    }

    public PageDTO listarPersonasDisponibles(String tipo, String texto, int page, int size, String sort, String dir)
            throws SQLException {
        String filtro = texto == null ? "" : texto.trim();
        int pagina = Math.max(page, 1);
        int tamanio = Math.max(1, Math.min(size, 100));
        String where = " WHERE p.DeletedAt IS NULL AND NOT EXISTS (SELECT 1 FROM Usuarios u WHERE u.PersonaId = p.PersonaId) "
                + tipoCondition(tipo) + " AND (? = '' OR p.Nombre LIKE ? OR p.Apellido LIKE ? OR p.NumeroDocumento LIKE ?) ";
        String orderBy = personaSort(sort) + " " + direction(dir);
        if (!"p.PersonaId".equals(personaSort(sort))) orderBy += ", p.PersonaId DESC";
        String from = " FROM Personas p INNER JOIN TipoDocumentos td ON td.TipoDocumentoId = p.TipoDocumentoId ";
        String select = "SELECT p.PersonaId, p.Nombre, p.Apellido, p.TipoDocumentoId, td.Nombre AS TipoDocumentoNombre, "
                + "p.NumeroDocumento, p.Email, p.FechaNacimiento, p.Telefono, p.Direccion, "
                + "p.CreatedAt, p.UpdatedAt, p.DeletedAt ";
        String sql = select + from + where + " ORDER BY " + orderBy + " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        String countSql = "SELECT COUNT(*)" + from + where;
        List<PersonaDTO> lista = new ArrayList<PersonaDTO>();
        int total;
        try (Connection cn = ConexionBD.obtenerConexion()) {
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                setPersonaTextoParams(ps, filtro);
                ps.setInt(5, (pagina - 1) * tamanio);
                ps.setInt(6, tamanio);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) lista.add(mapearPersona(rs));
                }
            }
            try (PreparedStatement ps = cn.prepareStatement(countSql)) {
                setPersonaTextoParams(ps, filtro);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    total = rs.getInt(1);
                }
            }
        }
        return new PageDTO(lista, pagina, tamanio, total);
    }

    private String selectBase() {
        return "SELECT u.UsuarioId, u.PersonaId, u.NombreUsuario, u.PasswordHash, u.Foto, u.IntentosFallidos, "
                + "u.BloqueoHasta, u.CreatedAt, u.UpdatedAt, u.DeletedAt, p.Nombre, p.Apellido, "
                + "p.TipoDocumentoId, td.Nombre AS TipoDocumentoNombre, p.NumeroDocumento, p.Email, "
                + "p.FechaNacimiento, p.Telefono, p.Direccion " + fromBase();
    }

    private String fromBase() {
        return "FROM Usuarios u INNER JOIN Personas p ON u.PersonaId = p.PersonaId "
                + "INNER JOIN TipoDocumentos td ON p.TipoDocumentoId = td.TipoDocumentoId ";
    }

    private String textoWhere() {
        return " AND (? = '' OR u.NombreUsuario LIKE ? OR p.Nombre LIKE ? OR p.Apellido LIKE ?) ";
    }

    private void setTextoParams(PreparedStatement ps, String filtro) throws SQLException {
        String like = "%" + filtro + "%";
        ps.setString(1, filtro);
        ps.setString(2, like);
        ps.setString(3, like);
        ps.setString(4, like);
    }

    private void setPersonaTextoParams(PreparedStatement ps, String filtro) throws SQLException {
        String like = "%" + filtro + "%";
        ps.setString(1, filtro);
        ps.setString(2, like);
        ps.setString(3, like);
        ps.setString(4, like);
    }

    private void validarUsuario(UsuarioDTO usuario, boolean passwordObligatorio) {
        if (usuario == null || isBlank(usuario.getNombreUsuario())) {
            throw new IllegalArgumentException("El nombre de usuario es obligatorio.");
        }
        if (passwordObligatorio && usuario.getPersonaId() <= 0) {
            throw new IllegalArgumentException("La persona es obligatoria.");
        }
        if (usuario.getNombreUsuario().trim().length() > 50) {
            throw new IllegalArgumentException("El nombre de usuario no puede superar 50 caracteres.");
        }
        if (passwordObligatorio && isBlank(usuario.getPasswordHash())) {
            throw new IllegalArgumentException("La contraseña es obligatoria al crear el usuario.");
        }
        if (usuario.getRoles() == null) {
            throw new IllegalArgumentException("Debe enviar la asignación completa de roles.");
        }
    }

    private void validarPersonaDisponible(Connection cn, int personaId) throws SQLException {
        String sql = "SELECT (SELECT COUNT(*) FROM Personas WHERE PersonaId = ? AND DeletedAt IS NULL), "
                + "(SELECT COUNT(*) FROM Usuarios WHERE PersonaId = ?)";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, personaId);
            ps.setInt(2, personaId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                if (rs.getInt(1) == 0) throw new IllegalArgumentException("La persona seleccionada no está disponible.");
                if (rs.getInt(2) > 0) throw new IllegalArgumentException("La persona ya tiene un usuario; reactívelo si está inactivo.");
            }
        }
    }

    private void validarNombreDisponible(Connection cn, String nombreUsuario, Integer excluirUsuarioId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Usuarios WHERE NombreUsuario = ?"
                + (excluirUsuarioId == null ? "" : " AND UsuarioId <> ?");
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nombreUsuario.trim());
            if (excluirUsuarioId != null) ps.setInt(2, excluirUsuarioId.intValue());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                if (rs.getInt(1) > 0) throw new IllegalArgumentException("El nombre de usuario ya está registrado.");
            }
        }
    }

    private boolean existeActivo(Connection cn, int usuarioId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Usuarios WHERE UsuarioId = ? AND DeletedAt IS NULL";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    private void validarRolesActivos(Connection cn, List<RolDTO> roles) throws SQLException {
        Set<Integer> ids = idsRoles(roles);
        if (ids.isEmpty()) return;
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM Roles WHERE DeletedAt IS NULL AND RolId IN (");
        appendPlaceholders(sql, ids.size());
        sql.append(')');
        try (PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            int index = 1;
            for (Integer id : ids) ps.setInt(index++, id.intValue());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                if (rs.getInt(1) != ids.size()) throw new IllegalArgumentException("Uno o más roles no están disponibles.");
            }
        }
    }

    private void reemplazarRoles(Connection cn, int usuarioId, List<RolDTO> roles) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("UPDATE UsuarioRol SET DeletedAt = GETDATE(), UpdatedAt = GETDATE() "
                + "WHERE UsuarioId = ? AND DeletedAt IS NULL")) {
            ps.setInt(1, usuarioId);
            ps.executeUpdate();
        }
        for (Integer rolId : idsRoles(roles)) {
            try (PreparedStatement ps = cn.prepareStatement("UPDATE UsuarioRol SET DeletedAt = NULL, UpdatedAt = GETDATE() "
                    + "WHERE UsuarioId = ? AND RolId = ? AND DeletedAt IS NOT NULL")) {
                ps.setInt(1, usuarioId);
                ps.setInt(2, rolId.intValue());
                if (ps.executeUpdate() > 0) continue;
            }
            try (PreparedStatement ps = cn.prepareStatement("INSERT INTO UsuarioRol (UsuarioId, RolId, CreatedAt, UpdatedAt) "
                    + "VALUES (?, ?, GETDATE(), GETDATE())")) {
                ps.setInt(1, usuarioId);
                ps.setInt(2, rolId.intValue());
                ps.executeUpdate();
            }
        }
    }

    private Set<Integer> idsRoles(List<RolDTO> roles) {
        Set<Integer> ids = new LinkedHashSet<Integer>();
        if (roles == null) return ids;
        for (RolDTO rol : roles) {
            if (rol == null || rol.getRolId() <= 0) throw new IllegalArgumentException("Los roles asignados no son válidos.");
            ids.add(Integer.valueOf(rol.getRolId()));
        }
        return ids;
    }

    private void appendPlaceholders(StringBuilder sql, int count) {
        for (int i = 0; i < count; i++) {
            if (i > 0) sql.append(',');
            sql.append('?');
        }
    }

    private String estadoCondition(String estado) {
        if ("inactivos".equalsIgnoreCase(estado)) return "u.DeletedAt IS NOT NULL";
        if ("todos".equalsIgnoreCase(estado)) return "1 = 1";
        return "u.DeletedAt IS NULL";
    }

    private String sortColumn(String sort) {
        if ("nombreUsuario".equalsIgnoreCase(sort)) return "u.NombreUsuario";
        if ("nombre".equalsIgnoreCase(sort) || "personaNombre".equalsIgnoreCase(sort)) return "p.Nombre";
        if ("apellido".equalsIgnoreCase(sort)) return "p.Apellido";
        if ("updatedAt".equalsIgnoreCase(sort)) return "u.UpdatedAt";
        return "u.UsuarioId";
    }

    private String tipoCondition(String tipo) {
        if ("trabajadores".equalsIgnoreCase(tipo) || "trabajador".equalsIgnoreCase(tipo)) {
            return "AND EXISTS (SELECT 1 FROM Trabajadores t WHERE t.PersonaId = p.PersonaId AND t.DeletedAt IS NULL)";
        }
        if ("clientes".equalsIgnoreCase(tipo) || "cliente".equalsIgnoreCase(tipo)) {
            return "AND EXISTS (SELECT 1 FROM Clientes c WHERE c.PersonaId = p.PersonaId AND c.DeletedAt IS NULL)";
        }
        return "AND (EXISTS (SELECT 1 FROM Trabajadores t WHERE t.PersonaId = p.PersonaId AND t.DeletedAt IS NULL) "
                + "OR EXISTS (SELECT 1 FROM Clientes c WHERE c.PersonaId = p.PersonaId AND c.DeletedAt IS NULL))";
    }

    private String personaSort(String sort) {
        if ("apellido".equalsIgnoreCase(sort)) return "p.Apellido";
        if ("numeroDocumento".equalsIgnoreCase(sort)) return "p.NumeroDocumento";
        if ("updatedAt".equalsIgnoreCase(sort)) return "p.UpdatedAt";
        if ("nombre".equalsIgnoreCase(sort)) return "p.Nombre";
        return "p.PersonaId";
    }

    private String direction(String dir) {
        return "asc".equalsIgnoreCase(dir) ? "ASC" : "DESC";
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().length() == 0;
    }

    private String nullIfBlank(String value) {
        return isBlank(value) ? null : value.trim();
    }

    private UsuarioDTO mapearUsuario(ResultSet rs) throws SQLException {
        UsuarioDTO usuario = new UsuarioDTO();
        usuario.setUsuarioId(rs.getInt("UsuarioId"));
        usuario.setPersonaId(rs.getInt("PersonaId"));
        usuario.setPersona(mapearPersona(rs));
        usuario.setNombreUsuario(rs.getString("NombreUsuario"));
        usuario.setPasswordHash(rs.getString("PasswordHash"));
        usuario.setFoto(rs.getString("Foto"));
        usuario.setIntentosFallidos(rs.getInt("IntentosFallidos"));
        usuario.setBloqueoHasta(rs.getTimestamp("BloqueoHasta"));
        usuario.setCreatedAt(rs.getTimestamp("CreatedAt"));
        usuario.setUpdatedAt(rs.getTimestamp("UpdatedAt"));
        usuario.setDeletedAt(rs.getTimestamp("DeletedAt"));
        return usuario;
    }

    private PersonaDTO mapearPersona(ResultSet rs) throws SQLException {
        PersonaDTO persona = new PersonaDTO();
        persona.setPersonaId(rs.getInt("PersonaId"));
        persona.setNombre(rs.getString("Nombre"));
        persona.setApellido(rs.getString("Apellido"));
        persona.setTipoDocumentoId(rs.getInt("TipoDocumentoId"));
        persona.setTipoDocumentoNombre(rs.getString("TipoDocumentoNombre"));
        persona.setNumeroDocumento(rs.getString("NumeroDocumento"));
        persona.setEmail(rs.getString("Email"));
        persona.setFechaNacimiento(rs.getDate("FechaNacimiento"));
        persona.setTelefono(rs.getString("Telefono"));
        persona.setDireccion(rs.getString("Direccion"));
        try {
            persona.setCreatedAt(rs.getTimestamp("CreatedAt"));
            persona.setUpdatedAt(rs.getTimestamp("UpdatedAt"));
            persona.setDeletedAt(rs.getTimestamp("DeletedAt"));
        } catch (SQLException ex) {
            // Las consultas de usuario usan las marcas de tiempo de Usuarios.
        }
        return persona;
    }
}
