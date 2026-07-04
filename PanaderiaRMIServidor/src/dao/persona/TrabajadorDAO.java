package dao.persona;

import dto.persona.TrabajadorDTO;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO base de trabajadores para que el modulo pueda extenderse sin crear carpetas nuevas. */
public class TrabajadorDAO {

    public List<TrabajadorDTO> listar(String texto) throws SQLException {
        return new ArrayList<TrabajadorDTO>();
    }

    public TrabajadorDTO buscarPorId(int trabajadorId) throws SQLException {
        return null;
    }
}
