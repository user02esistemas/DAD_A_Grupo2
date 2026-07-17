package service;

import dao.producto.PrecioDAO;
import dao.producto.ProductoDAO;
import dao.producto.StockDAO;
import dao.producto.SurtidoDAO;
import dto.common.PageDTO;
import dto.producto.PrecioDTO;
import dto.producto.ProductoDTO;
import dto.producto.SurtidoDTO;
import dto.producto.SurtidoSugerenciaDTO;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.util.List;
import rmi.IProductoService;
import rmi.ValidationException;

/**
 * Implementacion remota base de productos, precios, stock y surtidos.
 */
public class ProductoServiceImpl extends UnicastRemoteObject implements IProductoService {

    private static final long serialVersionUID = 1L;
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final PrecioDAO precioDAO = new PrecioDAO();
    private final StockDAO stockDAO = new StockDAO();
    private final SurtidoDAO surtidoDAO = new SurtidoDAO();

    public ProductoServiceImpl() throws RemoteException {
        super();
    }

    public List<ProductoDTO> listarProductos(String texto) throws RemoteException {
        try {
            return productoDAO.listar(texto);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar productos.", ex);
        }
    }

    public PageDTO listarProductosPaginado(String texto, Integer categoriaId, Boolean stockBajo, String estado,
            int page, int size, String sort, String dir) throws RemoteException {
        try {
            return productoDAO.listarPaginado(texto, categoriaId, stockBajo, estado, page, size, sort, dir);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar productos paginados.", ex);
        }
    }

    public ProductoDTO buscarProductoPorId(int productoId) throws RemoteException {
        try {
            ProductoDTO producto = productoDAO.buscarPorId(productoId);
            if (producto != null) {
                producto.setPrecios(precioDAO.listarPorProducto(productoId));
            }
            return producto;
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al buscar producto.", ex);
        }
    }

    @Override
    public ProductoDTO registrarProducto(ProductoDTO producto) throws RemoteException {

        try {

            return productoDAO.insertar(producto);

        } catch (SQLException ex) {

            throw RemoteExceptionUtil.remote("Error al registrar producto.", ex);

        }

    }

    @Override
    public ProductoDTO actualizarProducto(ProductoDTO producto) throws RemoteException {

        try {

            boolean actualizado = productoDAO.actualizar(producto);

            if (actualizado) {
                return productoDAO.buscarPorId(producto.getProductoId());
            }

            return null;

        } catch (SQLException ex) {

            throw RemoteExceptionUtil.remote("Error al actualizar producto.", ex);

        }
    }

    @Override
    public boolean eliminarProducto(int productoId) throws RemoteException {

        try {

            return productoDAO.eliminar(productoId);

        } catch (SQLException ex) {

            throw RemoteExceptionUtil.remote("Error al eliminar producto.", ex);

        }
    }

    public int consultarStock(int productoId) throws RemoteException {
        try {
            return stockDAO.consultarStock(productoId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al consultar stock.", ex);
        }
    }

    public boolean actualizarStock(int productoId, int nuevoStock) throws RemoteException {
        try {
            return stockDAO.actualizarStock(productoId, nuevoStock);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al actualizar stock.", ex);
        }
    }

    public boolean activarProducto(int productoId) throws RemoteException {
        try {
            return productoDAO.activar(productoId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al activar producto.", ex);
        }
    }

    public boolean actualizarFoto(int productoId, String foto) throws RemoteException {
        try {
            return productoDAO.actualizarFoto(productoId, foto);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al actualizar imagen del producto.", ex);
        }
    }

    public List<PrecioDTO> listarPreciosPorProducto(int productoId) throws RemoteException {
        try {
            return precioDAO.listarPorProducto(productoId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar precios del producto.", ex);
        }
    }

    public PrecioDTO guardarPrecio(PrecioDTO precio) throws RemoteException {
        try {
            return precioDAO.guardar(precio);
        } catch (IllegalArgumentException ex) {
            throw new ValidationException(ex.getMessage());
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 2601 || ex.getErrorCode() == 2627) {
                throw new ValidationException("Ya existe un precio activo con ese tipo para el producto.");
            }
            throw RemoteExceptionUtil.remote("Error al guardar precio del producto.", ex);
        }
    }

    public boolean eliminarPrecio(int productoId, int precioId) throws RemoteException {
        try {
            return precioDAO.eliminar(productoId, precioId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al eliminar precio del producto.", ex);
        }
    }

    public List<SurtidoDTO> listarSurtidos() throws RemoteException {
        try {
            return surtidoDAO.listar();
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar surtidos.", ex);
        }
    }

    @Override
    public PageDTO listarSurtidosPaginado(String texto, String estado, int page, int size, String sort, String dir) throws RemoteException {
        try {
            return surtidoDAO.listarPaginado(texto, estado, page, size, sort, dir);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar surtidos.", ex);
        }
    }

    @Override
    public SurtidoDTO buscarSurtidoPorId(int surtidoId) throws RemoteException {
        try {
            return surtidoDAO.buscarPorId(surtidoId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al buscar surtido.", ex);
        }
    }

    @Override
    public SurtidoDTO registrarSurtido(SurtidoDTO surtido) throws RemoteException {
        try {
            return surtidoDAO.registrar(surtido);
        } catch (IllegalArgumentException ex) {
            throw new ValidationException(ex.getMessage());
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al registrar surtido.", ex);
        }
    }

    @Override
    public SurtidoDTO actualizarSurtido(SurtidoDTO surtido) throws RemoteException {
        try {
            return surtidoDAO.actualizar(surtido);
        } catch (IllegalArgumentException ex) {
            throw new ValidationException(ex.getMessage());
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al actualizar surtido.", ex);
        }
    }

    @Override
    public boolean desactivarSurtido(int surtidoId) throws RemoteException {
        try {
            return surtidoDAO.desactivar(surtidoId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al desactivar surtido.", ex);
        }
    }

    @Override
    public boolean activarSurtido(int surtidoId) throws RemoteException {
        try {
            return surtidoDAO.activar(surtidoId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al activar surtido.", ex);
        }
    }

    @Override
    public SurtidoSugerenciaDTO sugerirSurtido(int surtidoId, java.math.BigDecimal presupuesto, int nombrePrecioId) throws RemoteException {
        try {
            return surtidoDAO.sugerir(surtidoId, presupuesto, nombrePrecioId);
        } catch (IllegalArgumentException ex) {
            throw new ValidationException(ex.getMessage());
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al generar surtido sugerido.", ex);
        }
    }

    /**
     * Lista productos con sus precios asociados (usa
     * ProductoDAO.listarConPrecios)
     */
    public List<ProductoDTO> listarProductosConPrecios(String texto) throws RemoteException {
        try {
            return productoDAO.listarConPrecios(texto);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar productos con precios.", ex);
        }
    }
}
