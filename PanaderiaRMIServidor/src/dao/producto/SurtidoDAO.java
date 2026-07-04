package dao.producto;

import config.ConexionBD;
import dto.producto.SurtidoDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO base de surtidos. Deja el modulo creado para que se complete el mantenimiento. */
public class SurtidoDAO {

    public List<SurtidoDTO> listar() throws SQLException {
        String sql = "SELECT SurtidoId, Nombre, CantidadItems, CreatedAt, UpdatedAt, DeletedAt "
                + "FROM Surtidos WHERE DeletedAt IS NULL ORDER BY Nombre";
        List<SurtidoDTO> lista = new ArrayList<SurtidoDTO>();
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                SurtidoDTO dto = new SurtidoDTO();
                dto.setSurtidoId(rs.getInt("SurtidoId"));
                dto.setNombre(rs.getString("Nombre"));
                dto.setCantidadItems(rs.getInt("CantidadItems"));
                dto.setCreatedAt(rs.getTimestamp("CreatedAt"));
                dto.setUpdatedAt(rs.getTimestamp("UpdatedAt"));
                dto.setDeletedAt(rs.getTimestamp("DeletedAt"));
                lista.add(dto);
            }
        }
        return lista;
    }
}
