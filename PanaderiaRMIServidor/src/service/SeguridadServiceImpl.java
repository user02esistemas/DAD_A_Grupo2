package service;

import dao.seguridad.PermisoDAO;
import dao.seguridad.RolDAO;
import dao.seguridad.UsuarioDAO;
import dto.seguridad.LoginDTO;
import dto.seguridad.PermisoDTO;
import dto.seguridad.RolDTO;
import dto.seguridad.SesionDTO;
import dto.seguridad.UsuarioDTO;
import java.nio.charset.StandardCharsets;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.util.List;
import rmi.ISeguridadService;

/**
 * Implementacion remota de seguridad. Valida credenciales SHA-256 y devuelve
 * informacion de sesion; la API REST sera responsable de crear el JWT.
 */
public class SeguridadServiceImpl extends UnicastRemoteObject implements ISeguridadService {

    private static final long serialVersionUID = 1L;
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final RolDAO rolDAO = new RolDAO();
    private final PermisoDAO permisoDAO = new PermisoDAO();

    public SeguridadServiceImpl() throws RemoteException {
        super();
    }

    public SesionDTO login(LoginDTO login) throws RemoteException {
        if (login == null || login.getNombreUsuario() == null || login.getPassword() == null) {
            return null;
        }

        try {
            UsuarioDTO usuario = usuarioDAO.buscarPorNombreUsuario(login.getNombreUsuario());

            if (usuario == null) {
                System.out.println("DEBUG: Usuario no existe -> " + login.getNombreUsuario());
                return null;
            }

            String hashIngresado = sha256(login.getPassword());

            // Log para ver qué está pasando realmente
            System.out.println("DEBUG: Hash calculado: " + hashIngresado);
            System.out.println("DEBUG: Hash en BD:     " + usuario.getPasswordHash());

            if (!hashIngresado.equalsIgnoreCase(usuario.getPasswordHash())) {
                System.out.println("DEBUG: Los hashes no coinciden.");
                return null;
            }

            List<RolDTO> roles = rolDAO.listarPorUsuario(usuario.getUsuarioId());
            List<PermisoDTO> permisos = permisoDAO.listarPorUsuario(usuario.getUsuarioId());

            usuario.setRoles(roles);
            usuario.setPasswordHash(null); // Limpiamos el hash antes de enviarlo

            SesionDTO sesion = new SesionDTO(usuario);
            sesion.setRoles(roles);
            sesion.setPermisos(permisos);
            return sesion;
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al validar credenciales.", ex);
        }
    }

    public UsuarioDTO buscarUsuarioPorNombre(String nombreUsuario) throws RemoteException {
        try {
            UsuarioDTO usuario = usuarioDAO.buscarPorNombreUsuario(nombreUsuario);
            if (usuario != null) {
                usuario.setPasswordHash(null);
            }
            return usuario;
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al buscar usuario.", ex);
        }
    }

    public List<PermisoDTO> listarPermisosPorUsuario(int usuarioId) throws RemoteException {
        try {
            return permisoDAO.listarPorUsuario(usuarioId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar permisos por usuario.", ex);
        }
    }

    public List<RolDTO> listarRolesPorUsuario(int usuarioId) throws RemoteException {
        try {
            return rolDAO.listarPorUsuario(usuarioId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar roles por usuario.", ex);
        }
    }

    public List<UsuarioDTO> listarUsuarios(String texto) throws RemoteException {
        try {
            List<UsuarioDTO> usuarios = usuarioDAO.listar(texto);
            for (UsuarioDTO usuario : usuarios) {
                usuario.setPasswordHash(null);
            }
            return usuarios;
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar usuarios.", ex);
        }
    }

    public List<RolDTO> listarRoles() throws RemoteException {
        try {
            return rolDAO.listar();
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar roles.", ex);
        }
    }

    private String sha256(String texto) throws RemoteException {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(texto.getBytes(StandardCharsets.UTF_8));
            StringBuilder resultado = new StringBuilder();
            for (byte b : hash) {
                resultado.append(String.format("%02x", b));
            }
            return resultado.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw RemoteExceptionUtil.remote("No se pudo calcular SHA-256.", ex);
        }
    }
}
