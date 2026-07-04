package dao.seguridad;

import config.ConexionBD;
import dto.persona.PersonaDTO;
import dto.seguridad.UsuarioDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO de usuarios. No genera JWT; solo consulta datos de seguridad en SQL Server. */
public class UsuarioDAO {

    public UsuarioDTO buscarPorNombreUsuario(String nombreUsuario) throws SQLException {
        String sql = "SELECT u.UsuarioId, u.PersonaId, u.NombreUsuario, u.PasswordHash, u.Foto, "
                + "u.IntentosFallidos, u.BloqueoHasta, u.CreatedAt, u.UpdatedAt, u.DeletedAt, "
                + "p.Nombre, p.Apellido, p.TipoDocumentoId, td.Nombre AS TipoDocumentoNombre, "
                + "p.NumeroDocumento, p.Email, p.FechaNacimiento, p.Telefono, p.Direccion "
                + "FROM Usuarios u "
                + "INNER JOIN Personas p ON u.PersonaId = p.PersonaId "
                + "INNER JOIN TipoDocumentos td ON p.TipoDocumentoId = td.TipoDocumentoId "
                + "WHERE u.NombreUsuario = ? AND u.DeletedAt IS NULL";
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nombreUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearUsuario(rs);
                }
            }
        }
        return null;
    }

    public List<UsuarioDTO> listar(String texto) throws SQLException {
        String filtro = texto == null ? "" : texto.trim();
        String sql = "SELECT u.UsuarioId, u.PersonaId, u.NombreUsuario, u.PasswordHash, u.Foto, "
                + "u.IntentosFallidos, u.BloqueoHasta, u.CreatedAt, u.UpdatedAt, u.DeletedAt, "
                + "p.Nombre, p.Apellido, p.TipoDocumentoId, td.Nombre AS TipoDocumentoNombre, "
                + "p.NumeroDocumento, p.Email, p.FechaNacimiento, p.Telefono, p.Direccion "
                + "FROM Usuarios u "
                + "INNER JOIN Personas p ON u.PersonaId = p.PersonaId "
                + "INNER JOIN TipoDocumentos td ON p.TipoDocumentoId = td.TipoDocumentoId "
                + "WHERE u.DeletedAt IS NULL AND (? = '' OR u.NombreUsuario LIKE ? OR p.Nombre LIKE ? OR p.Apellido LIKE ?) "
                + "ORDER BY u.NombreUsuario";
        List<UsuarioDTO> lista = new ArrayList<UsuarioDTO>();
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, filtro);
            ps.setString(2, "%" + filtro + "%");
            ps.setString(3, "%" + filtro + "%");
            ps.setString(4, "%" + filtro + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearUsuario(rs));
                }
            }
        }
        return lista;
    }

    private UsuarioDTO mapearUsuario(ResultSet rs) throws SQLException {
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

        UsuarioDTO usuario = new UsuarioDTO();
        usuario.setUsuarioId(rs.getInt("UsuarioId"));
        usuario.setPersonaId(rs.getInt("PersonaId"));
        usuario.setPersona(persona);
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
}
