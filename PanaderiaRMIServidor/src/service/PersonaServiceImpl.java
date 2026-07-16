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
 * Implementacion base de personas para que el servidor publique el contrato
 * completo.
 */
public class PersonaServiceImpl extends UnicastRemoteObject implements IPersonaService {

    private static final long serialVersionUID = 1L;
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final TrabajadorDAO trabajadorDAO = new TrabajadorDAO();

    public PersonaServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public List<ClienteDTO> listarClientes(String texto) throws RemoteException {
        try {
            return clienteDAO.listar(texto);
        } catch (SQLException ex) {
            // Imprime el error real completo en la consola del SERVIDOR RMI para que tú lo veas:
            System.err.println("=== ERROR EN DAO AL LISTAR CLIENTES ===");
            ex.printStackTrace();
            // Envía a la API REST un mensaje simple para evitar el ClassNotFoundException:
            throw new RemoteException("Error en la base de datos al listar clientes: " + ex.getMessage());
        } catch (Exception ex) {
            throw new RemoteException("Error inesperado: " + ex.getMessage());
        }
    }

    @Override
    public ClienteDTO buscarClientePorId(int clienteId) throws RemoteException {
        try {
            return clienteDAO.buscarPorId(clienteId);
        } catch (SQLException ex) {
            System.err.println("=== ERROR EN DAO AL BUSCAR CLIENTE ===");
            ex.printStackTrace();
            throw new RemoteException("Error en la base de datos al buscar cliente: " + ex.getMessage());
        }
    }

    @Override
    public ClienteDTO registrarCliente(ClienteDTO cliente) throws RemoteException {
        try {
            return clienteDAO.registrar(cliente);
        } catch (SQLException ex) {
            System.err.println("=== ERROR EN DAO AL REGISTRAR CLIENTE ===");
            ex.printStackTrace();
            throw new RemoteException("Error en la base de datos al registrar cliente: " + ex.getMessage());
        }
    }

    @Override
    public ClienteDTO actualizarCliente(ClienteDTO cliente) throws RemoteException {
        try {
            return clienteDAO.actualizar(cliente);
        } catch (SQLException ex) {
            System.err.println("=== ERROR EN DAO AL ACTUALIZAR CLIENTE ===");
            ex.printStackTrace();
            throw new RemoteException("Error en la base de datos al actualizar cliente: " + ex.getMessage());
        }
    }

    @Override
    public boolean eliminarCliente(int clienteId) throws RemoteException {
        try {
            return clienteDAO.eliminar(clienteId);
        } catch (SQLException ex) {
            System.err.println("=== ERROR EN DAO AL ELIMINAR CLIENTE ===");
            ex.printStackTrace();
            throw new RemoteException("Error en la base de datos al eliminar cliente: " + ex.getMessage());
        }
    }

    @Override
    public List<TrabajadorDTO> listarTrabajadores(String texto) throws RemoteException {
        try {
            return trabajadorDAO.listar(texto);
        } catch (SQLException ex) {
            System.err.println("=== ERROR EN DAO AL LISTAR TRABAJADORES ===");
            ex.printStackTrace();
            throw new RemoteException("Error en la base de datos al listar trabajadores: " + ex.getMessage());
        }
    }

    @Override
    public TrabajadorDTO buscarTrabajadorPorId(int trabajadorId) throws RemoteException {
        try {
            return trabajadorDAO.buscarPorId(trabajadorId);
        } catch (SQLException ex) {
            System.err.println("=== ERROR EN DAO AL BUSCAR TRABAJADOR ===");
            ex.printStackTrace();
            throw new RemoteException("Error en la base de datos al buscar trabajador: " + ex.getMessage());
        }
    }

    @Override
    public int obtenerTrabajadorIdPorUsuarioId(int usuarioId) throws RemoteException {
        try {
            return trabajadorDAO.obtenerTrabajadorIdPorUsuarioId(usuarioId);
        } catch (SQLException ex) {
            throw new RemoteException("Error al obtener trabajador para usuario: " + ex.getMessage());
        }
    }
}
