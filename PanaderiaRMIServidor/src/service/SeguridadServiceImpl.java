package service;

import dao.seguridad.PermisoDAO;
import dao.seguridad.RolDAO;
import dao.seguridad.UsuarioDAO;
import dto.common.PageDTO;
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
import rmi.ValidationException;

/** Implementacion RMI de autenticacion y administracion de seguridad. */
public class SeguridadServiceImpl extends UnicastRemoteObject implements ISeguridadService {

    private static final long serialVersionUID = 1L;
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final RolDAO rolDAO = new RolDAO();
    private final PermisoDAO permisoDAO = new PermisoDAO();

    public SeguridadServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public SesionDTO login(LoginDTO login) throws RemoteException {
        if (login == null || login.getNombreUsuario() == null || login.getPassword() == null) return null;
        try {
            UsuarioDTO usuario = usuarioDAO.buscarPorNombreUsuario(login.getNombreUsuario());
            if (usuario == null || !sha256(login.getPassword()).equalsIgnoreCase(usuario.getPasswordHash())) return null;
            List<RolDTO> roles = rolDAO.listarPorUsuario(usuario.getUsuarioId());
            List<PermisoDTO> permisos = permisoDAO.listarPorUsuario(usuario.getUsuarioId());
            usuario.setRoles(roles);
            usuario.setPasswordHash(null);
            SesionDTO sesion = new SesionDTO(usuario);
            sesion.setRoles(roles);
            sesion.setPermisos(permisos);
            return sesion;
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al validar credenciales.", ex);
        }
    }

    @Override
    public UsuarioDTO buscarUsuarioPorNombre(String nombreUsuario) throws RemoteException {
        try {
            UsuarioDTO usuario = usuarioDAO.buscarPorNombreUsuario(nombreUsuario);
            return completarUsuario(usuario);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al buscar usuario.", ex);
        }
    }

