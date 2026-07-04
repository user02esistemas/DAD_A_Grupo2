package dto.producto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * DTO principal del modulo de productos. Incluye los ids usados por la base
 * de datos y nombres descriptivos para que API, web y movil puedan mostrar
 * informacion sin hacer consultas adicionales cuando el servidor ya la tiene.
 */
public class ProductoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int productoId;
    private String nombre;
    private String descripcion;
    private int categoriaId;
    private String categoriaNombre;
    private int stock;
    private int unidadVentaMinima;
    private int unidadMedidaId;
    private String unidadMedidaNombre;
    private String unidadMedidaAbreviatura;
    private BigDecimal medida;
    private String foto;
    private List<PrecioDTO> precios = new ArrayList<PrecioDTO>();
    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;

    public ProductoDTO() {
    }

    public ProductoDTO(int productoId, String nombre, int categoriaId, int unidadMedidaId) {
        this.productoId = productoId;
        this.nombre = nombre;
        this.categoriaId = categoriaId;
        this.unidadMedidaId = unidadMedidaId;
    }

    public int getProductoId() {
        return productoId;
    }

    public void setProductoId(int productoId) {
        this.productoId = productoId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(int categoriaId) {
        this.categoriaId = categoriaId;
    }

    public String getCategoriaNombre() {
        return categoriaNombre;
    }

    public void setCategoriaNombre(String categoriaNombre) {
        this.categoriaNombre = categoriaNombre;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getUnidadVentaMinima() {
        return unidadVentaMinima;
    }

    public void setUnidadVentaMinima(int unidadVentaMinima) {
        this.unidadVentaMinima = unidadVentaMinima;
    }

    public int getUnidadMedidaId() {
        return unidadMedidaId;
    }

    public void setUnidadMedidaId(int unidadMedidaId) {
        this.unidadMedidaId = unidadMedidaId;
    }

    public String getUnidadMedidaNombre() {
        return unidadMedidaNombre;
    }

    public void setUnidadMedidaNombre(String unidadMedidaNombre) {
        this.unidadMedidaNombre = unidadMedidaNombre;
    }

    public String getUnidadMedidaAbreviatura() {
        return unidadMedidaAbreviatura;
    }

    public void setUnidadMedidaAbreviatura(String unidadMedidaAbreviatura) {
        this.unidadMedidaAbreviatura = unidadMedidaAbreviatura;
    }

    public BigDecimal getMedida() {
        return medida;
    }

    public void setMedida(BigDecimal medida) {
        this.medida = medida;
    }

    public String getFoto() {
        return foto;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }

    public List<PrecioDTO> getPrecios() {
        return precios;
    }

    public void setPrecios(List<PrecioDTO> precios) {
        this.precios = precios;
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
