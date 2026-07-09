package dto.caja;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * DTO de movimientos monetarios generados dentro de una sesion de caja.
 */
public class MovimientoCajaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int movimientoCajaId;
    private int sesionCajaId;
    private Integer ventaId;
    private int metodoPagoId;
    private String metodoPagoNombre;
    private int usuarioId;
    private String usuarioNombre;
    private String tipoMovimiento;
    private BigDecimal monto;
    private String descripcion;
    private Date fecha;
    private String estado;
    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;

    public MovimientoCajaDTO() {
    }

    public MovimientoCajaDTO(int sesionCajaId, int metodoPagoId, int usuarioId, String tipoMovimiento, BigDecimal monto) {
        this.sesionCajaId = sesionCajaId;
        this.metodoPagoId = metodoPagoId;
        this.usuarioId = usuarioId;
        this.tipoMovimiento = tipoMovimiento;
        this.monto = monto;
    }

    public int getMovimientoCajaId() {
        return movimientoCajaId;
    }

    public void setMovimientoCajaId(int movimientoCajaId) {
        this.movimientoCajaId = movimientoCajaId;
    }

    public int getSesionCajaId() {
        return sesionCajaId;
    }

    public void setSesionCajaId(int sesionCajaId) {
        this.sesionCajaId = sesionCajaId;
    }

    public Integer getVentaId() {
        return ventaId;
    }

    public void setVentaId(Integer ventaId) {
        this.ventaId = ventaId;
    }

    public int getMetodoPagoId() {
        return metodoPagoId;
    }

    public void setMetodoPagoId(int metodoPagoId) {
        this.metodoPagoId = metodoPagoId;
    }

    public String getMetodoPagoNombre() {
        return metodoPagoNombre;
    }

    public void setMetodoPagoNombre(String metodoPagoNombre) {
        this.metodoPagoNombre = metodoPagoNombre;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getUsuarioNombre() {
        return usuarioNombre;
    }

    public void setUsuarioNombre(String usuarioNombre) {
        this.usuarioNombre = usuarioNombre;
    }

    public String getTipoMovimiento() {
        return tipoMovimiento;
    }

    public void setTipoMovimiento(String tipoMovimiento) {
        this.tipoMovimiento = tipoMovimiento;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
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
