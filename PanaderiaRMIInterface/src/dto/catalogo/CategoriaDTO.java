package dto.catalogo;

import java.io.Serializable;
import java.util.Date;

/**
 * Transporta la informacion de una categoria de productos entre la API REST
 * y el servidor RMI. Corresponde a la tabla Categorias.
 */
public class CategoriaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int categoriaId;
    private String nombre;
    private String descripcion;
    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;

    public CategoriaDTO() {
    }

    public CategoriaDTO(int categoriaId, String nombre, String descripcion) {
        this.categoriaId = categoriaId;
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    public int getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(int categoriaId) {
        this.categoriaId = categoriaId;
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
