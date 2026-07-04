package dao.venta;

import dto.venta.VentaDTO;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * DAO base de ventas. El flujo transaccional venta-detalle-stock sera completado
 * por el responsable del modulo comercial.
 */
public class VentaDAO {

    public VentaDTO registrar(VentaDTO venta) throws SQLException {
        return venta;
    }

    public List<VentaDTO> listar(Date fechaInicio, Date fechaFin) throws SQLException {
        return new ArrayList<VentaDTO>();
    }

    public VentaDTO buscarPorId(int ventaId) throws SQLException {
        return null;
    }
}
