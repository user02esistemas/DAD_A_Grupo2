package dto.catalogo;

import java.io.Serializable;
import java.util.Date;

/**
 * Transporta los cargos laborales usados por trabajadores del sistema.
 * Corresponde a la tabla Cargos.
 */
public class CargoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int cargoId;
    private String nombre;
    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;

    public CargoDTO() {
    }

    public CargoDTO(int cargoId, String nombre) {
        this.cargoId = cargoId;
        this.nombre = nombre;
    }

    public int getCargoId() {
        return cargoId;
    }

    public void setCargoId(int cargoId) {
        this.cargoId = cargoId;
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
