package dto.caja;

import java.io.Serializable;
import java.util.Date;

/**
 * DTO de caja fisica o logica disponible para operaciones de venta.
 */
public class CajaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int cajaId;
    private String nombre;
    private String descripcion;
    private boolean activa;
    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;

    public CajaDTO() {
    }

    public CajaDTO(int cajaId, String nombre) {
        this.cajaId = cajaId;
        this.nombre = nombre;
    }

    public int getCajaId() {
        return cajaId;
    }

    public void setCajaId(int cajaId) {
        this.cajaId = cajaId;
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

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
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
