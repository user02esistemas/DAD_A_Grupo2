package dao.persona;

import dto.persona.ClienteDTO;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import dto.persona.PersonaDTO;
import config.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
/**
 * DAO base de clientes. El responsable de clientes completara las consultas
 * reales contra Personas y Clientes durante su modulo.
 */
public class ClienteDAO {

    public List<ClienteDTO> listar(String texto) throws SQLException {
        List<ClienteDTO> lista = new ArrayList<>();
        // CORRECCIÓN: SELECT incluye explícitamente p.Nombre y p.Apellido
        String sql = "SELECT c.ClienteId, c.PersonaId, p.Nombre, p.Apellido, p.TipoDocumentoId, "
                   + "p.NumeroDocumento, p.Email, p.Telefono, p.Direccion, c.CreatedAt "
                   + "FROM Clientes c "
                   + "INNER JOIN Personas p ON c.PersonaId = p.PersonaId "
                   + "WHERE p.DeletedAt IS NULL ";
        
        if (texto != null && !texto.trim().isEmpty()) {
            sql += "AND (p.Nombre LIKE ? OR p.Apellido LIKE ? OR p.NumeroDocumento LIKE ?)";
        }
        sql += " ORDER BY p.Nombre ASC";

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            if (texto != null && !texto.trim().isEmpty()) {
                String p = "%" + texto.trim() + "%";
                ps.setString(1, p);
                ps.setString(2, p);
                ps.setString(3, p);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapResultSetToCliente(rs));
                }
            }
        }
        return lista;
    }

    public ClienteDTO buscarPorId(int clienteId) throws SQLException {
        String sql = "SELECT c.ClienteId, c.PersonaId, p.Nombre, p.Apellido, p.TipoDocumentoId, "
                   + "p.NumeroDocumento, p.Email, p.Telefono, p.Direccion, c.CreatedAt "
                   + "FROM Clientes c "
                   + "INNER JOIN Personas p ON c.PersonaId = p.PersonaId "
                   + "WHERE c.ClienteId = ? AND p.DeletedAt IS NULL";
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, clienteId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCliente(rs);
                }
            }
        }
        return null;
    }

    public ClienteDTO registrar(ClienteDTO cliente) throws SQLException {
        Connection cn = null;
        PreparedStatement psPersona = null;
        PreparedStatement psCliente = null;
        ResultSet rsPersona = null;
        ResultSet rsCliente = null;

        try {
            cn = ConexionBD.obtenerConexion();
            cn.setAutoCommit(false); // Transacción para insertar en ambas tablas

            PersonaDTO p = cliente.getPersona();
            // CORRECCIÓN: Columnas reales Nombre y Apellido
            String sqlPersona = "INSERT INTO Personas (Nombre, Apellido, TipoDocumentoId, NumeroDocumento, Email, Telefono, Direccion, CreatedAt) "
                              + "VALUES (?, ?, ?, ?, ?, ?, ?, GETDATE())";
            
            psPersona = cn.prepareStatement(sqlPersona, Statement.RETURN_GENERATED_KEYS);
            psPersona.setString(1, p.getNombre());
            psPersona.setString(2, p.getApellido());
            psPersona.setInt(3, p.getTipoDocumentoId());
            psPersona.setString(4, p.getNumeroDocumento());
            psPersona.setString(5, p.getEmail());
            psPersona.setString(6, p.getTelefono());
            psPersona.setString(7, p.getDireccion());
            
            psPersona.executeUpdate();
            rsPersona = psPersona.getGeneratedKeys();
            
            int personaId = 0;
            if (rsPersona.next()) {
                personaId = rsPersona.getInt(1);
            } else {
                throw new SQLException("No se pudo obtener el ID generado para la Persona.");
            }

            String sqlCliente = "INSERT INTO Clientes (PersonaId, CreatedAt) VALUES (?, GETDATE())";
            psCliente = cn.prepareStatement(sqlCliente, Statement.RETURN_GENERATED_KEYS);
            psCliente.setInt(1, personaId);
            psCliente.executeUpdate();
            
            rsCliente = psCliente.getGeneratedKeys();
            int clienteId = 0;
            if (rsCliente.next()) {
                clienteId = rsCliente.getInt(1);
            }

            cn.commit();

            cliente.setClienteId(clienteId);
            cliente.setPersonaId(personaId);
            cliente.getPersona().setPersonaId(personaId);

            return cliente;

        } catch (SQLException ex) {
            if (cn != null) cn.rollback();
            throw ex;
        } finally {
            if (rsPersona != null) rsPersona.close();
            if (rsCliente != null) rsCliente.close();
            if (psPersona != null) psPersona.close();
            if (psCliente != null) psCliente.close();
            if (cn != null) cn.close();
        }
    }

    public ClienteDTO actualizar(ClienteDTO cliente) throws SQLException {
        Connection cn = null;
        PreparedStatement ps = null;
        try {
            cn = ConexionBD.obtenerConexion();
            PersonaDTO p = cliente.getPersona();
            
            // CORRECCIÓN: Columnas reales Nombre y Apellido
            String sql = "UPDATE Personas SET Nombre = ?, Apellido = ?, TipoDocumentoId = ?, "
                       + "NumeroDocumento = ?, Email = ?, Telefono = ?, Direccion = ?, UpdatedAt = GETDATE() "
                       + "WHERE PersonaId = ?";
            
            ps = cn.prepareStatement(sql);
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getApellido());
            ps.setInt(3, p.getTipoDocumentoId());
            ps.setString(4, p.getNumeroDocumento());
            ps.setString(5, p.getEmail());
            ps.setString(6, p.getTelefono());
            ps.setString(7, p.getDireccion());
            ps.setInt(8, cliente.getPersonaId());
            
            ps.executeUpdate();
            return cliente;
        } finally {
            if (ps != null) ps.close();
            if (cn != null) cn.close();
        }
    }

    public boolean eliminar(int clienteId) throws SQLException {
        String sql = "UPDATE Personas SET DeletedAt = GETDATE() WHERE PersonaId = "
                   + "(SELECT PersonaId FROM Clientes WHERE ClienteId = ?)";
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, clienteId);
            return ps.executeUpdate() > 0;
        }
    }

    private ClienteDTO mapResultSetToCliente(ResultSet rs) throws SQLException {
        ClienteDTO cliente = new ClienteDTO();
        cliente.setClienteId(rs.getInt("ClienteId"));
        cliente.setPersonaId(rs.getInt("PersonaId"));
        cliente.setCreatedAt(rs.getTimestamp("CreatedAt"));

        PersonaDTO persona = new PersonaDTO();
        persona.setPersonaId(rs.getInt("PersonaId"));
        // CORRECCIÓN: Columnas correctas Nombre y Apellido
        persona.setNombre(rs.getString("Nombre"));
        persona.setApellido(rs.getString("Apellido"));
        persona.setTipoDocumentoId(rs.getInt("TipoDocumentoId"));
        persona.setNumeroDocumento(rs.getString("NumeroDocumento"));
        persona.setEmail(rs.getString("Email"));
        persona.setTelefono(rs.getString("Telefono"));
        persona.setDireccion(rs.getString("Direccion"));
        
        cliente.setPersona(persona);
        return cliente;
    }
}
