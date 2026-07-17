package rmi;

import dto.persona.ClienteDTO;
import dto.persona.TrabajadorDTO;
import dto.common.PageDTO;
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

    /** Lista trabajadores con filtros administrativos, estado y paginacion. */
    PageDTO listarTrabajadoresPaginado(String texto, Integer cargoId, String estado,
            int page, int size, String sort, String dir) throws RemoteException;

    /** Busca un trabajador por su identificador. */
    TrabajadorDTO buscarTrabajadorPorId(int trabajadorId) throws RemoteException;

    /** Registra los datos de persona y su relacion laboral en una transaccion. */
    TrabajadorDTO registrarTrabajador(TrabajadorDTO trabajador) throws RemoteException;

    /** Actualiza los datos personales y laborales de un trabajador activo. */
    TrabajadorDTO actualizarTrabajador(TrabajadorDTO trabajador) throws RemoteException;

    /** Desactiva logicamente la relacion laboral sin afectar a la persona. */
    boolean desactivarTrabajador(int trabajadorId) throws RemoteException;

    /** Reactiva una relacion laboral previamente desactivada. */
    boolean activarTrabajador(int trabajadorId) throws RemoteException;
    
    int obtenerTrabajadorIdPorUsuarioId(int usuarioId) throws RemoteException;
}
