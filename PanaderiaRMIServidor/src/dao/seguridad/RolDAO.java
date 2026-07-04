package dao.seguridad;

import config.ConexionBD;
import dto.seguridad.RolDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO de roles y asignaciones usuario-rol. */
public class RolDAO {

    public List<RolDTO> listar() throws SQLException {
        String sql = "SELECT RolId, Nombre, Descripcion, CreatedAt, UpdatedAt, DeletedAt "
                + "FROM Roles WHERE DeletedAt IS NULL ORDER BY Nombre";
        List<RolDTO> lista = new ArrayList<RolDTO>();
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearRol(rs));
            }
        }
        return lista;
    }

    public List<RolDTO> listarPorUsuario(int usuarioId) throws SQLException {
        String sql = "SELECT r.RolId, r.Nombre, r.Descripcion, r.CreatedAt, r.UpdatedAt, r.DeletedAt "
                + "FROM Roles r INNER JOIN UsuarioRol ur ON r.RolId = ur.RolId "
                + "WHERE ur.UsuarioId = ? AND r.DeletedAt IS NULL AND ur.DeletedAt IS NULL "
                + "ORDER BY r.Nombre";
        List<RolDTO> lista = new ArrayList<RolDTO>();
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearRol(rs));
                }
            }
        }
        return lista;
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
