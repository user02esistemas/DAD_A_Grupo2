package service;

import dao.caja.CajaDAO;
import dto.caja.CajaDTO;
import dto.caja.MovimientoCajaDTO;
import dto.caja.ResumenCajaDTO;
import dto.caja.SesionCajaDTO;
import dto.common.PageDTO;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;
import rmi.ICajaService;

/** Implementacion remota del modulo de caja. */
public class CajaServiceImpl extends UnicastRemoteObject implements ICajaService {

    private static final long serialVersionUID = 1L;
    private final CajaDAO cajaDAO = new CajaDAO();

    public CajaServiceImpl() throws RemoteException {
        super();
    }

    public List<CajaDTO> listarCajas() throws RemoteException {
        try {
            return cajaDAO.listarCajas();
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar cajas.", ex);
        }
    }

    public CajaDTO buscarCajaPorId(int cajaId) throws RemoteException {
        try {
            return cajaDAO.buscarCajaPorId(cajaId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al buscar caja.", ex);
        }
    }

    public SesionCajaDTO abrirCaja(SesionCajaDTO sesion) throws RemoteException {
        try {
            return cajaDAO.abrirCaja(sesion);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al abrir caja.", ex);
        }
    }

    public SesionCajaDTO cerrarCaja(SesionCajaDTO sesion) throws RemoteException {
        try {
            return cajaDAO.cerrarCaja(sesion);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al cerrar caja.", ex);
        }
    }

    public SesionCajaDTO obtenerSesionAbierta(int cajaId) throws RemoteException {
        try {
            return cajaDAO.obtenerSesionAbierta(cajaId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al obtener sesion abierta.", ex);
        }
    }

    public List<SesionCajaDTO> listarSesionesCaja(Date fechaInicio, Date fechaFin) throws RemoteException {
        try {
            return cajaDAO.listarSesionesCaja(fechaInicio, fechaFin);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar sesiones de caja.", ex);
        }
    }

    public PageDTO listarSesionesCajaPaginado(Date fechaInicio, Date fechaFin, String estado, int page, int size)
            throws RemoteException {
        try {
            return cajaDAO.listarSesionesCajaPaginado(fechaInicio, fechaFin, estado, page, size);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar sesiones de caja paginadas.", ex);
        }
    }

    public MovimientoCajaDTO registrarMovimientoCaja(MovimientoCajaDTO movimiento) throws RemoteException {
        try {
            return cajaDAO.registrarMovimientoCaja(movimiento);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al registrar movimiento de caja.", ex);
        }
    }

    public MovimientoCajaDTO anularMovimientoCaja(int movimientoCajaId, int usuarioId, String motivo) throws RemoteException {
        try {
            return cajaDAO.anularMovimientoCaja(movimientoCajaId, usuarioId, motivo);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al anular movimiento de caja.", ex);
        }
    }

    public List<MovimientoCajaDTO> listarMovimientosCaja(int sesionCajaId) throws RemoteException {
        try {
            return cajaDAO.listarMovimientosCaja(sesionCajaId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al listar movimientos de caja.", ex);
        }
    }

    public ResumenCajaDTO obtenerResumenCaja(int sesionCajaId) throws RemoteException {
        try {
            return cajaDAO.obtenerResumenCaja(sesionCajaId);
        } catch (SQLException ex) {
            throw RemoteExceptionUtil.remote("Error al obtener resumen de caja.", ex);
        }
    }
}
