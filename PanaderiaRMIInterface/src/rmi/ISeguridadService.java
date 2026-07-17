package rmi;

import dto.common.PageDTO;
import dto.seguridad.LoginDTO;
import dto.seguridad.PermisoDTO;
import dto.seguridad.RolDTO;
import dto.seguridad.SesionDTO;
import dto.seguridad.UsuarioDTO;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * Contrato RMI de seguridad. Valida credenciales contra la base y devuelve
 * roles/permisos; la generacion y validacion de JWT queda en la API REST.
 */
public interface ISeguridadService extends Remote {

    /** Valida credenciales y devuelve usuario, roles y permisos si son correctas. */
    SesionDTO login(LoginDTO login) throws RemoteException;

    /** Busca un usuario por nombre de usuario. */
    UsuarioDTO buscarUsuarioPorNombre(String nombreUsuario) throws RemoteException;

    /** Lista permisos efectivos asociados a un usuario. */
    List<PermisoDTO> listarPermisosPorUsuario(int usuarioId) throws RemoteException;

    /** Lista roles asignados a un usuario. */
    List<RolDTO> listarRolesPorUsuario(int usuarioId) throws RemoteException;

    /** Lista usuarios para administracion web. */
    List<UsuarioDTO> listarUsuarios(String texto) throws RemoteException;

    /** Lista roles disponibles para administracion. */
    List<RolDTO> listarRoles() throws RemoteException;

    PageDTO listarUsuariosPaginado(String texto, String estado, int page, int size, String sort, String dir)
            throws RemoteException;

    UsuarioDTO buscarUsuarioPorId(int usuarioId) throws RemoteException;

    UsuarioDTO registrarUsuario(UsuarioDTO usuario) throws RemoteException;

    UsuarioDTO actualizarUsuario(UsuarioDTO usuario) throws RemoteException;

    boolean desactivarUsuario(int usuarioId) throws RemoteException;

    boolean activarUsuario(int usuarioId) throws RemoteException;

    PageDTO listarRolesPaginado(String texto, String estado, int page, int size, String sort, String dir)
            throws RemoteException;

    RolDTO buscarRolPorId(int rolId) throws RemoteException;

    RolDTO registrarRol(RolDTO rol) throws RemoteException;

    RolDTO actualizarRol(RolDTO rol) throws RemoteException;

    boolean desactivarRol(int rolId) throws RemoteException;

    boolean activarRol(int rolId) throws RemoteException;

    List<PermisoDTO> listarPermisosPorRol(int rolId) throws RemoteException;

    PageDTO listarPermisosPaginado(String texto, String estado, int page, int size, String sort, String dir)
            throws RemoteException;

    PageDTO listarPersonasDisponibles(String tipo, String texto, int page, int size, String sort, String dir)
            throws RemoteException;
}
