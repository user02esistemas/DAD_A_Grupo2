package dto.catalogo;

import java.io.Serializable;
import java.util.Date;

/**
 * Representa una unidad de medida usada por productos, por ejemplo unidad,
 * kilo o gramo. Corresponde a la tabla UnidadesMedida.
 */
public class UnidadMedidaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int unidadMedidaId;
    private String nombre;
    private String abreviatura;
    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;

    public UnidadMedidaDTO() {
    }

    public UnidadMedidaDTO(int unidadMedidaId, String nombre, String abreviatura) {
        this.unidadMedidaId = unidadMedidaId;
        this.nombre = nombre;
        this.abreviatura = abreviatura;
    }

    public int getUnidadMedidaId() {
        return unidadMedidaId;
    }

    public void setUnidadMedidaId(int unidadMedidaId) {
        this.unidadMedidaId = unidadMedidaId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getAbreviatura() {
        return abreviatura;
    }

    public void setAbreviatura(String abreviatura) {
        this.abreviatura = abreviatura;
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
