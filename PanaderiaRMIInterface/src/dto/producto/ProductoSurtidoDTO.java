package dto.producto;

import java.io.Serializable;
import java.util.Date;

/**
 * DTO para transportar la relacion muchos a muchos entre Productos y Surtidos.
 * Corresponde a la tabla ProductosPorSurtido.
 */
public class ProductoSurtidoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int productoId;
    private int surtidoId;
    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;

    public ProductoSurtidoDTO() {
    }

    public ProductoSurtidoDTO(int productoId, int surtidoId) {
        this.productoId = productoId;
        this.surtidoId = surtidoId;
    }

    public int getProductoId() {
        return productoId;
    }

    public void setProductoId(int productoId) {
        this.productoId = productoId;
    }

    public int getSurtidoId() {
        return surtidoId;
    }

    public void setSurtidoId(int surtidoId) {
        this.surtidoId = surtidoId;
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
