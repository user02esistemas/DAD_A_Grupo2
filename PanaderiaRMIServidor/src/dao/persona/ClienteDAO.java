package dao.persona;

import dto.persona.ClienteDTO;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO base de clientes. El responsable de clientes completara las consultas
 * reales contra Personas y Clientes durante su modulo.
 */
public class ClienteDAO {

    public List<ClienteDTO> listar(String texto) throws SQLException {
        return new ArrayList<ClienteDTO>();
    }

    public ClienteDTO buscarPorId(int clienteId) throws SQLException {
        return null;
    }
}
