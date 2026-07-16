package rmi;

import dto.caja.CajaDTO;
import dto.caja.MovimientoCajaDTO;
import dto.caja.ResumenCajaDTO;
import dto.caja.SesionCajaDTO;
import dto.common.PageDTO;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.Date;
import java.util.List;

/**
 * Contrato RMI para apertura, cierre, movimientos y reportes de caja.
 */
public interface ICajaService extends Remote {

    /** Lista cajas activas disponibles para operar. */
    List<CajaDTO> listarCajas() throws RemoteException;

    /** Obtiene una caja por id. */
    CajaDTO buscarCajaPorId(int cajaId) throws RemoteException;

    /** Abre una sesion de caja si no existe otra abierta para la misma caja. */
    SesionCajaDTO abrirCaja(SesionCajaDTO sesion) throws RemoteException;

    /** Cierra una sesion de caja registrando montos calculados y contados. */
    SesionCajaDTO cerrarCaja(SesionCajaDTO sesion) throws RemoteException;

    /** Obtiene la sesion abierta de una caja, o null si no existe. */
    SesionCajaDTO obtenerSesionAbierta(int cajaId) throws RemoteException;

    /** Lista sesiones de caja en un rango de fechas opcional. */
    List<SesionCajaDTO> listarSesionesCaja(Date fechaInicio, Date fechaFin) throws RemoteException;

    /** Lista sesiones de caja filtradas y paginadas, ordenadas por apertura descendente. */
    PageDTO listarSesionesCajaPaginado(Date fechaInicio, Date fechaFin, String estado, int page, int size) throws RemoteException;

    /** Registra un movimiento manual o generado por una venta. */
    MovimientoCajaDTO registrarMovimientoCaja(MovimientoCajaDTO movimiento) throws RemoteException;

    /** Marca un movimiento de caja como anulado sin eliminarlo fisicamente. */
    MovimientoCajaDTO anularMovimientoCaja(int movimientoCajaId, int usuarioId, String motivo) throws RemoteException;

    /** Lista movimientos de una sesion de caja. */
    List<MovimientoCajaDTO> listarMovimientosCaja(int sesionCajaId) throws RemoteException;

    /** Calcula el resumen monetario de una sesion de caja. */
    ResumenCajaDTO obtenerResumenCaja(int sesionCajaId) throws RemoteException;
}
