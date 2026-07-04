package dao.seguridad;

import config.ConexionBD;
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
}
