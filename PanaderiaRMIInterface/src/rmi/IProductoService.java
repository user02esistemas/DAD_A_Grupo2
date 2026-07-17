package rmi;

import dto.common.PageDTO;
import dto.producto.PrecioDTO;
import dto.producto.ProductoDTO;
import dto.producto.SurtidoDTO;
import dto.producto.SurtidoSugerenciaDTO;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * Contrato RMI del modulo productos. Centraliza productos, precios, stock y
 * surtidos para que web y movil consuman la misma logica mediante la API REST.
 */
public interface IProductoService extends Remote {

    /** Lista productos activos filtrando opcionalmente por nombre o descripcion. */
    List<ProductoDTO> listarProductos(String texto) throws RemoteException;

    /** Lista productos activos con busqueda, filtros, paginacion y ordenamiento. */
    PageDTO listarProductosPaginado(String texto, Integer categoriaId, Boolean stockBajo, String estado,
            int page, int size, String sort, String dir) throws RemoteException;

    /** Obtiene un producto completo por su identificador. */
    ProductoDTO buscarProductoPorId(int productoId) throws RemoteException;

    /** Registra un nuevo producto con sus datos principales. */
    ProductoDTO registrarProducto(ProductoDTO producto) throws RemoteException;

    /** Actualiza un producto existente. */
    ProductoDTO actualizarProducto(ProductoDTO producto) throws RemoteException;

    /** Desactiva logicamente un producto activo. */
    boolean eliminarProducto(int productoId) throws RemoteException;

    /** Reactiva un producto desactivado logicamente. */
    boolean activarProducto(int productoId) throws RemoteException;

    /** Consulta el stock actual registrado en la tabla Productos. */
    int consultarStock(int productoId) throws RemoteException;

    /** Actualiza el stock absoluto de un producto. */
    boolean actualizarStock(int productoId, int nuevoStock) throws RemoteException;

    /** Actualiza la ruta de imagen asociada a un producto. */
    boolean actualizarFoto(int productoId, String foto) throws RemoteException;

    /** Lista precios asociados a un producto. */
    List<PrecioDTO> listarPreciosPorProducto(int productoId) throws RemoteException;

    /** Registra o actualiza un precio de producto. */
    PrecioDTO guardarPrecio(PrecioDTO precio) throws RemoteException;

    /** Elimina logicamente un precio asociado al producto. */
    boolean eliminarPrecio(int productoId, int precioId) throws RemoteException;

    /** Lista surtidos activos y sus relaciones principales. */
    List<SurtidoDTO> listarSurtidos() throws RemoteException;

    PageDTO listarSurtidosPaginado(String texto, String estado, int page, int size, String sort, String dir) throws RemoteException;

    SurtidoDTO buscarSurtidoPorId(int surtidoId) throws RemoteException;

    SurtidoDTO registrarSurtido(SurtidoDTO surtido) throws RemoteException;

    SurtidoDTO actualizarSurtido(SurtidoDTO surtido) throws RemoteException;

    boolean desactivarSurtido(int surtidoId) throws RemoteException;

    boolean activarSurtido(int surtidoId) throws RemoteException;

    SurtidoSugerenciaDTO sugerirSurtido(int surtidoId, java.math.BigDecimal presupuesto, int nombrePrecioId) throws RemoteException;
    
    /** Lista productos con sus precios asociados. */
    List<ProductoDTO> listarProductosConPrecios(String texto) throws RemoteException;
}
