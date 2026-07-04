package dto.seguridad;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Resultado de una autenticacion correcta. RMI devuelve usuario, roles y
 * permisos; la API REST puede completar el token JWT antes de responder HTTP.
 */
public class SesionDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private UsuarioDTO usuario;
    private List<RolDTO> roles = new ArrayList<RolDTO>();
    private List<PermisoDTO> permisos = new ArrayList<PermisoDTO>();
    private String token;
    private long expiraEnSegundos;

    public SesionDTO() {
    }

    public SesionDTO(UsuarioDTO usuario) {
        this.usuario = usuario;
    }

    public UsuarioDTO getUsuario() {
        return usuario;
    }

    public void setUsuario(UsuarioDTO usuario) {
        this.usuario = usuario;
    }

    public List<RolDTO> getRoles() {
        return roles;
    }

    public void setRoles(List<RolDTO> roles) {
        this.roles = roles;
    }

    public List<PermisoDTO> getPermisos() {
        return permisos;
    }

    public void setPermisos(List<PermisoDTO> permisos) {
        this.permisos = permisos;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public long getExpiraEnSegundos() {
        return expiraEnSegundos;
    }

    public void setExpiraEnSegundos(long expiraEnSegundos) {
        this.expiraEnSegundos = expiraEnSegundos;
    }
}
