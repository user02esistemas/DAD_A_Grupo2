package dto.catalogo;

import java.io.Serializable;

/**
 * Define el nombre comercial de un precio, por ejemplo precio unitario,
 * mayorista o promocional. Corresponde a la tabla NombrePrecios.
 */
public class NombrePrecioDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int nombreId;
    private String nombre;

    public NombrePrecioDTO() {
    }

    public NombrePrecioDTO(int nombreId, String nombre) {
        this.nombreId = nombreId;
        this.nombre = nombre;
    }

    public int getNombreId() {
        return nombreId;
    }

    public void setNombreId(int nombreId) {
        this.nombreId = nombreId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
