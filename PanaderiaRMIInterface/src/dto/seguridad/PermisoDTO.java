package dto.seguridad;

import java.io.Serializable;
import java.util.Date;

/**
 * Permiso funcional asignable a roles. La API usara estos permisos para
 * decidir si un endpoint protegido debe responder 200, 401 o 403.
 */
public class PermisoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int permisoId;
    private String nombre;
    private String descripcion;
    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;

    public PermisoDTO() {
    }

    public PermisoDTO(int permisoId, String nombre) {
        this.permisoId = permisoId;
        this.nombre = nombre;
    }

    public int getPermisoId() {
        return permisoId;
    }

    public void setPermisoId(int permisoId) {
        this.permisoId = permisoId;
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
