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

/**
 * Implementación base de personas para que el servidor publique el contrato
 * completo.
 */
public class PersonaServiceImpl extends UnicastRemoteObject
        implements IPersonaService {

    private static final long serialVersionUID = 1L;

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final TrabajadorDAO trabajadorDAO = new TrabajadorDAO();

    public PersonaServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public List<ClienteDTO> listarClientes(String texto)
            throws RemoteException {
        try {
            return clienteDAO.listar(texto);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote(
                    "Error al listar clientes.",
                    ex
            );
        }
    }

    @Override
    public ClienteDTO buscarClientePorId(int clienteId)
            throws RemoteException {
        try {
            return clienteDAO.buscarPorId(clienteId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote(
                    "Error al buscar cliente.",
                    ex
            );
        }
    }

    @Override
    public ClienteDTO registrarCliente(ClienteDTO cliente)
            throws RemoteException {
        try {
            return clienteDAO.registrar(cliente);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote(
                    "Error al registrar cliente.",
                    ex
            );
        }
    }

    @Override
    public ClienteDTO actualizarCliente(ClienteDTO cliente)
            throws RemoteException {
        try {
            return clienteDAO.actualizar(cliente);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote(
                    "Error al actualizar cliente.",
                    ex
            );
        }
    }

    @Override
    public boolean eliminarCliente(int clienteId)
            throws RemoteException {
        try {
            return clienteDAO.eliminar(clienteId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote(
                    "Error al eliminar cliente.",
                    ex
            );
        }
    }

    @Override
    public List<TrabajadorDTO> listarTrabajadores(String texto)
            throws RemoteException {
        try {
            return trabajadorDAO.listar(texto);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote(
                    "Error al listar trabajadores.",
                    ex
            );
        }
    }

    @Override
    public TrabajadorDTO buscarTrabajadorPorId(int trabajadorId)
            throws RemoteException {
        try {
            return trabajadorDAO.buscarPorId(trabajadorId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote(
                    "Error al buscar trabajador.",
                    ex
            );
        }
    }

    @Override
    public int obtenerTrabajadorIdPorUsuarioId(int usuarioId)
            throws RemoteException {
        try {
            return trabajadorDAO.obtenerTrabajadorIdPorUsuarioId(usuarioId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote(
                    "Error al obtener el trabajador asociado al usuario.",
                    ex
            );
        }
    }
}