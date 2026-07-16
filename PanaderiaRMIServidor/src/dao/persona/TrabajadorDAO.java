package dao.persona;

import config.ConexionBD;
import java.sql.SQLException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import dto.persona.TrabajadorDTO;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO base de trabajadores para que el modulo pueda extenderse sin crear
 * carpetas nuevas.
 */
public class TrabajadorDAO {

    public List<TrabajadorDTO> listar(String texto) throws SQLException {
        return new ArrayList<TrabajadorDTO>();
    }

    public TrabajadorDTO buscarPorId(int trabajadorId) throws SQLException {
        return null;
    }

    public int obtenerTrabajadorIdPorUsuarioId(int usuarioId) throws SQLException {
        String sql = "SELECT t.TrabajadorId "
                + "FROM Trabajadores t "
                + "INNER JOIN Usuarios u ON u.PersonaId = t.PersonaId "
                + "WHERE u.UsuarioId = ? AND t.DeletedAt IS NULL";
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("TrabajadorId");
                }
            }
        }
        throw new SQLException("No se encontró un trabajador asociado al usuario ID: " + usuarioId);
    }
}
