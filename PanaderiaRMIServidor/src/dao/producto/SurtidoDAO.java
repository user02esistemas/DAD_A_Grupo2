package dao.producto;

import config.ConexionBD;
import dto.common.PageDTO;
import dto.producto.SurtidoDTO;
import dto.producto.SurtidoSugerenciaDTO;
import dto.producto.SurtidoSugerenciaItemDTO;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/** Persistencia SQL Server de surtidos y sus relaciones con productos. */
public class SurtidoDAO {

    public List<SurtidoDTO> listar() throws SQLException {
        String sql = selectBase() + " WHERE s.DeletedAt IS NULL ORDER BY s.Nombre";
        List<SurtidoDTO> lista = new ArrayList<SurtidoDTO>();
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapSurtido(rs));
        }
        return lista;
    }

    public PageDTO listarPaginado(String texto, String estado, int page, int size, String sort, String dir) throws SQLException {
        String filtro = texto == null ? "" : texto.trim();
        int pagina = Math.max(1, page);
        int tamanio = Math.max(1, Math.min(100, size));
        String where = " WHERE " + estadoCondition(estado) + " AND (? = '' OR s.Nombre LIKE ?) ";
        String sortColumn = sortColumn(sort);
        String orderBy = sortColumn + " " + direction(dir);
        if (!"s.SurtidoId".equals(sortColumn)) orderBy += ", s.SurtidoId DESC";
        String sql = selectBase() + where + " ORDER BY " + orderBy
                + " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        String countSql = "SELECT COUNT(*) FROM Surtidos s " + where;
        List<SurtidoDTO> lista = new ArrayList<SurtidoDTO>();
        int total;
        try (Connection cn = ConexionBD.obtenerConexion()) {
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                setTextParams(ps, filtro);
                ps.setInt(3, (pagina - 1) * tamanio);
                ps.setInt(4, tamanio);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) lista.add(mapSurtido(rs));
                }
            }
            try (PreparedStatement ps = cn.prepareStatement(countSql)) {
                setTextParams(ps, filtro);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    total = rs.getInt(1);
                }
            }
        }
        return new PageDTO(lista, pagina, tamanio, total);
    }

    public SurtidoDTO buscarPorId(int surtidoId) throws SQLException {
        String sql = selectBase() + " WHERE s.SurtidoId = ?";
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, surtidoId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                SurtidoDTO surtido = mapSurtido(rs);
                surtido.setProductoIds(listarProductoIds(cn, surtidoId));
                return surtido;
            }
        }
    }

    public SurtidoDTO registrar(SurtidoDTO surtido) throws SQLException {
        List<Integer> productos = validarSurtido(surtido);
        try (Connection cn = ConexionBD.obtenerConexion()) {
            cn.setAutoCommit(false);
            try {
                validarNombreDisponible(cn, surtido.getNombre(), null);
                validarProductosActivos(cn, productos);
                int surtidoId = insertarSurtido(cn, surtido.getNombre(), productos.size());
                sincronizarProductos(cn, surtidoId, productos);
                cn.commit();
                return buscarPorId(surtidoId);
            } catch (SQLException | RuntimeException ex) {
                cn.rollback();
                throw ex;
            } finally {
                cn.setAutoCommit(true);
            }
        }
    }

    public SurtidoDTO actualizar(SurtidoDTO surtido) throws SQLException {
        List<Integer> productos = validarSurtido(surtido);
        try (Connection cn = ConexionBD.obtenerConexion()) {
            cn.setAutoCommit(false);
            try {
                validarNombreDisponible(cn, surtido.getNombre(), surtido.getSurtidoId());
                validarProductosActivos(cn, productos);
                String sql = "UPDATE Surtidos SET Nombre = ?, CantidadItems = ?, UpdatedAt = GETDATE() "
                        + "WHERE SurtidoId = ? AND DeletedAt IS NULL";
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setString(1, surtido.getNombre().trim());
                    ps.setInt(2, productos.size());
                    ps.setInt(3, surtido.getSurtidoId());
                    if (ps.executeUpdate() == 0) {
                        cn.rollback();
                        return null;
                    }
                }
                sincronizarProductos(cn, surtido.getSurtidoId(), productos);
                cn.commit();
                return buscarPorId(surtido.getSurtidoId());
            } catch (SQLException | RuntimeException ex) {
                cn.rollback();
                throw ex;
            } finally {
                cn.setAutoCommit(true);
            }
        }
    }

    public boolean desactivar(int surtidoId) throws SQLException {
        try (Connection cn = ConexionBD.obtenerConexion()) {
            cn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = cn.prepareStatement("UPDATE Surtidos SET DeletedAt = GETDATE(), UpdatedAt = GETDATE() WHERE SurtidoId = ? AND DeletedAt IS NULL")) {
                    ps.setInt(1, surtidoId);
                    if (ps.executeUpdate() == 0) {
                        cn.rollback();
                        return false;
                    }
                }
                try (PreparedStatement ps = cn.prepareStatement("UPDATE ProductosPorSurtido SET DeletedAt = GETDATE(), UpdatedAt = GETDATE() WHERE SurtidoId = ? AND DeletedAt IS NULL")) {
                    ps.setInt(1, surtidoId);
                    ps.executeUpdate();
                }
                cn.commit();
                return true;
            } catch (SQLException ex) {
                cn.rollback();
                throw ex;
            } finally { cn.setAutoCommit(true); }
        }
    }

    public boolean activar(int surtidoId) throws SQLException {
        try (Connection cn = ConexionBD.obtenerConexion()) {
            cn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = cn.prepareStatement("UPDATE Surtidos SET DeletedAt = NULL, UpdatedAt = GETDATE() WHERE SurtidoId = ? AND DeletedAt IS NOT NULL")) {
                    ps.setInt(1, surtidoId);
                    if (ps.executeUpdate() == 0) {
                        cn.rollback();
                        return false;
                    }
                }
                try (PreparedStatement ps = cn.prepareStatement("UPDATE ps SET ps.DeletedAt = NULL, ps.UpdatedAt = GETDATE() FROM ProductosPorSurtido ps INNER JOIN Productos p ON p.ProductoId = ps.ProductoId WHERE ps.SurtidoId = ? AND p.DeletedAt IS NULL")) {
                    ps.setInt(1, surtidoId);
                    ps.executeUpdate();
                }
                cn.commit();
                return true;
            } catch (SQLException ex) {
                cn.rollback();
                throw ex;
            } finally { cn.setAutoCommit(true); }
        }
    }

    public SurtidoSugerenciaDTO sugerir(int surtidoId, BigDecimal presupuesto, int nombrePrecioId) throws SQLException {
        if (presupuesto == null || presupuesto.compareTo(BigDecimal.ZERO) <= 0 || nombrePrecioId <= 0) {
            throw new IllegalArgumentException("El presupuesto y la lista de precio son obligatorios.");
        }
        SurtidoDTO surtido = buscarActivoPorId(surtidoId);
        if (surtido == null) throw new IllegalArgumentException("Surtido no encontrado o inactivo.");
        List<Candidato> candidatos = listarCandidatos(surtidoId, nombrePrecioId);
        if (candidatos.isEmpty()) throw new IllegalArgumentException("El surtido no tiene productos disponibles con la lista de precio seleccionada.");

        Map<Integer, SurtidoSugerenciaItemDTO> seleccionados = new LinkedHashMap<Integer, SurtidoSugerenciaItemDTO>();
        BigDecimal total = BigDecimal.ZERO;
        int unidades = 0;
        while (unidades < surtido.getCantidadItems()) {
            List<Candidato> disponibles = new ArrayList<Candidato>();
            for (Candidato candidato : candidatos) {
                SurtidoSugerenciaItemDTO item = seleccionados.get(candidato.productoId);
                int cantidadActual = item == null ? 0 : item.getCantidad();
                if (cantidadActual < candidato.stock && total.add(candidato.precio).compareTo(presupuesto) <= 0) disponibles.add(candidato);
            }
            if (disponibles.isEmpty()) break;
            Candidato elegido = disponibles.get(ThreadLocalRandom.current().nextInt(disponibles.size()));
            SurtidoSugerenciaItemDTO item = seleccionados.get(elegido.productoId);
            if (item == null) {
                item = elegido.toItem();
                seleccionados.put(elegido.productoId, item);
            }
            item.setCantidad(item.getCantidad() + 1);
            item.setSubtotal(item.getPrecioUnitario().multiply(BigDecimal.valueOf(item.getCantidad())));
            total = total.add(elegido.precio);
            unidades++;
        }

        boolean aproximado = false;
        if (seleccionados.isEmpty()) {
            Candidato masBarato = candidatos.get(0);
            for (Candidato candidato : candidatos) if (candidato.precio.compareTo(masBarato.precio) < 0) masBarato = candidato;
            SurtidoSugerenciaItemDTO item = masBarato.toItem();
            item.setCantidad(1);
            item.setSubtotal(item.getPrecioUnitario());
            seleccionados.put(item.getProductoId(), item);
            total = item.getSubtotal();
            aproximado = true;
        }

        SurtidoSugerenciaDTO resultado = new SurtidoSugerenciaDTO();
        resultado.setSurtido(surtido);
        resultado.setProductos(new ArrayList<SurtidoSugerenciaItemDTO>(seleccionados.values()));
        resultado.setPresupuesto(presupuesto);
        resultado.setTotal(total);
        resultado.setCumplePresupuesto(total.compareTo(presupuesto) <= 0);
        resultado.setAproximado(aproximado);
        resultado.setMensaje(aproximado ? "No hubo productos dentro del presupuesto; se propone el producto mas economico." : unidades < surtido.getCantidadItems() ? "Se generaron menos items por limite de presupuesto o stock." : "Surtido generado para el presupuesto indicado.");
        return resultado;
    }

    private String selectBase() { return "SELECT s.SurtidoId, s.Nombre, s.CantidadItems, s.CreatedAt, s.UpdatedAt, s.DeletedAt FROM Surtidos s"; }
    private void setTextParams(PreparedStatement ps, String filtro) throws SQLException { ps.setString(1, filtro); ps.setString(2, "%" + filtro + "%"); }
    private String estadoCondition(String estado) { return "inactivos".equalsIgnoreCase(estado) ? "s.DeletedAt IS NOT NULL" : "todos".equalsIgnoreCase(estado) ? "1 = 1" : "s.DeletedAt IS NULL"; }
    private String sortColumn(String sort) { return "nombre".equalsIgnoreCase(sort) ? "s.Nombre" : "cantidadItems".equalsIgnoreCase(sort) ? "s.CantidadItems" : "updatedAt".equalsIgnoreCase(sort) ? "s.UpdatedAt" : "s.SurtidoId"; }
    private String direction(String dir) { return "asc".equalsIgnoreCase(dir) ? "ASC" : "DESC"; }
    private SurtidoDTO mapSurtido(ResultSet rs) throws SQLException { SurtidoDTO dto = new SurtidoDTO(); dto.setSurtidoId(rs.getInt("SurtidoId")); dto.setNombre(rs.getString("Nombre")); dto.setCantidadItems(rs.getInt("CantidadItems")); dto.setCreatedAt(rs.getTimestamp("CreatedAt")); dto.setUpdatedAt(rs.getTimestamp("UpdatedAt")); dto.setDeletedAt(rs.getTimestamp("DeletedAt")); return dto; }

    private List<Integer> validarSurtido(SurtidoDTO surtido) {
        if (surtido == null || surtido.getNombre() == null || surtido.getNombre().trim().isEmpty()) throw new IllegalArgumentException("El nombre del surtido es obligatorio.");
        LinkedHashSet<Integer> ids = new LinkedHashSet<Integer>();
        if (surtido.getProductoIds() != null) for (Integer id : surtido.getProductoIds()) if (id != null && id.intValue() > 0) ids.add(id);
        if (ids.isEmpty()) throw new IllegalArgumentException("Seleccione al menos un producto para el surtido.");
        return new ArrayList<Integer>(ids);
    }

    private void validarNombreDisponible(Connection cn, String nombre, Integer surtidoId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Surtidos WHERE Nombre = ?" + (surtidoId == null ? "" : " AND SurtidoId <> ?");
        try (PreparedStatement ps = cn.prepareStatement(sql)) { ps.setString(1, nombre.trim()); if (surtidoId != null) ps.setInt(2, surtidoId); try (ResultSet rs = ps.executeQuery()) { rs.next(); if (rs.getInt(1) > 0) throw new IllegalArgumentException("Ya existe un surtido con ese nombre."); } }
    }

    private void validarProductosActivos(Connection cn, List<Integer> ids) throws SQLException {
        for (Integer id : ids) try (PreparedStatement ps = cn.prepareStatement("SELECT COUNT(*) FROM Productos WHERE ProductoId = ? AND DeletedAt IS NULL")) { ps.setInt(1, id); try (ResultSet rs = ps.executeQuery()) { rs.next(); if (rs.getInt(1) == 0) throw new IllegalArgumentException("Uno de los productos seleccionados no esta disponible."); } }
    }

    private int insertarSurtido(Connection cn, String nombre, int cantidadItems) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("INSERT INTO Surtidos (Nombre, CantidadItems, CreatedAt, UpdatedAt) VALUES (?, ?, GETDATE(), GETDATE())", Statement.RETURN_GENERATED_KEYS)) { ps.setString(1, nombre.trim()); ps.setInt(2, cantidadItems); ps.executeUpdate(); try (ResultSet rs = ps.getGeneratedKeys()) { if (rs.next()) return rs.getInt(1); } }
        throw new SQLException("No se pudo obtener el identificador del surtido.");
    }

    private void sincronizarProductos(Connection cn, int surtidoId, List<Integer> ids) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("UPDATE ProductosPorSurtido SET DeletedAt = GETDATE(), UpdatedAt = GETDATE() WHERE SurtidoId = ? AND DeletedAt IS NULL")) { ps.setInt(1, surtidoId); ps.executeUpdate(); }
        for (Integer productoId : ids) {
            int actualizados;
            try (PreparedStatement ps = cn.prepareStatement("UPDATE ProductosPorSurtido SET DeletedAt = NULL, UpdatedAt = GETDATE() WHERE SurtidoId = ? AND ProductoId = ?")) { ps.setInt(1, surtidoId); ps.setInt(2, productoId); actualizados = ps.executeUpdate(); }
            if (actualizados == 0) try (PreparedStatement ps = cn.prepareStatement("INSERT INTO ProductosPorSurtido (ProductoId, SurtidoId, CreatedAt, UpdatedAt) VALUES (?, ?, GETDATE(), GETDATE())")) { ps.setInt(1, productoId); ps.setInt(2, surtidoId); ps.executeUpdate(); }
        }
    }

    private List<Integer> listarProductoIds(Connection cn, int surtidoId) throws SQLException {
        List<Integer> ids = new ArrayList<Integer>();
        try (PreparedStatement ps = cn.prepareStatement("SELECT ProductoId FROM ProductosPorSurtido WHERE SurtidoId = ? AND DeletedAt IS NULL ORDER BY ProductoId")) { ps.setInt(1, surtidoId); try (ResultSet rs = ps.executeQuery()) { while (rs.next()) ids.add(rs.getInt(1)); } }
        return ids;
    }

    private SurtidoDTO buscarActivoPorId(int surtidoId) throws SQLException {
        String sql = selectBase() + " WHERE s.SurtidoId = ? AND s.DeletedAt IS NULL";
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) { ps.setInt(1, surtidoId); try (ResultSet rs = ps.executeQuery()) { if (!rs.next()) return null; SurtidoDTO dto = mapSurtido(rs); dto.setProductoIds(listarProductoIds(cn, surtidoId)); return dto; } }
    }

    private List<Candidato> listarCandidatos(int surtidoId, int nombrePrecioId) throws SQLException {
        String sql = "SELECT p.ProductoId, p.Nombre, p.Stock, u.Abreviatura, pr.Precio "
                + "FROM ProductosPorSurtido ps INNER JOIN Productos p ON p.ProductoId = ps.ProductoId "
                + "INNER JOIN UnidadesMedida u ON u.UnidadMedidaId = p.UnidadMedidaId "
                + "INNER JOIN Precios pr ON pr.ProductoId = p.ProductoId AND pr.NombreId = ? AND pr.DeletedAt IS NULL "
                + "WHERE ps.SurtidoId = ? AND ps.DeletedAt IS NULL AND p.DeletedAt IS NULL AND p.Stock > 0 AND pr.Precio > 0";
        List<Candidato> candidatos = new ArrayList<Candidato>();
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) { ps.setInt(1, nombrePrecioId); ps.setInt(2, surtidoId); try (ResultSet rs = ps.executeQuery()) { while (rs.next()) candidatos.add(new Candidato(rs)); } }
        return candidatos;
    }

    private static final class Candidato {
        private final int productoId; private final String nombre; private final int stock; private final String unidad; private final BigDecimal precio;
        Candidato(ResultSet rs) throws SQLException { productoId = rs.getInt("ProductoId"); nombre = rs.getString("Nombre"); stock = rs.getInt("Stock"); unidad = rs.getString("Abreviatura"); precio = rs.getBigDecimal("Precio"); }
        SurtidoSugerenciaItemDTO toItem() { SurtidoSugerenciaItemDTO dto = new SurtidoSugerenciaItemDTO(); dto.setProductoId(productoId); dto.setProductoNombre(nombre); dto.setStock(stock); dto.setUnidadMedidaAbreviatura(unidad); dto.setPrecioUnitario(precio); dto.setCantidad(0); dto.setSubtotal(BigDecimal.ZERO); return dto; }
    }
}
