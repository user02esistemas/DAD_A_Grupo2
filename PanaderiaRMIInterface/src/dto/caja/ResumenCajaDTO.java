package dto.caja;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * DTO calculado para mostrar el resumen operativo de una sesion de caja.
 */
public class ResumenCajaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int sesionCajaId;
    private BigDecimal montoInicial;
    private BigDecimal totalVentas;
    private BigDecimal totalIngresos;
    private BigDecimal totalEgresos;
    private BigDecimal totalRetiros;
    private BigDecimal totalAnulaciones;
    private BigDecimal totalAjustes;
    private BigDecimal montoEsperado;
    private BigDecimal montoContado;
    private BigDecimal diferencia;

    public ResumenCajaDTO() {
    }

    public int getSesionCajaId() {
        return sesionCajaId;
    }

    public void setSesionCajaId(int sesionCajaId) {
        this.sesionCajaId = sesionCajaId;
    }

    public BigDecimal getMontoInicial() {
        return montoInicial;
    }

    public void setMontoInicial(BigDecimal montoInicial) {
        this.montoInicial = montoInicial;
    }

    public BigDecimal getTotalVentas() {
        return totalVentas;
    }

    public void setTotalVentas(BigDecimal totalVentas) {
        this.totalVentas = totalVentas;
    }

    public BigDecimal getTotalIngresos() {
        return totalIngresos;
    }

    public void setTotalIngresos(BigDecimal totalIngresos) {
        this.totalIngresos = totalIngresos;
    }

    public BigDecimal getTotalEgresos() {
        return totalEgresos;
    }

    public void setTotalEgresos(BigDecimal totalEgresos) {
        this.totalEgresos = totalEgresos;
    }

    public BigDecimal getTotalRetiros() {
        return totalRetiros;
    }

    public void setTotalRetiros(BigDecimal totalRetiros) {
        this.totalRetiros = totalRetiros;
    }

    public BigDecimal getTotalAnulaciones() {
        return totalAnulaciones;
    }

    public void setTotalAnulaciones(BigDecimal totalAnulaciones) {
        this.totalAnulaciones = totalAnulaciones;
    }

    public BigDecimal getTotalAjustes() {
        return totalAjustes;
    }

    public void setTotalAjustes(BigDecimal totalAjustes) {
        this.totalAjustes = totalAjustes;
    }

    public BigDecimal getMontoEsperado() {
        return montoEsperado;
    }

    public void setMontoEsperado(BigDecimal montoEsperado) {
        this.montoEsperado = montoEsperado;
    }

    public BigDecimal getMontoContado() {
        return montoContado;
    }

    public void setMontoContado(BigDecimal montoContado) {
        this.montoContado = montoContado;
    }

    public BigDecimal getDiferencia() {
        return diferencia;
    }

    public void setDiferencia(BigDecimal diferencia) {
        this.diferencia = diferencia;
    }
}
