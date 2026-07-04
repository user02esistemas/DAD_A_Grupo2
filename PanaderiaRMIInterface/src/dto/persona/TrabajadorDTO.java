package dto.persona;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Transporta informacion de trabajadores. En ventas se usa principalmente
 * para identificar al trabajador que registra la operacion.
 */
public class TrabajadorDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int trabajadorId;
    private int personaId;
    private PersonaDTO persona;
    private int cargoId;
    private String cargoNombre;
    private Date fechaInicio;
    private Date fechaFin;
    private BigDecimal salario;
    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;

    public TrabajadorDTO() {
    }

    public TrabajadorDTO(int trabajadorId, int personaId, int cargoId, Date fechaInicio) {
        this.trabajadorId = trabajadorId;
        this.personaId = personaId;
        this.cargoId = cargoId;
        this.fechaInicio = fechaInicio;
    }

    public int getTrabajadorId() {
        return trabajadorId;
    }

    public void setTrabajadorId(int trabajadorId) {
        this.trabajadorId = trabajadorId;
    }

    public int getPersonaId() {
        return personaId;
    }

    public void setPersonaId(int personaId) {
        this.personaId = personaId;
    }

    public PersonaDTO getPersona() {
        return persona;
    }

    public void setPersona(PersonaDTO persona) {
        this.persona = persona;
    }

    public int getCargoId() {
        return cargoId;
    }

    public void setCargoId(int cargoId) {
        this.cargoId = cargoId;
    }

    public String getCargoNombre() {
        return cargoNombre;
    }

    public void setCargoNombre(String cargoNombre) {
        this.cargoNombre = cargoNombre;
    }

    public Date getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(Date fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Date getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(Date fechaFin) {
        this.fechaFin = fechaFin;
    }

    public BigDecimal getSalario() {
        return salario;
    }

    public void setSalario(BigDecimal salario) {
        this.salario = salario;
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
