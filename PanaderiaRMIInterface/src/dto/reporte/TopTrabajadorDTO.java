package dto.reporte;

import java.io.Serializable;
import java.math.BigDecimal;

/** Trabajador ordenado por ventas registradas en el periodo del dashboard. */
public class TopTrabajadorDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int trabajadorId;
    private String nombreTrabajador;
    private int ventasRegistradas;
    private BigDecimal montoTotal;

    public int getTrabajadorId() {
        return trabajadorId;
    }

    public void setTrabajadorId(int trabajadorId) {
        this.trabajadorId = trabajadorId;
    }

    public String getNombreTrabajador() {
        return nombreTrabajador;
    }

    public void setNombreTrabajador(String nombreTrabajador) {
        this.nombreTrabajador = nombreTrabajador;
    }

    public int getVentasRegistradas() {
        return ventasRegistradas;
    }

    public void setVentasRegistradas(int ventasRegistradas) {
        this.ventasRegistradas = ventasRegistradas;
    }

    public BigDecimal getMontoTotal() {
        return montoTotal;
    }

    public void setMontoTotal(BigDecimal montoTotal) {
        this.montoTotal = montoTotal;
    }
}
