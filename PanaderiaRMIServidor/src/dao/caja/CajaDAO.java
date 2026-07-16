package dao.caja;

import config.ConexionBD;
import dto.caja.CajaDTO;
import dto.caja.MovimientoCajaDTO;
import dto.caja.ResumenCajaDTO;
import dto.caja.SesionCajaDTO;
import dto.common.PageDTO;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/** DAO del modulo de caja. */
public class CajaDAO {

    public List<CajaDTO> listarCajas() throws SQLException {
        String sql = "SELECT CajaId, Nombre, Descripcion, Activa, CreatedAt, UpdatedAt, DeletedAt "
                + "FROM Cajas WHERE DeletedAt IS NULL AND Activa = 1 ORDER BY Nombre";
        List<CajaDTO> lista = new ArrayList<CajaDTO>();
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapCaja(rs));
            }
        }
        return lista;
    }

    public CajaDTO buscarCajaPorId(int cajaId) throws SQLException {
        String sql = "SELECT CajaId, Nombre, Descripcion, Activa, CreatedAt, UpdatedAt, DeletedAt "
                + "FROM Cajas WHERE CajaId = ? AND DeletedAt IS NULL";
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, cajaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapCaja(rs);
                }
            }
        }
        return null;
    }

    public SesionCajaDTO abrirCaja(SesionCajaDTO sesion) throws SQLException {
        if (existeSesionAbierta()) {
            throw new SQLException("Ya existe una caja abierta. Cierre la sesion actual antes de abrir otra.");
        }
        String sql = "INSERT INTO SesionesCaja "
                + "(CajaId, UsuarioAperturaId, MontoInicial, ObservacionApertura, Estado) "
                + "VALUES (?, ?, ?, ?, N'ABIERTA')";
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, sesion.getCajaId());
            ps.setInt(2, sesion.getUsuarioAperturaId());
            ps.setBigDecimal(3, valor(sesion.getMontoInicial()));
            ps.setString(4, sesion.getObservacionApertura());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return buscarSesionPorId(rs.getInt(1));
                }
            }
        }
        return sesion;
    }

    private boolean existeSesionAbierta() throws SQLException {
        String sql = "SELECT COUNT(1) FROM SesionesCaja WHERE Estado = N'ABIERTA' AND DeletedAt IS NULL";
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    public SesionCajaDTO cerrarCaja(SesionCajaDTO sesion) throws SQLException {
        ResumenCajaDTO resumen = obtenerResumenCaja(sesion.getSesionCajaId());
        BigDecimal montoContado = valor(sesion.getMontoContado());
        BigDecimal montoEsperado = valor(resumen.getMontoEsperado());
        BigDecimal diferencia = montoContado.subtract(montoEsperado);

        String sql = "UPDATE SesionesCaja SET "
                + "UsuarioCierreId = ?, FechaCierre = GETDATE(), MontoEsperado = ?, "
                + "MontoContado = ?, Diferencia = ?, Estado = N'CERRADA', "
                + "ObservacionCierre = ?, UpdatedAt = GETDATE() "
                + "WHERE SesionCajaId = ? AND Estado = N'ABIERTA' AND DeletedAt IS NULL";
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            if (sesion.getUsuarioCierreId() == null) {
                ps.setNull(1, java.sql.Types.INTEGER);
            } else {
                ps.setInt(1, sesion.getUsuarioCierreId());
            }
            ps.setBigDecimal(2, montoEsperado);
            ps.setBigDecimal(3, montoContado);
            ps.setBigDecimal(4, diferencia);
            ps.setString(5, sesion.getObservacionCierre());
            ps.setInt(6, sesion.getSesionCajaId());
            ps.executeUpdate();
        }
        return buscarSesionPorId(sesion.getSesionCajaId());
    }

    public SesionCajaDTO obtenerSesionAbierta(int cajaId) throws SQLException {
        String sql = selectSesionBase()
                + "WHERE sc.CajaId = ? AND sc.Estado = N'ABIERTA' AND sc.DeletedAt IS NULL";
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, cajaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapSesion(rs);
                }
            }
        }
        return null;
    }

    public List<SesionCajaDTO> listarSesionesCaja(Date fechaInicio, Date fechaFin) throws SQLException {
        StringBuilder sql = new StringBuilder(selectSesionBase());
        sql.append("WHERE sc.DeletedAt IS NULL ");
        if (fechaInicio != null) {
            sql.append("AND sc.FechaApertura >= ? ");
        }
        if (fechaFin != null) {
            sql.append("AND sc.FechaApertura < ? ");
        }
        sql.append("ORDER BY sc.FechaApertura DESC");

        List<SesionCajaDTO> lista = new ArrayList<SesionCajaDTO>();
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            int index = 1;
            if (fechaInicio != null) {
                ps.setTimestamp(index++, new Timestamp(fechaInicio.getTime()));
            }
            if (fechaFin != null) {
                ps.setTimestamp(index++, new Timestamp(fechaFin.getTime()));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapSesion(rs));
                }
            }
        }
        return lista;
    }

    public PageDTO listarSesionesCajaPaginado(Date fechaInicio, Date fechaFin, String estado, int page, int size)
            throws SQLException {
        int pagina = Math.max(page, 1);
        int tamanio = Math.max(1, Math.min(size, 100));
        int offset = (pagina - 1) * tamanio;
        String where = sesionWhere(fechaInicio, fechaFin, estado);
        String sql = selectSesionBase() + where + "ORDER BY sc.FechaApertura DESC "
                + "OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        String countSql = "SELECT COUNT(*) FROM SesionesCaja sc " + where;
        List<SesionCajaDTO> lista = new ArrayList<SesionCajaDTO>();
        int total;

        try (Connection cn = ConexionBD.obtenerConexion()) {
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                int index = setSesionFilterParams(ps, fechaInicio, fechaFin, estado);
                ps.setInt(index++, offset);
                ps.setInt(index, tamanio);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lista.add(mapSesion(rs));
                    }
                }
            }

            try (PreparedStatement ps = cn.prepareStatement(countSql)) {
                setSesionFilterParams(ps, fechaInicio, fechaFin, estado);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    total = rs.getInt(1);
                }
            }
        }

        return new PageDTO(lista, pagina, tamanio, total);
    }

    public MovimientoCajaDTO registrarMovimientoCaja(MovimientoCajaDTO movimiento) throws SQLException {
        String sql = "INSERT INTO MovimientosCaja "
                + "(SesionCajaId, VentaId, MetodoPagoId, UsuarioId, TipoMovimiento, Monto, Descripcion, Estado) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, N'ACTIVO')";
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, movimiento.getSesionCajaId());
            if (movimiento.getVentaId() == null) {
                ps.setNull(2, java.sql.Types.INTEGER);
            } else {
                ps.setInt(2, movimiento.getVentaId());
            }
            ps.setInt(3, movimiento.getMetodoPagoId());
            ps.setInt(4, movimiento.getUsuarioId());
            ps.setString(5, movimiento.getTipoMovimiento());
            ps.setBigDecimal(6, movimiento.getMonto());
            ps.setString(7, movimiento.getDescripcion());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return buscarMovimientoPorId(rs.getInt(1));
                }
            }
        }
        return movimiento;
    }

    public MovimientoCajaDTO anularMovimientoCaja(int movimientoCajaId, int usuarioId, String motivo) throws SQLException {
        String sql = "UPDATE MovimientosCaja SET Estado = N'ANULADO', "
                + "Descripcion = CONCAT(ISNULL(Descripcion, N''), N' | Anulado por usuario ', ?, N': ', ?), "
                + "UpdatedAt = GETDATE() "
                + "WHERE MovimientoCajaId = ? AND Estado = N'ACTIVO' AND DeletedAt IS NULL";
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            ps.setString(2, motivo);
            ps.setInt(3, movimientoCajaId);
            ps.executeUpdate();
        }
        return buscarMovimientoPorId(movimientoCajaId);
    }

    public List<MovimientoCajaDTO> listarMovimientosCaja(int sesionCajaId) throws SQLException {
        String sql = selectMovimientoBase()
                + "WHERE mc.SesionCajaId = ? AND mc.DeletedAt IS NULL ORDER BY mc.Fecha DESC";
        List<MovimientoCajaDTO> lista = new ArrayList<MovimientoCajaDTO>();
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, sesionCajaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapMovimiento(rs));
                }
            }
        }
        return lista;
    }

    public ResumenCajaDTO obtenerResumenCaja(int sesionCajaId) throws SQLException {
        String sql = "SELECT sc.SesionCajaId, sc.MontoInicial, sc.MontoContado, sc.Diferencia, "
                + "COALESCE(SUM(CASE WHEN mc.Estado = N'ACTIVO' AND mc.DeletedAt IS NULL AND mc.TipoMovimiento = N'VENTA' THEN mc.Monto ELSE 0 END), 0) AS TotalVentas, "
                + "COALESCE(SUM(CASE WHEN mc.Estado = N'ACTIVO' AND mc.DeletedAt IS NULL AND mc.TipoMovimiento = N'INGRESO' THEN mc.Monto ELSE 0 END), 0) AS TotalIngresos, "
                + "COALESCE(SUM(CASE WHEN mc.Estado = N'ACTIVO' AND mc.DeletedAt IS NULL AND mc.TipoMovimiento = N'EGRESO' THEN mc.Monto ELSE 0 END), 0) AS TotalEgresos, "
                + "COALESCE(SUM(CASE WHEN mc.Estado = N'ACTIVO' AND mc.DeletedAt IS NULL AND mc.TipoMovimiento = N'RETIRO' THEN mc.Monto ELSE 0 END), 0) AS TotalRetiros, "
                + "COALESCE(SUM(CASE WHEN mc.Estado = N'ACTIVO' AND mc.DeletedAt IS NULL AND mc.TipoMovimiento = N'ANULACION' THEN mc.Monto ELSE 0 END), 0) AS TotalAnulaciones, "
                + "COALESCE(SUM(CASE WHEN mc.Estado = N'ACTIVO' AND mc.DeletedAt IS NULL AND mc.TipoMovimiento = N'AJUSTE' THEN mc.Monto ELSE 0 END), 0) AS TotalAjustes "
                + "FROM SesionesCaja sc "
                + "LEFT JOIN MovimientosCaja mc ON mc.SesionCajaId = sc.SesionCajaId "
                + "WHERE sc.SesionCajaId = ? AND sc.DeletedAt IS NULL "
                + "GROUP BY sc.SesionCajaId, sc.MontoInicial, sc.MontoContado, sc.Diferencia";
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, sesionCajaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ResumenCajaDTO dto = new ResumenCajaDTO();
                    dto.setSesionCajaId(rs.getInt("SesionCajaId"));
                    dto.setMontoInicial(rs.getBigDecimal("MontoInicial"));
                    dto.setTotalVentas(rs.getBigDecimal("TotalVentas"));
                    dto.setTotalIngresos(rs.getBigDecimal("TotalIngresos"));
                    dto.setTotalEgresos(rs.getBigDecimal("TotalEgresos"));
                    dto.setTotalRetiros(rs.getBigDecimal("TotalRetiros"));
                    dto.setTotalAnulaciones(rs.getBigDecimal("TotalAnulaciones"));
                    dto.setTotalAjustes(rs.getBigDecimal("TotalAjustes"));
                    dto.setMontoContado(rs.getBigDecimal("MontoContado"));
                    dto.setDiferencia(rs.getBigDecimal("Diferencia"));
                    BigDecimal esperado = valor(dto.getMontoInicial())
                            .add(valor(dto.getTotalVentas()))
                            .add(valor(dto.getTotalIngresos()))
                            .subtract(valor(dto.getTotalEgresos()))
                            .subtract(valor(dto.getTotalRetiros()))
                            .subtract(valor(dto.getTotalAnulaciones()))
                            .add(valor(dto.getTotalAjustes()));
                    dto.setMontoEsperado(esperado);
                    return dto;
                }
            }
        }
        return null;
    }

    private SesionCajaDTO buscarSesionPorId(int sesionCajaId) throws SQLException {
        String sql = selectSesionBase() + "WHERE sc.SesionCajaId = ?";
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, sesionCajaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapSesion(rs);
                }
            }
        }
        return null;
    }

    private MovimientoCajaDTO buscarMovimientoPorId(int movimientoCajaId) throws SQLException {
        String sql = selectMovimientoBase() + "WHERE mc.MovimientoCajaId = ?";
        try (Connection cn = ConexionBD.obtenerConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, movimientoCajaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapMovimiento(rs);
                }
            }
        }
        return null;
    }

    private String selectSesionBase() {
        return "SELECT sc.SesionCajaId, sc.CajaId, c.Nombre AS CajaNombre, "
                + "sc.UsuarioAperturaId, ua.NombreUsuario AS UsuarioAperturaNombre, "
                + "sc.UsuarioCierreId, uc.NombreUsuario AS UsuarioCierreNombre, "
                + "sc.FechaApertura, sc.FechaCierre, sc.MontoInicial, sc.MontoEsperado, "
                + "sc.MontoContado, sc.Diferencia, sc.Estado, sc.ObservacionApertura, "
                + "sc.ObservacionCierre, sc.CreatedAt, sc.UpdatedAt, sc.DeletedAt "
                + "FROM SesionesCaja sc "
                + "INNER JOIN Cajas c ON c.CajaId = sc.CajaId "
                + "INNER JOIN Usuarios ua ON ua.UsuarioId = sc.UsuarioAperturaId "
                + "LEFT JOIN Usuarios uc ON uc.UsuarioId = sc.UsuarioCierreId ";
    }

    private String selectMovimientoBase() {
        return "SELECT mc.MovimientoCajaId, mc.SesionCajaId, mc.VentaId, mc.MetodoPagoId, "
                + "mp.Nombre AS MetodoPagoNombre, mc.UsuarioId, u.NombreUsuario AS UsuarioNombre, "
                + "mc.TipoMovimiento, mc.Monto, mc.Descripcion, mc.Fecha, mc.Estado, "
                + "mc.CreatedAt, mc.UpdatedAt, mc.DeletedAt "
                + "FROM MovimientosCaja mc "
                + "INNER JOIN MetodosPago mp ON mp.MetodoPagoId = mc.MetodoPagoId "
                + "INNER JOIN Usuarios u ON u.UsuarioId = mc.UsuarioId ";
    }

    private CajaDTO mapCaja(ResultSet rs) throws SQLException {
        CajaDTO dto = new CajaDTO();
        dto.setCajaId(rs.getInt("CajaId"));
        dto.setNombre(rs.getString("Nombre"));
        dto.setDescripcion(rs.getString("Descripcion"));
        dto.setActiva(rs.getBoolean("Activa"));
        dto.setCreatedAt(rs.getTimestamp("CreatedAt"));
        dto.setUpdatedAt(rs.getTimestamp("UpdatedAt"));
        dto.setDeletedAt(rs.getTimestamp("DeletedAt"));
        return dto;
    }

    private SesionCajaDTO mapSesion(ResultSet rs) throws SQLException {
        SesionCajaDTO dto = new SesionCajaDTO();
        dto.setSesionCajaId(rs.getInt("SesionCajaId"));
        dto.setCajaId(rs.getInt("CajaId"));
        dto.setCajaNombre(rs.getString("CajaNombre"));
        dto.setUsuarioAperturaId(rs.getInt("UsuarioAperturaId"));
        dto.setUsuarioAperturaNombre(rs.getString("UsuarioAperturaNombre"));
        int usuarioCierreId = rs.getInt("UsuarioCierreId");
        dto.setUsuarioCierreId(rs.wasNull() ? null : usuarioCierreId);
        dto.setUsuarioCierreNombre(rs.getString("UsuarioCierreNombre"));
        dto.setFechaApertura(rs.getTimestamp("FechaApertura"));
        dto.setFechaCierre(rs.getTimestamp("FechaCierre"));
        dto.setMontoInicial(rs.getBigDecimal("MontoInicial"));
        dto.setMontoEsperado(rs.getBigDecimal("MontoEsperado"));
        dto.setMontoContado(rs.getBigDecimal("MontoContado"));
        dto.setDiferencia(rs.getBigDecimal("Diferencia"));
        dto.setEstado(rs.getString("Estado"));
        dto.setObservacionApertura(rs.getString("ObservacionApertura"));
        dto.setObservacionCierre(rs.getString("ObservacionCierre"));
        dto.setCreatedAt(rs.getTimestamp("CreatedAt"));
        dto.setUpdatedAt(rs.getTimestamp("UpdatedAt"));
        dto.setDeletedAt(rs.getTimestamp("DeletedAt"));
        return dto;
    }

    private MovimientoCajaDTO mapMovimiento(ResultSet rs) throws SQLException {
        MovimientoCajaDTO dto = new MovimientoCajaDTO();
        dto.setMovimientoCajaId(rs.getInt("MovimientoCajaId"));
        dto.setSesionCajaId(rs.getInt("SesionCajaId"));
        int ventaId = rs.getInt("VentaId");
        dto.setVentaId(rs.wasNull() ? null : ventaId);
        dto.setMetodoPagoId(rs.getInt("MetodoPagoId"));
        dto.setMetodoPagoNombre(rs.getString("MetodoPagoNombre"));
        dto.setUsuarioId(rs.getInt("UsuarioId"));
        dto.setUsuarioNombre(rs.getString("UsuarioNombre"));
        dto.setTipoMovimiento(rs.getString("TipoMovimiento"));
        dto.setMonto(rs.getBigDecimal("Monto"));
        dto.setDescripcion(rs.getString("Descripcion"));
        dto.setFecha(rs.getTimestamp("Fecha"));
        dto.setEstado(rs.getString("Estado"));
        dto.setCreatedAt(rs.getTimestamp("CreatedAt"));
        dto.setUpdatedAt(rs.getTimestamp("UpdatedAt"));
        dto.setDeletedAt(rs.getTimestamp("DeletedAt"));
        return dto;
    }

    private BigDecimal valor(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }

    private String sesionWhere(Date fechaInicio, Date fechaFin, String estado) {
        StringBuilder where = new StringBuilder("WHERE sc.DeletedAt IS NULL ");
        if (fechaInicio != null) {
            where.append("AND sc.FechaApertura >= ? ");
        }
        if (fechaFin != null) {
            where.append("AND sc.FechaApertura < ? ");
        }
        if (estado != null && !estado.trim().isEmpty()) {
            where.append("AND sc.Estado = ? ");
        }
        return where.toString();
    }

    private int setSesionFilterParams(PreparedStatement ps, Date fechaInicio, Date fechaFin, String estado)
            throws SQLException {
        int index = 1;
        if (fechaInicio != null) {
            ps.setTimestamp(index++, new Timestamp(fechaInicio.getTime()));
        }
        if (fechaFin != null) {
            ps.setTimestamp(index++, new Timestamp(fechaFin.getTime()));
        }
        if (estado != null && !estado.trim().isEmpty()) {
            ps.setString(index++, estado.trim());
        }
        return index;
    }
}
