package dto.producto;

import java.io.Serializable;
import java.math.BigDecimal;

/** Producto y cantidad sugeridos para un surtido rapido de POS. */
public class SurtidoSugerenciaItemDTO implements Serializable {

    private static final long serialVersionUID = 1L;
    private int productoId;
    private String productoNombre;
    private String unidadMedidaAbreviatura;
    private int stock;
    private int cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal subtotal;

    public int getProductoId() { return productoId; }
    public void setProductoId(int productoId) { this.productoId = productoId; }
    public String getProductoNombre() { return productoNombre; }
    public void setProductoNombre(String productoNombre) { this.productoNombre = productoNombre; }
    public String getUnidadMedidaAbreviatura() { return unidadMedidaAbreviatura; }
    public void setUnidadMedidaAbreviatura(String unidadMedidaAbreviatura) { this.unidadMedidaAbreviatura = unidadMedidaAbreviatura; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
}
