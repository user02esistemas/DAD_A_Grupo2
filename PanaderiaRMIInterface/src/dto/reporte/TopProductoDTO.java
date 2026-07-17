package dto.reporte;

import java.io.Serializable;
import java.math.BigDecimal;

/** Producto ordenado por unidades vendidas en el periodo del dashboard. */
public class TopProductoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int productoId;
    private String nombreProducto;
    private int cantidadVendida;
    private BigDecimal montoTotal;

    public int getProductoId() {
        return productoId;
    }

    public void setProductoId(int productoId) {
        this.productoId = productoId;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    public int getCantidadVendida() {
        return cantidadVendida;
    }

    public void setCantidadVendida(int cantidadVendida) {
        this.cantidadVendida = cantidadVendida;
    }

    public BigDecimal getMontoTotal() {
        return montoTotal;
    }

    public void setMontoTotal(BigDecimal montoTotal) {
        this.montoTotal = montoTotal;
    }
}
