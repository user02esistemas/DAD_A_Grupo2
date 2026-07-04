package security;

import java.util.ArrayList;
import java.util.List;

/** Datos minimos extraidos de un JWT valido para autorizar solicitudes. */
public class AuthContext {

    private int usuarioId;
    private String nombreUsuario;
    private List<String> permisos = new ArrayList<String>();

    public AuthContext() {
    }

    public AuthContext(int usuarioId, String nombreUsuario) {
        this.usuarioId = usuarioId;
        this.nombreUsuario = nombreUsuario;
    }

    public AuthContext(int usuarioId, String nombreUsuario, List<String> permisos) {
        this.usuarioId = usuarioId;
        this.nombreUsuario = nombreUsuario;
        this.permisos = permisos;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public List<String> getPermisos() {
        return permisos;
    }

    public void setPermisos(List<String> permisos) {
        this.permisos = permisos;
    }

    /** Indica si el token autenticado contiene el permiso requerido. */
    public boolean tienePermiso(String permiso) {
        return permisos != null && permisos.contains(permiso);
    }
}
