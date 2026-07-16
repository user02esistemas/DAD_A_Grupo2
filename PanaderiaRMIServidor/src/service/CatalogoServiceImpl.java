package service;

import dao.catalogo.CatalogoDAO;
import dto.catalogo.CargoDTO;
import dto.catalogo.CategoriaDTO;
import dto.catalogo.ComprobanteDTO;
import dto.catalogo.MetodoPagoDTO;
import dto.catalogo.NombrePrecioDTO;
import dto.catalogo.TipoDocumentoDTO;
import dto.catalogo.UnidadMedidaDTO;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.util.List;
import rmi.ICatalogoService;

/** Implementacion remota de catalogos. Expone consultas comunes por RMI. */
public class CatalogoServiceImpl extends UnicastRemoteObject implements ICatalogoService {

    private static final long serialVersionUID = 1L;
    private final CatalogoDAO catalogoDAO = new CatalogoDAO();

    public CatalogoServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public List<CategoriaDTO> listarCategorias() throws RemoteException {
        try {
            return catalogoDAO.listarCategorias();
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar categorias.", ex);
        }
    }
    
    @Override
    public CategoriaDTO buscarCategoriaPorId(Integer categoriaId)
            throws RemoteException {

        try {

            return catalogoDAO.buscarCategoriaPorId(categoriaId);

        } catch (SQLException ex) {

            throw RemoteExceptionUtil.remote(
                    "Error al buscar categoria por id.", ex);

        }
    }

    @Override
    public CategoriaDTO registrarCategoria(CategoriaDTO categoria) throws RemoteException {
        try {
            return catalogoDAO.registrarCategoria(categoria);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al registrar categoria.", ex);
        }
    }

    @Override
    public CategoriaDTO actualizarCategoria(CategoriaDTO categoria) throws RemoteException {
        try {
            return catalogoDAO.actualizarCategoria(categoria);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al actualizar categoria.", ex);
        }
    }

    @Override
    public boolean eliminarCategoria(Integer categoriaId) throws RemoteException {
        try {
            return catalogoDAO.eliminarCategoria(categoriaId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al eliminar categoria.", ex);
        }
    }

    @Override
    public List<UnidadMedidaDTO> listarUnidadesMedida() throws RemoteException {
        try {
            return catalogoDAO.listarUnidadesMedida();
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar unidades de medida.", ex);
        }
    }

    @Override
    public List<MetodoPagoDTO> listarMetodosPago() throws RemoteException {
        try {
            return catalogoDAO.listarMetodosPago();
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar metodos de pago.", ex);
        }
    }

    @Override
    public List<ComprobanteDTO> listarComprobantes() throws RemoteException {
        try {
            return catalogoDAO.listarComprobantes();
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar comprobantes.", ex);
        }
    }

    @Override
    public List<TipoDocumentoDTO> listarTiposDocumento() throws RemoteException {
        try {
            return catalogoDAO.listarTiposDocumento();
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar tipos de documento.", ex);
        }
    }

    @Override
    public List<CargoDTO> listarCargos() throws RemoteException {
        try {
            return catalogoDAO.listarCargos();
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar cargos.", ex);
        }
    }

    @Override
    public List<NombrePrecioDTO> listarNombresPrecio() throws RemoteException {
        try {
            return catalogoDAO.listarNombresPrecio();
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar nombres de precio.", ex);
        }
    }
}
