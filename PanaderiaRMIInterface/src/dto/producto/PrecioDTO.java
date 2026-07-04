package dto.producto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Transporta un precio asociado a un producto. El campo nombreId referencia
 * el catalogo NombrePrecios y permite manejar varios tipos de precio.
 */
public class PrecioDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int precioId;
    private int productoId;
    private int nombreId;
    private String nombrePrecio;
    private BigDecimal precio;
    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;

    public PrecioDTO() {
    }

    public PrecioDTO(int precioId, int productoId, int nombreId, BigDecimal precio) {
        this.precioId = precioId;
        this.productoId = productoId;
        this.nombreId = nombreId;
        this.precio = precio;
    }

    public int getPrecioId() {
        return precioId;
    }

    public void setPrecioId(int precioId) {
        this.precioId = precioId;
    }

    public int getProductoId() {
        return productoId;
    }

    public void setProductoId(int productoId) {
        this.productoId = productoId;
    }

    public int getNombreId() {
        return nombreId;
    }

    public void setNombreId(int nombreId) {
        this.nombreId = nombreId;
    }

    public String getNombrePrecio() {
        return nombrePrecio;
    }

    public void setNombrePrecio(String nombrePrecio) {
        this.nombrePrecio = nombrePrecio;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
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
