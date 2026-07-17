package dao.persona;

import config.ConexionBD;
import dto.common.PageDTO;
import dto.persona.PersonaDTO;
import dto.persona.TrabajadorDTO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a los datos personales y laborales de trabajadores.
 */
public class TrabajadorDAO {

    public List<TrabajadorDTO> listar(String texto) throws SQLException {
        String filtro = texto == null ? "" : texto.trim();
        String sql = selectBase() + " WHERE t.DeletedAt IS NULL AND p.DeletedAt IS NULL "
                + "AND (? = '' OR p.Nombre LIKE ? OR p.Apellido LIKE ? OR p.NumeroDocumento LIKE ? OR c.Nombre LIKE ?) "
                + "ORDER BY p.Nombre, p.Apellido, t.TrabajadorId DESC";
        List<TrabajadorDTO> trabajadores = new ArrayList<TrabajadorDTO>();
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            setTextoParams(ps, filtro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    trabajadores.add(mapTrabajador(rs));
                }
            }
        }
        return trabajadores;
    }

    public PageDTO listarPaginado(String texto, Integer cargoId, String estado,
            int page, int size, String sort, String dir) throws SQLException {
        String filtro = texto == null ? "" : texto.trim();
        int pagina = Math.max(page, 1);
        int tamanio = Math.max(1, Math.min(size, 100));
        int offset = (pagina - 1) * tamanio;
        String where = " WHERE " + estadoCondition(estado) + " AND p.DeletedAt IS NULL "
                + "AND (? = '' OR p.Nombre LIKE ? OR p.Apellido LIKE ? OR p.NumeroDocumento LIKE ? OR c.Nombre LIKE ?) "
                + "AND (? IS NULL OR t.CargoId = ?) ";
        String sortColumn = sortColumn(sort);
        String orderBy = sortColumn + " " + direction(dir);
        if (!"t.TrabajadorId".equals(sortColumn)) {
            orderBy += ", t.TrabajadorId DESC";
        }
        String sql = selectBase() + where + "ORDER BY " + orderBy
                + " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        String countSql = "SELECT COUNT(*) " + fromBase() + where;
        List<TrabajadorDTO> trabajadores = new ArrayList<TrabajadorDTO>();
        int total;

        try (Connection cn = ConexionBD.obtenerConexion()) {
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                int index = setPagedParams(ps, filtro, cargoId);
                ps.setInt(index++, offset);
                ps.setInt(index, tamanio);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        trabajadores.add(mapTrabajador(rs));
                    }
                }
            }
            try (PreparedStatement ps = cn.prepareStatement(countSql)) {
                setPagedParams(ps, filtro, cargoId);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    total = rs.getInt(1);
                }
            }
        }
        return new PageDTO(trabajadores, pagina, tamanio, total);
    }

    public TrabajadorDTO buscarPorId(int trabajadorId) throws SQLException {
        String sql = selectBase() + " WHERE t.TrabajadorId = ? AND p.DeletedAt IS NULL";
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, trabajadorId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapTrabajador(rs) : null;
            }
        }
    }

    public TrabajadorDTO registrar(TrabajadorDTO trabajador) throws SQLException {
        validarTrabajador(trabajador);
        PersonaDTO persona = trabajador.getPersona();
        try (Connection cn = ConexionBD.obtenerConexion()) {
            cn.setAutoCommit(false);
            try {
                validarDocumentoDisponible(cn, persona.getNumeroDocumento(), null);
                validarCatalogosActivos(cn, persona.getTipoDocumentoId(), persona.getNumeroDocumento(), trabajador.getCargoId());
                int personaId = insertarPersona(cn, persona);
                int trabajadorId = insertarTrabajador(cn, trabajador, personaId);
                cn.commit();
                return buscarPorId(trabajadorId);
            } catch (SQLException | RuntimeException ex) {
                cn.rollback();
                throw ex;
            } finally {
                cn.setAutoCommit(true);
            }
        }
    }

    public TrabajadorDTO actualizar(TrabajadorDTO trabajador) throws SQLException {
        validarTrabajador(trabajador);
        PersonaDTO persona = trabajador.getPersona();
        try (Connection cn = ConexionBD.obtenerConexion()) {
            cn.setAutoCommit(false);
            try {
                Integer personaId = obtenerPersonaIdActiva(cn, trabajador.getTrabajadorId());
                if (personaId == null) {
                    cn.rollback();
                    return null;
                }
                validarDocumentoDisponible(cn, persona.getNumeroDocumento(), personaId);
                validarCatalogosActivos(cn, persona.getTipoDocumentoId(), persona.getNumeroDocumento(), trabajador.getCargoId());
                actualizarPersona(cn, persona, personaId);
                if (!actualizarRelacionLaboral(cn, trabajador)) {
                    cn.rollback();
                    return null;
                }
                cn.commit();
                return buscarPorId(trabajador.getTrabajadorId());
            } catch (SQLException | RuntimeException ex) {
                cn.rollback();
                throw ex;
            } finally {
                cn.setAutoCommit(true);
            }
        }
    }

    public boolean desactivar(int trabajadorId) throws SQLException {
        String sql = "UPDATE Trabajadores SET DeletedAt = GETDATE(), UpdatedAt = GETDATE() "
                + "WHERE TrabajadorId = ? AND DeletedAt IS NULL";
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, trabajadorId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean activar(int trabajadorId) throws SQLException {
        String sql = "UPDATE t SET t.DeletedAt = NULL, t.UpdatedAt = GETDATE() "
                + "FROM Trabajadores t INNER JOIN Personas p ON p.PersonaId = t.PersonaId "
                + "INNER JOIN Cargos c ON c.CargoId = t.CargoId "
                + "WHERE t.TrabajadorId = ? AND t.DeletedAt IS NOT NULL "
                + "AND p.DeletedAt IS NULL AND c.DeletedAt IS NULL";
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, trabajadorId);
            return ps.executeUpdate() > 0;
        }
    }

    public int obtenerTrabajadorIdPorUsuarioId(int usuarioId) throws SQLException {
        String sql = "SELECT t.TrabajadorId "
                + "FROM Trabajadores t "
                + "INNER JOIN Usuarios u ON u.PersonaId = t.PersonaId "
                + "INNER JOIN Personas p ON p.PersonaId = t.PersonaId "
                + "WHERE u.UsuarioId = ? AND u.DeletedAt IS NULL "
                + "AND t.DeletedAt IS NULL AND p.DeletedAt IS NULL";
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("TrabajadorId");
                }
            }
        }
        throw new IllegalArgumentException("El usuario autenticado no tiene un trabajador activo asociado.");
    }

    private String selectBase() {
        return "SELECT t.TrabajadorId, t.PersonaId, t.CargoId, c.Nombre AS CargoNombre, "
                + "t.FechaInicio, t.FechaFin, t.Salario, t.CreatedAt AS TrabajadorCreatedAt, "
                + "t.UpdatedAt AS TrabajadorUpdatedAt, t.DeletedAt AS TrabajadorDeletedAt, "
                + "p.Nombre, p.Apellido, p.TipoDocumentoId, td.Nombre AS TipoDocumentoNombre, "
                + "p.NumeroDocumento, p.Email, p.FechaNacimiento, p.Telefono, p.Direccion, "
                + "p.CreatedAt AS PersonaCreatedAt, p.UpdatedAt AS PersonaUpdatedAt, p.DeletedAt AS PersonaDeletedAt "
                + fromBase();
    }

    private String fromBase() {
        return "FROM Trabajadores t "
                + "INNER JOIN Personas p ON p.PersonaId = t.PersonaId "
                + "INNER JOIN Cargos c ON c.CargoId = t.CargoId "
                + "INNER JOIN TipoDocumentos td ON td.TipoDocumentoId = p.TipoDocumentoId ";
    }

    private void setTextoParams(PreparedStatement ps, String filtro) throws SQLException {
        String like = "%" + filtro + "%";
        ps.setString(1, filtro);
        ps.setString(2, like);
        ps.setString(3, like);
        ps.setString(4, like);
        ps.setString(5, like);
    }

    private int setPagedParams(PreparedStatement ps, String filtro, Integer cargoId) throws SQLException {
        setTextoParams(ps, filtro);
        if (cargoId == null) {
            ps.setNull(6, java.sql.Types.INTEGER);
            ps.setNull(7, java.sql.Types.INTEGER);
        } else {
            ps.setInt(6, cargoId);
            ps.setInt(7, cargoId);
        }
        return 8;
    }

    private String estadoCondition(String estado) {
        if ("inactivos".equalsIgnoreCase(estado)) {
            return "t.DeletedAt IS NOT NULL";
        }
        if ("todos".equalsIgnoreCase(estado)) {
            return "1 = 1";
        }
        return "t.DeletedAt IS NULL";
    }

    private String sortColumn(String sort) {
        if ("nombre".equalsIgnoreCase(sort)) return "p.Nombre";
        if ("apellido".equalsIgnoreCase(sort)) return "p.Apellido";
        if ("numeroDocumento".equalsIgnoreCase(sort)) return "p.NumeroDocumento";
        if ("cargoNombre".equalsIgnoreCase(sort)) return "c.Nombre";
        if ("fechaInicio".equalsIgnoreCase(sort)) return "t.FechaInicio";
        if ("salario".equalsIgnoreCase(sort)) return "t.Salario";
        return "t.TrabajadorId";
    }

    private String direction(String dir) {
        return "asc".equalsIgnoreCase(dir) ? "ASC" : "DESC";
    }

    private void validarTrabajador(TrabajadorDTO trabajador) {
        if (trabajador == null || trabajador.getPersona() == null) {
            throw new IllegalArgumentException("Los datos personales son obligatorios.");
        }
        PersonaDTO persona = trabajador.getPersona();
        if (isBlank(persona.getNombre()) || isBlank(persona.getApellido())
                || persona.getTipoDocumentoId() <= 0 || isBlank(persona.getNumeroDocumento())) {
            throw new IllegalArgumentException("Nombre, apellido y documento son obligatorios.");
        }
        if (trabajador.getCargoId() <= 0 || trabajador.getFechaInicio() == null) {
            throw new IllegalArgumentException("Cargo y fecha de inicio son obligatorios.");
        }
        if (trabajador.getSalario() == null || trabajador.getSalario().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El salario debe ser un valor no negativo.");
        }
        if (trabajador.getFechaFin() != null && trabajador.getFechaFin().before(trabajador.getFechaInicio())) {
            throw new IllegalArgumentException("La fecha de fin no puede ser anterior a la fecha de inicio.");
        }
        if (persona.getFechaNacimiento() == null) {
            throw new IllegalArgumentException("La fecha de nacimiento es obligatoria.");
        }
        LocalDate fechaNacimiento = new java.sql.Date(persona.getFechaNacimiento().getTime()).toLocalDate();
        if (fechaNacimiento.plusYears(18).isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("El trabajador debe tener al menos 18 años.");
        }
        if (!isBlank(persona.getTelefono()) && !persona.getTelefono().trim().matches("9\\d{8}")) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos y comenzar con 9.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private void validarDocumentoDisponible(Connection cn, String numeroDocumento, Integer personaId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Personas WHERE NumeroDocumento = ?"
                + (personaId == null ? "" : " AND PersonaId <> ?");
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, numeroDocumento.trim());
            if (personaId != null) ps.setInt(2, personaId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                if (rs.getInt(1) > 0) {
                    throw new IllegalArgumentException("El número de documento ya está registrado.");
                }
            }
        }
    }

    private void validarCatalogosActivos(Connection cn, int tipoDocumentoId, String numeroDocumento, int cargoId) throws SQLException {
        Integer longitudDocumento = longitudDocumentoActiva(cn, tipoDocumentoId);
        if (longitudDocumento == null) {
            throw new IllegalArgumentException("El tipo de documento seleccionado no está disponible.");
        }
        if (longitudDocumento.intValue() > 0 && numeroDocumento.trim().length() != longitudDocumento.intValue()) {
            throw new IllegalArgumentException("El número de documento no tiene la longitud esperada.");
        }
        if (!existeActivo(cn, "Cargos", "CargoId", cargoId)) {
            throw new IllegalArgumentException("El cargo seleccionado no está disponible.");
        }
    }

    private Integer longitudDocumentoActiva(Connection cn, int tipoDocumentoId) throws SQLException {
        String sql = "SELECT Longitud FROM TipoDocumentos WHERE TipoDocumentoId = ? AND DeletedAt IS NULL";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, tipoDocumentoId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Integer.valueOf(rs.getInt(1)) : null;
            }
        }
    }

    private boolean existeActivo(Connection cn, String tabla, String idColumn, int id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + tabla + " WHERE " + idColumn + " = ? AND DeletedAt IS NULL";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private int insertarPersona(Connection cn, PersonaDTO persona) throws SQLException {
        String sql = "INSERT INTO Personas (Nombre, Apellido, TipoDocumentoId, NumeroDocumento, Email, "
                + "FechaNacimiento, Telefono, Direccion, CreatedAt, UpdatedAt) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, GETDATE(), GETDATE())";
        try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setPersonaValues(ps, persona);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        throw new SQLException("No se pudo obtener el identificador de la persona.");
    }

    private int insertarTrabajador(Connection cn, TrabajadorDTO trabajador, int personaId) throws SQLException {
        String sql = "INSERT INTO Trabajadores (PersonaId, CargoId, FechaInicio, FechaFin, Salario, CreatedAt, UpdatedAt) "
                + "VALUES (?, ?, ?, ?, ?, GETDATE(), GETDATE())";
        try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, personaId);
            ps.setInt(2, trabajador.getCargoId());
            ps.setDate(3, new java.sql.Date(trabajador.getFechaInicio().getTime()));
            setDateOrNull(ps, 4, trabajador.getFechaFin());
            ps.setBigDecimal(5, trabajador.getSalario());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        throw new SQLException("No se pudo obtener el identificador del trabajador.");
    }

    private Integer obtenerPersonaIdActiva(Connection cn, int trabajadorId) throws SQLException {
        String sql = "SELECT t.PersonaId FROM Trabajadores t INNER JOIN Personas p ON p.PersonaId = t.PersonaId "
                + "WHERE t.TrabajadorId = ? AND t.DeletedAt IS NULL AND p.DeletedAt IS NULL";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, trabajadorId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }

    private void actualizarPersona(Connection cn, PersonaDTO persona, int personaId) throws SQLException {
        String sql = "UPDATE Personas SET Nombre = ?, Apellido = ?, TipoDocumentoId = ?, NumeroDocumento = ?, "
                + "Email = ?, FechaNacimiento = ?, Telefono = ?, Direccion = ?, UpdatedAt = GETDATE() WHERE PersonaId = ?";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            setPersonaValues(ps, persona);
            ps.setInt(9, personaId);
            ps.executeUpdate();
        }
    }

    private boolean actualizarRelacionLaboral(Connection cn, TrabajadorDTO trabajador) throws SQLException {
        String sql = "UPDATE Trabajadores SET CargoId = ?, FechaInicio = ?, FechaFin = ?, Salario = ?, UpdatedAt = GETDATE() "
                + "WHERE TrabajadorId = ? AND DeletedAt IS NULL";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, trabajador.getCargoId());
            ps.setDate(2, new java.sql.Date(trabajador.getFechaInicio().getTime()));
            setDateOrNull(ps, 3, trabajador.getFechaFin());
            ps.setBigDecimal(4, trabajador.getSalario());
            ps.setInt(5, trabajador.getTrabajadorId());
            return ps.executeUpdate() > 0;
        }
    }

    private void setPersonaValues(PreparedStatement ps, PersonaDTO persona) throws SQLException {
        ps.setString(1, persona.getNombre().trim());
        ps.setString(2, persona.getApellido().trim());
        ps.setInt(3, persona.getTipoDocumentoId());
        ps.setString(4, persona.getNumeroDocumento().trim());
        ps.setString(5, nullIfBlank(persona.getEmail()));
        setDateOrNull(ps, 6, persona.getFechaNacimiento());
        ps.setString(7, nullIfBlank(persona.getTelefono()));
        ps.setString(8, nullIfBlank(persona.getDireccion()));
    }

    private void setDateOrNull(PreparedStatement ps, int index, java.util.Date value) throws SQLException {
        if (value == null) {
            ps.setNull(index, java.sql.Types.DATE);
        } else {
            ps.setDate(index, new java.sql.Date(value.getTime()));
        }
    }

    private String nullIfBlank(String value) {
        return isBlank(value) ? null : value.trim();
    }

    private TrabajadorDTO mapTrabajador(ResultSet rs) throws SQLException {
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
        persona.setCreatedAt(rs.getTimestamp("PersonaCreatedAt"));
        persona.setUpdatedAt(rs.getTimestamp("PersonaUpdatedAt"));
        persona.setDeletedAt(rs.getTimestamp("PersonaDeletedAt"));

        TrabajadorDTO trabajador = new TrabajadorDTO();
        trabajador.setTrabajadorId(rs.getInt("TrabajadorId"));
        trabajador.setPersonaId(rs.getInt("PersonaId"));
        trabajador.setPersona(persona);
        trabajador.setCargoId(rs.getInt("CargoId"));
        trabajador.setCargoNombre(rs.getString("CargoNombre"));
        trabajador.setFechaInicio(rs.getDate("FechaInicio"));
        trabajador.setFechaFin(rs.getDate("FechaFin"));
        trabajador.setSalario(rs.getBigDecimal("Salario"));
        trabajador.setCreatedAt(rs.getTimestamp("TrabajadorCreatedAt"));
        trabajador.setUpdatedAt(rs.getTimestamp("TrabajadorUpdatedAt"));
        trabajador.setDeletedAt(rs.getTimestamp("TrabajadorDeletedAt"));
        return trabajador;
    }
}
