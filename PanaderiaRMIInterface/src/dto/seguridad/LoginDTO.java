package dto.seguridad;

import java.io.Serializable;

/**
 * Credenciales enviadas desde la API REST al servicio RMI de seguridad.
 * La API recibe HTTP/JSON, pero RMI valida contra usuarios de la base de datos.
 */
public class LoginDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nombreUsuario;
    private String password;

    public LoginDTO() {
    }

    public LoginDTO(String nombreUsuario, String password) {
        this.nombreUsuario = nombreUsuario;
        this.password = password;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
