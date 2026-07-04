package dto.reporte;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Resume indicadores principales para dashboard web y movil.
 */
public class DashboardDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private BigDecimal ventasDelDia;
    private int productosBajoStock;
    private int productosActivos;
    private int ventasRegistradas;

    public DashboardDTO() {
    }

    public BigDecimal getVentasDelDia() {
        return ventasDelDia;
    }

    public void setVentasDelDia(BigDecimal ventasDelDia) {
        this.ventasDelDia = ventasDelDia;
    }

    public int getProductosBajoStock() {
        return productosBajoStock;
    }

    public void setProductosBajoStock(int productosBajoStock) {
        this.productosBajoStock = productosBajoStock;
    }

    public int getProductosActivos() {
        return productosActivos;
    }

    public void setProductosActivos(int productosActivos) {
        this.productosActivos = productosActivos;
    }

    public int getVentasRegistradas() {
        return ventasRegistradas;
    }

    public void setVentasRegistradas(int ventasRegistradas) {
        this.ventasRegistradas = ventasRegistradas;
    }
}
