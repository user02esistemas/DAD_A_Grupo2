package rmi;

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
    
    /** Busca una categoria por su identificador. */
    CategoriaDTO buscarCategoriaPorId(Integer categoriaId) throws RemoteException;

    /** Registra una nueva categoria. */
    CategoriaDTO registrarCategoria(CategoriaDTO categoria) throws RemoteException;

    /** Actualiza una categoria existente. */
    CategoriaDTO actualizarCategoria(CategoriaDTO categoria) throws RemoteException;

    /** Elimina logicamente una categoria. */
    boolean eliminarCategoria(Integer categoriaId) throws RemoteException;

    /** Lista unidades de medida disponibles para productos. */
    List<UnidadMedidaDTO> listarUnidadesMedida() throws RemoteException;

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