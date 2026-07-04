package dao.venta;

import dto.venta.DetalleVentaDTO;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO base del detalle de ventas. */
public class DetalleVentaDAO {

    public List<DetalleVentaDTO> listarPorVenta(int ventaId) throws SQLException {
        return new ArrayList<DetalleVentaDTO>();
    }
}
