package service;

import dao.persona.ClienteDAO;
import dao.persona.TrabajadorDAO;
import dto.persona.ClienteDTO;
import dto.persona.TrabajadorDTO;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.util.List;
import rmi.IPersonaService;

/** Implementacion base de personas para que el servidor publique el contrato completo. */
public class PersonaServiceImpl extends UnicastRemoteObject implements IPersonaService {

    private static final long serialVersionUID = 1L;
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final TrabajadorDAO trabajadorDAO = new TrabajadorDAO();

    public PersonaServiceImpl() throws RemoteException {
        super();
    }

    public List<ClienteDTO> listarClientes(String texto) throws RemoteException {
        try {
            return clienteDAO.listar(texto);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar clientes.", ex);
        }
    }

    public ClienteDTO buscarClientePorId(int clienteId) throws RemoteException {
        try {
            return clienteDAO.buscarPorId(clienteId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al buscar cliente.", ex);
        }
    }

    public ClienteDTO registrarCliente(ClienteDTO cliente) throws RemoteException {
        throw new RemoteException("Pendiente: registrar cliente sera completado por el responsable del modulo personas.");
    }

    public ClienteDTO actualizarCliente(ClienteDTO cliente) throws RemoteException {
        throw new RemoteException("Pendiente: actualizar cliente sera completado por el responsable del modulo personas.");
    }

    public boolean eliminarCliente(int clienteId) throws RemoteException {
        throw new RemoteException("Pendiente: eliminar cliente sera completado por el responsable del modulo personas.");
    }

    public List<TrabajadorDTO> listarTrabajadores(String texto) throws RemoteException {
        try {
            return trabajadorDAO.listar(texto);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar trabajadores.", ex);
        }
    }

    public TrabajadorDTO buscarTrabajadorPorId(int trabajadorId) throws RemoteException {
        try {
            return trabajadorDAO.buscarPorId(trabajadorId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al buscar trabajador.", ex);
        }
    }
}
