package rmi;

import dto.producto.PrecioDTO;
import dto.producto.ProductoDTO;
import dto.producto.SurtidoDTO;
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

    /** Obtiene un producto completo por su identificador. */
    ProductoDTO buscarProductoPorId(int productoId) throws RemoteException;

    /** Registra un nuevo producto con sus datos principales. */
    ProductoDTO registrarProducto(ProductoDTO producto) throws RemoteException;

    /** Actualiza un producto existente. */
    ProductoDTO actualizarProducto(ProductoDTO producto) throws RemoteException;

    /** Realiza eliminacion logica o fisica segun la implementacion del servidor. */
    boolean eliminarProducto(int productoId) throws RemoteException;

    /** Consulta el stock actual registrado en la tabla Productos. */
    int consultarStock(int productoId) throws RemoteException;

    /** Actualiza el stock absoluto de un producto. */
    boolean actualizarStock(int productoId, int nuevoStock) throws RemoteException;

    /** Lista precios asociados a un producto. */
    List<PrecioDTO> listarPreciosPorProducto(int productoId) throws RemoteException;

    /** Registra o actualiza un precio de producto. */
    PrecioDTO guardarPrecio(PrecioDTO precio) throws RemoteException;

    /** Lista surtidos activos y sus relaciones principales. */
    List<SurtidoDTO> listarSurtidos() throws RemoteException;
}
