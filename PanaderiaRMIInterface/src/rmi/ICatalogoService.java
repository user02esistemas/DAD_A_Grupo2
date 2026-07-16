package rmi;

import dto.common.PageDTO;
import dto.catalogo.CargoDTO;
import dto.catalogo.CategoriaDTO;
import dto.catalogo.ComprobanteDTO;
import dto.catalogo.MetodoPagoDTO;
import dto.catalogo.NombrePrecioDTO;
import dto.catalogo.TipoDocumentoDTO;
import dto.catalogo.UnidadMedidaDTO;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * Contrato RMI para catalogos compartidos. Estos datos alimentan combos y
 * validaciones de productos, personas, trabajadores y ventas.
 */
public interface ICatalogoService extends Remote {

    /** Lista categorias activas de productos. */
    List<CategoriaDTO> listarCategorias() throws RemoteException;

    /** Lista categorias activas con busqueda, paginacion y ordenamiento. */
    PageDTO listarCategoriasPaginado(String texto, String estado, int page, int size, String sort, String dir) throws RemoteException;
    
    /** Busca una categoria por su identificador. */
    CategoriaDTO buscarCategoriaPorId(Integer categoriaId) throws RemoteException;

    /** Registra una nueva categoria. */
    CategoriaDTO registrarCategoria(CategoriaDTO categoria) throws RemoteException;

    /** Actualiza una categoria existente. */
    CategoriaDTO actualizarCategoria(CategoriaDTO categoria) throws RemoteException;

    /** Elimina logicamente una categoria. */
    boolean eliminarCategoria(Integer categoriaId) throws RemoteException;

    /** Reactiva una categoria desactivada logicamente. */
    boolean activarCategoria(Integer categoriaId) throws RemoteException;

    /** Lista unidades de medida disponibles para productos. */
    List<UnidadMedidaDTO> listarUnidadesMedida() throws RemoteException;

    /** Lista unidades de medida con busqueda, paginacion y ordenamiento. */
    PageDTO listarUnidadesMedidaPaginado(String texto, String estado, int page, int size, String sort, String dir) throws RemoteException;

    /** Desactiva logicamente una unidad de medida. */
    boolean eliminarUnidadMedida(Integer unidadMedidaId) throws RemoteException;

    /** Reactiva una unidad de medida desactivada logicamente. */
    boolean activarUnidadMedida(Integer unidadMedidaId) throws RemoteException;

    /** Lista metodos de pago habilitados para ventas. */
    List<MetodoPagoDTO> listarMetodosPago() throws RemoteException;

    /** Lista tipos de comprobante habilitados para ventas. */
    List<ComprobanteDTO> listarComprobantes() throws RemoteException;

    /** Lista tipos de documento para personas. */
    List<TipoDocumentoDTO> listarTiposDocumento() throws RemoteException;

    /** Lista cargos disponibles para trabajadores. */
    List<CargoDTO> listarCargos() throws RemoteException;

    /** Lista nombres comerciales de precios asociados a productos. */
    List<NombrePrecioDTO> listarNombresPrecio() throws RemoteException;
}
