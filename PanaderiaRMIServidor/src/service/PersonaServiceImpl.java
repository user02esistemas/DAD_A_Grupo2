package service;

import dao.persona.ClienteDAO;
import dao.persona.TrabajadorDAO;
import dto.common.PageDTO;
import dto.persona.ClienteDTO;
import dto.persona.TrabajadorDTO;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.util.List;
import rmi.IPersonaService;
import rmi.ValidationException;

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
    public PageDTO listarTrabajadoresPaginado(String texto, Integer cargoId, String estado,
            int page, int size, String sort, String dir) throws RemoteException {
        try {
            return trabajadorDAO.listarPaginado(texto, cargoId, estado, page, size, sort, dir);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar trabajadores.", ex);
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
    public TrabajadorDTO registrarTrabajador(TrabajadorDTO trabajador) throws RemoteException {
        try {
            return trabajadorDAO.registrar(trabajador);
        } catch (IllegalArgumentException ex) {
            throw new ValidationException(ex.getMessage());
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al registrar trabajador.", ex);
        }
    }

    @Override
    public TrabajadorDTO actualizarTrabajador(TrabajadorDTO trabajador) throws RemoteException {
        try {
            return trabajadorDAO.actualizar(trabajador);
        } catch (IllegalArgumentException ex) {
            throw new ValidationException(ex.getMessage());
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al actualizar trabajador.", ex);
        }
    }

    @Override
    public boolean desactivarTrabajador(int trabajadorId) throws RemoteException {
        try {
            return trabajadorDAO.desactivar(trabajadorId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al desactivar trabajador.", ex);
        }
    }

    @Override
    public boolean activarTrabajador(int trabajadorId) throws RemoteException {
        try {
            return trabajadorDAO.activar(trabajadorId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al activar trabajador.", ex);
        }
    }

    @Override
    public int obtenerTrabajadorIdPorUsuarioId(int usuarioId)
            throws RemoteException {
        try {
            return trabajadorDAO.obtenerTrabajadorIdPorUsuarioId(usuarioId);
        } catch (IllegalArgumentException ex) {
            throw new ValidationException(ex.getMessage());
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote(
                    "Error al obtener el trabajador asociado al usuario.",
                    ex
            );
        }
    }
}
