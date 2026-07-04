package dto.persona;

import java.io.Serializable;
import java.util.Date;

/**
 * Transporta un cliente y sus datos personales asociados. Se usa para ventas
 * web, venta movil rapida y mantenimiento de clientes.
 */
public class ClienteDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int clienteId;
    private int personaId;
    private PersonaDTO persona;
    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;

    public ClienteDTO() {
    }

    public ClienteDTO(int clienteId, int personaId) {
        this.clienteId = clienteId;
        this.personaId = personaId;
    }

    public int getClienteId() {
        return clienteId;
    }

    public void setClienteId(int clienteId) {
        this.clienteId = clienteId;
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
