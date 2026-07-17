package dto.reporte;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Resume indicadores principales para dashboard web y movil.
 */
public class DashboardDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private BigDecimal ventasDelDia;
    private int productosBajoStock;
    private int productosActivos;
    private int ventasRegistradas;
    private BigDecimal ticketPromedioHoy;
    private BigDecimal ventasUltimos7Dias;
    private List<TendenciaDiariaDTO> tendenciaUltimos7Dias = new ArrayList<TendenciaDiariaDTO>();
    private List<TopProductoDTO> productosMasVendidos = new ArrayList<TopProductoDTO>();
    private List<TopTrabajadorDTO> trabajadoresDestacados = new ArrayList<TopTrabajadorDTO>();
    private List<ReporteVentaDTO> ventasRecientes = new ArrayList<ReporteVentaDTO>();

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

    public BigDecimal getTicketPromedioHoy() {
        return ticketPromedioHoy;
    }

    public void setTicketPromedioHoy(BigDecimal ticketPromedioHoy) {
        this.ticketPromedioHoy = ticketPromedioHoy;
    }

    public BigDecimal getVentasUltimos7Dias() {
        return ventasUltimos7Dias;
    }

    public void setVentasUltimos7Dias(BigDecimal ventasUltimos7Dias) {
        this.ventasUltimos7Dias = ventasUltimos7Dias;
    }

    public List<TendenciaDiariaDTO> getTendenciaUltimos7Dias() {
        return tendenciaUltimos7Dias;
    }

    public void setTendenciaUltimos7Dias(List<TendenciaDiariaDTO> tendenciaUltimos7Dias) {
        this.tendenciaUltimos7Dias = tendenciaUltimos7Dias;
    }

    public List<TopProductoDTO> getProductosMasVendidos() {
        return productosMasVendidos;
    }

    public void setProductosMasVendidos(List<TopProductoDTO> productosMasVendidos) {
        this.productosMasVendidos = productosMasVendidos;
    }

    public List<TopTrabajadorDTO> getTrabajadoresDestacados() {
        return trabajadoresDestacados;
    }

    public void setTrabajadoresDestacados(List<TopTrabajadorDTO> trabajadoresDestacados) {
        this.trabajadoresDestacados = trabajadoresDestacados;
    }

    public List<ReporteVentaDTO> getVentasRecientes() {
        return ventasRecientes;
    }

    public void setVentasRecientes(List<ReporteVentaDTO> ventasRecientes) {
        this.ventasRecientes = ventasRecientes;
    }
}
