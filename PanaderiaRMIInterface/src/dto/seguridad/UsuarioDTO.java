package dto.seguridad;

import dto.persona.PersonaDTO;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Transporta informacion de usuario sin exponer la contrasena en texto plano.
 * PasswordHash existe para operaciones administrativas internas, no para login.
 */
public class UsuarioDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int usuarioId;
    private int personaId;
    private PersonaDTO persona;
    private String nombreUsuario;
    private String passwordHash;
    private String foto;
    private int intentosFallidos;
    private Date bloqueoHasta;
    private List<RolDTO> roles = new ArrayList<RolDTO>();
    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;

    public UsuarioDTO() {
    }

    public UsuarioDTO(int usuarioId, int personaId, String nombreUsuario) {
        this.usuarioId = usuarioId;
        this.personaId = personaId;
        this.nombreUsuario = nombreUsuario;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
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

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getFoto() {
        return foto;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }

    public int getIntentosFallidos() {
        return intentosFallidos;
    }

    public void setIntentosFallidos(int intentosFallidos) {
        this.intentosFallidos = intentosFallidos;
    }

    public Date getBloqueoHasta() {
        return bloqueoHasta;
    }

    public void setBloqueoHasta(Date bloqueoHasta) {
        this.bloqueoHasta = bloqueoHasta;
    }

    public List<RolDTO> getRoles() {
        return roles;
    }

    public void setRoles(List<RolDTO> roles) {
        this.roles = roles;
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