    @Override
    public List<PermisoDTO> listarPermisosPorUsuario(int usuarioId) throws RemoteException {
        try {
            return permisoDAO.listarPorUsuario(usuarioId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar permisos por usuario.", ex);
        }
    }

    @Override
    public List<RolDTO> listarRolesPorUsuario(int usuarioId) throws RemoteException {
        try {
            return rolDAO.listarPorUsuario(usuarioId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar roles por usuario.", ex);
        }
    }

    @Override
    public List<UsuarioDTO> listarUsuarios(String texto) throws RemoteException {
        try {
            return completarUsuarios(usuarioDAO.listar(texto));
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar usuarios.", ex);
        }
    }

    @Override
    public List<RolDTO> listarRoles() throws RemoteException {
        try {
            return completarRoles(rolDAO.listar());
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar roles.", ex);
        }
    }

    @Override
    public PageDTO listarUsuariosPaginado(String texto, String estado, int page, int size, String sort, String dir)
            throws RemoteException {
        try {
            PageDTO resultado = usuarioDAO.listarPaginado(texto, estado, page, size, sort, dir);
            resultado.setItems(completarUsuarios(resultado.getItems()));
            return resultado;
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar usuarios.", ex);
        }
    }

    @Override
    public UsuarioDTO buscarUsuarioPorId(int usuarioId) throws RemoteException {
        try {
            return completarUsuario(usuarioDAO.buscarPorId(usuarioId));
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al buscar usuario.", ex);
        }
    }

    @Override
    public UsuarioDTO registrarUsuario(UsuarioDTO usuario) throws RemoteException {
        try {
            if (usuario == null || isBlank(usuario.getPasswordHash())) {
                throw new IllegalArgumentException("La contraseña es obligatoria al crear el usuario.");
            }
            validarLongitudPassword(usuario.getPasswordHash());
            usuario.setPasswordHash(sha256(usuario.getPasswordHash()));
            return completarUsuario(usuarioDAO.registrar(usuario));
        } catch (IllegalArgumentException ex) {
            throw new ValidationException(ex.getMessage());
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al registrar usuario.", ex);
        }
    }

    @Override
    public UsuarioDTO actualizarUsuario(UsuarioDTO usuario) throws RemoteException {
        try {
            if (usuario != null && !isBlank(usuario.getPasswordHash())) {
                validarLongitudPassword(usuario.getPasswordHash());
                usuario.setPasswordHash(sha256(usuario.getPasswordHash()));
            }
            return completarUsuario(usuarioDAO.actualizar(usuario));
        } catch (IllegalArgumentException ex) {
            throw new ValidationException(ex.getMessage());
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al actualizar usuario.", ex);
        }
    }

    @Override
    public boolean desactivarUsuario(int usuarioId) throws RemoteException {
        try {
            return usuarioDAO.desactivar(usuarioId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al desactivar usuario.", ex);
        }
    }

    @Override
    public boolean activarUsuario(int usuarioId) throws RemoteException {
        try {
            return usuarioDAO.activar(usuarioId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al activar usuario.", ex);
        }
    }

    @Override
    public PageDTO listarRolesPaginado(String texto, String estado, int page, int size, String sort, String dir)
            throws RemoteException {
        try {
            PageDTO resultado = rolDAO.listarPaginado(texto, estado, page, size, sort, dir);
            resultado.setItems(completarRoles(resultado.getItems()));
            return resultado;
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar roles.", ex);
        }
    }

    @Override
    public RolDTO buscarRolPorId(int rolId) throws RemoteException {
        try {
            return completarRol(rolDAO.buscarPorId(rolId));
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al buscar rol.", ex);
        }
    }

    @Override
    public RolDTO registrarRol(RolDTO rol) throws RemoteException {
        try {
            return completarRol(rolDAO.registrar(rol));
        } catch (IllegalArgumentException ex) {
            throw new ValidationException(ex.getMessage());
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al registrar rol.", ex);
        }
    }

    @Override
    public RolDTO actualizarRol(RolDTO rol) throws RemoteException {
        try {
            return completarRol(rolDAO.actualizar(rol));
        } catch (IllegalArgumentException ex) {
            throw new ValidationException(ex.getMessage());
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al actualizar rol.", ex);
        }
    }

    @Override
    public boolean desactivarRol(int rolId) throws RemoteException {
        try {
            return rolDAO.desactivar(rolId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al desactivar rol.", ex);
        }
    }

    @Override
    public boolean activarRol(int rolId) throws RemoteException {
        try {
            return rolDAO.activar(rolId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al activar rol.", ex);
        }
    }

    @Override
    public List<PermisoDTO> listarPermisosPorRol(int rolId) throws RemoteException {
        try {
            return permisoDAO.listarPorRol(rolId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar permisos por rol.", ex);
        }
    }

    @Override
    public PageDTO listarPermisosPaginado(String texto, String estado, int page, int size, String sort, String dir)
            throws RemoteException {
        try {
            return permisoDAO.listarPaginado(texto, estado, page, size, sort, dir);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar permisos.", ex);
        }
    }

    @Override
    public PageDTO listarPersonasDisponibles(String tipo, String texto, int page, int size, String sort, String dir)
            throws RemoteException {
        try {
            return usuarioDAO.listarPersonasDisponibles(tipo, texto, page, size, sort, dir);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar personas disponibles.", ex);
        }
    }

    private UsuarioDTO completarUsuario(UsuarioDTO usuario) throws SQLException {
        if (usuario == null) return null;
        usuario.setRoles(rolDAO.listarPorUsuario(usuario.getUsuarioId()));
        usuario.setPasswordHash(null);
        return usuario;
    }

    private List<UsuarioDTO> completarUsuarios(List<UsuarioDTO> usuarios) throws SQLException {
        for (UsuarioDTO usuario : usuarios) completarUsuario(usuario);
        return usuarios;
    }

    private RolDTO completarRol(RolDTO rol) throws SQLException {
        if (rol == null) return null;
        rol.setPermisos(permisoDAO.listarPorRol(rol.getRolId()));
        return rol;
    }

    private List<RolDTO> completarRoles(List<RolDTO> roles) throws SQLException {
        for (RolDTO rol : roles) completarRol(rol);
        return roles;
    }

    private boolean isBlank(String texto) {
        return texto == null || texto.trim().length() == 0;
    }

    private void validarLongitudPassword(String password) {
        if (password.length() < 8) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres.");
        }
    }

    private String sha256(String texto) throws RemoteException {
        if (texto == null) throw new IllegalArgumentException("La contraseña es obligatoria.");
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(texto.getBytes(StandardCharsets.UTF_8));
            StringBuilder resultado = new StringBuilder();
            for (byte b : hash) resultado.append(String.format("%02x", b));
            return resultado.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw RemoteExceptionUtil.remote("No se pudo calcular SHA-256.", ex);
        }
    }
}
