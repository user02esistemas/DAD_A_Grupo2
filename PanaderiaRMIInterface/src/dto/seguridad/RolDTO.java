package dto.seguridad;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Representa un rol de usuario y, cuando sea necesario, sus permisos asociados.
 * Corresponde a Roles y se relaciona con Permisos mediante RolPermiso.
 */
public class RolDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int rolId;
    private String nombre;
    private String descripcion;
    private List<PermisoDTO> permisos = new ArrayList<PermisoDTO>();
    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;

    public RolDTO() {
    }

    public RolDTO(int rolId, String nombre) {
        this.rolId = rolId;
        this.nombre = nombre;
    }

    public int getRolId() {
        return rolId;
    }

    public void setRolId(int rolId) {
        this.rolId = rolId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public List<PermisoDTO> getPermisos() {
        return permisos;
    }

    public void setPermisos(List<PermisoDTO> permisos) {
        this.permisos = permisos;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Date getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(Date deletedAt) {
        this.deletedAt = deletedAt;
    }
}
