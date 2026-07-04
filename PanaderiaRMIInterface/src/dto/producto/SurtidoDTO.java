package dto.producto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Representa un surtido o agrupacion de productos. Puede transportar los ids
 * de productos asociados para operaciones de consulta o mantenimiento.
 */
public class SurtidoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int surtidoId;
    private String nombre;
    private int cantidadItems;
    private List<Integer> productoIds = new ArrayList<Integer>();
    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;

    public SurtidoDTO() {
    }

    public SurtidoDTO(int surtidoId, String nombre, int cantidadItems) {
        this.surtidoId = surtidoId;
        this.nombre = nombre;
        this.cantidadItems = cantidadItems;
    }

    public int getSurtidoId() {
        return surtidoId;
    }

    public void setSurtidoId(int surtidoId) {
        this.surtidoId = surtidoId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getCantidadItems() {
        return cantidadItems;
    }

    public void setCantidadItems(int cantidadItems) {
        this.cantidadItems = cantidadItems;
    }

    public List<Integer> getProductoIds() {
        return productoIds;
    }

    public void setProductoIds(List<Integer> productoIds) {
        this.productoIds = productoIds;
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
