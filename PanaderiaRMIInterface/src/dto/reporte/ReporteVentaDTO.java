package dto.reporte;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Fila resumida para reportes de ventas por fecha, usuario, cliente o producto.
 */
public class ReporteVentaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int ventaId;
    private Date fecha;
    private String clienteNombre;
    private String trabajadorNombre;
    private String metodoPagoNombre;
    private String comprobanteNombre;
    private BigDecimal montoTotal;

    public ReporteVentaDTO() {
    }

    public int getVentaId() {
        return ventaId;
    }

    public void setVentaId(int ventaId) {
        this.ventaId = ventaId;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public String getClienteNombre() {
        return clienteNombre;
    }

    public void setClienteNombre(String clienteNombre) {
        this.clienteNombre = clienteNombre;
    }

    public String getTrabajadorNombre() {
        return trabajadorNombre;
    }

    public void setTrabajadorNombre(String trabajadorNombre) {
        this.trabajadorNombre = trabajadorNombre;
    }

    public String getMetodoPagoNombre() {
        return metodoPagoNombre;
    }

    public void setMetodoPagoNombre(String metodoPagoNombre) {
        this.metodoPagoNombre = metodoPagoNombre;
    }

    public String getComprobanteNombre() {
        return comprobanteNombre;
    }

    public void setComprobanteNombre(String comprobanteNombre) {
        this.comprobanteNombre = comprobanteNombre;
    }

    public BigDecimal getMontoTotal() {
        return montoTotal;
    }

    public void setMontoTotal(BigDecimal montoTotal) {
        this.montoTotal = montoTotal;
    }
    
    public ReporteVentaDTO(Date fecha, BigDecimal total) {
        this.fecha = fecha;
        this.montoTotal = montoTotal;
    }
    
}
