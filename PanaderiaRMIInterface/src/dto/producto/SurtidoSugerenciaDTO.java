package dto.producto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Resultado calculado en servidor para agregar un surtido al carrito del POS. */
public class SurtidoSugerenciaDTO implements Serializable {

    private static final long serialVersionUID = 1L;
    private SurtidoDTO surtido;
    private List<SurtidoSugerenciaItemDTO> productos = new ArrayList<SurtidoSugerenciaItemDTO>();
    private BigDecimal total;
    private BigDecimal presupuesto;
    private boolean cumplePresupuesto;
    private boolean aproximado;
    private String mensaje;

    public SurtidoDTO getSurtido() { return surtido; }
    public void setSurtido(SurtidoDTO surtido) { this.surtido = surtido; }
    public List<SurtidoSugerenciaItemDTO> getProductos() { return productos; }
    public void setProductos(List<SurtidoSugerenciaItemDTO> productos) { this.productos = productos; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public BigDecimal getPresupuesto() { return presupuesto; }
    public void setPresupuesto(BigDecimal presupuesto) { this.presupuesto = presupuesto; }
    public boolean isCumplePresupuesto() { return cumplePresupuesto; }
    public void setCumplePresupuesto(boolean cumplePresupuesto) { this.cumplePresupuesto = cumplePresupuesto; }
    public boolean isAproximado() { return aproximado; }
    public void setAproximado(boolean aproximado) { this.aproximado = aproximado; }
    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
}
