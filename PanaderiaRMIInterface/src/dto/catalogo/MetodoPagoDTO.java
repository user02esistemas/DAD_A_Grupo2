package dto.catalogo;

import java.io.Serializable;
import java.util.Date;

/**
 * Transporta un metodo de pago disponible para registrar ventas.
 * Corresponde a la tabla MetodosPago.
 */
public class MetodoPagoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int metodoPagoId;
    private String nombre;
    private boolean afectaCaja = true;
    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;

    public MetodoPagoDTO() {
    }

    public MetodoPagoDTO(int metodoPagoId, String nombre) {
        this.metodoPagoId = metodoPagoId;
        this.nombre = nombre;
    }

    public int getMetodoPagoId() {
        return metodoPagoId;
    }

    public void setMetodoPagoId(int metodoPagoId) {
        this.metodoPagoId = metodoPagoId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public boolean isAfectaCaja() {
        return afectaCaja;
    }

    public void setAfectaCaja(boolean afectaCaja) {
        this.afectaCaja = afectaCaja;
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
