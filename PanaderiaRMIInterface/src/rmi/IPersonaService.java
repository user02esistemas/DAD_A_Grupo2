package rmi;

import dto.persona.ClienteDTO;
import dto.persona.TrabajadorDTO;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * Contrato RMI para personas del negocio. Expone clientes para ventas y
 * trabajadores para seguridad, auditoria y registro de operaciones.
 */
public interface IPersonaService extends Remote {

    /** Lista clientes activos filtrando por nombre, apellido o documento. */
    List<ClienteDTO> listarClientes(String texto) throws RemoteException;

    /** Busca un cliente por su identificador. */
    ClienteDTO buscarClientePorId(int clienteId) throws RemoteException;

    /** Registra un cliente junto con sus datos personales. */
    ClienteDTO registrarCliente(ClienteDTO cliente) throws RemoteException;
    
    /** Actualiza datos personales y datos propios del cliente. */
    ClienteDTO actualizarCliente(ClienteDTO cliente) throws RemoteException;

    /** Elimina o desactiva un cliente segun la regla definida en servidor. */
    boolean eliminarCliente(int clienteId) throws RemoteException;

    /** Lista trabajadores activos para administracion y ventas. */
    List<TrabajadorDTO> listarTrabajadores(String texto) throws RemoteException;

    /** Busca un trabajador por su identificador. */
    TrabajadorDTO buscarTrabajadorPorId(int trabajadorId) throws RemoteException;
    
    int obtenerTrabajadorIdPorUsuarioId(int usuarioId) throws RemoteException;
}
