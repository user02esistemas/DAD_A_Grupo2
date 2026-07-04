package dto.catalogo;

import java.io.Serializable;
import java.util.Date;

/**
 * Representa un tipo de documento de identidad y su longitud esperada.
 * Corresponde a la tabla TipoDocumentos.
 */
public class TipoDocumentoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int tipoDocumentoId;
    private String nombre;
    private int longitud;
    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;

    public TipoDocumentoDTO() {
    }

    public TipoDocumentoDTO(int tipoDocumentoId, String nombre, int longitud) {
        this.tipoDocumentoId = tipoDocumentoId;
        this.nombre = nombre;
        this.longitud = longitud;
    }

    public int getTipoDocumentoId() {
        return tipoDocumentoId;
    }

    public void setTipoDocumentoId(int tipoDocumentoId) {
        this.tipoDocumentoId = tipoDocumentoId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getLongitud() {
        return longitud;
    }

    public void setLongitud(int longitud) {
        this.longitud = longitud;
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
