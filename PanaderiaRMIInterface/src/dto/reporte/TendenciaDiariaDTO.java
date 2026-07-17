package dto.reporte;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/** Indicadores agregados de ventas para una fecha del dashboard. */
public class TendenciaDiariaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Date fecha;
    private BigDecimal ventas;
    private int ventasRegistradas;

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public BigDecimal getVentas() {
        return ventas;
    }

    public void setVentas(BigDecimal ventas) {
        this.ventas = ventas;
    }

    public int getVentasRegistradas() {
        return ventasRegistradas;
    }

    public void setVentasRegistradas(int ventasRegistradas) {
        this.ventasRegistradas = ventasRegistradas;
    }
}
