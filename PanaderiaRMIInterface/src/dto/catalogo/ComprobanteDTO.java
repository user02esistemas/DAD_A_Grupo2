package dto.catalogo;

import java.io.Serializable;
import java.util.Date;

/**
 * Define el tipo de comprobante usado en una venta, como boleta o factura.
 * Corresponde a la tabla Comprobantes.
 */
public class ComprobanteDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int comprobanteId;
    private String nombre;
    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;

    public ComprobanteDTO() {
    }

    public ComprobanteDTO(int comprobanteId, String nombre) {
        this.comprobanteId = comprobanteId;
        this.nombre = nombre;
    }

    public int getComprobanteId() {
        return comprobanteId;
    }

    public void setComprobanteId(int comprobanteId) {
        this.comprobanteId = comprobanteId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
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
