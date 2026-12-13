package pe.restaurante.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import pe.restaurante.modelo.DetallePedido;
import pe.restaurante.modelo.EstadoPedido;
import pe.restaurante.modelo.Pedido;

public class PedidoDAOJdbc implements PedidoDAO {

    private static final String INSERTAR_PEDIDO =
            "INSERT INTO pedido (numero_mesa, dni_camarero, fecha_hora, estado, total) VALUES (?, ?, ?, ?, ?)";
    private static final String INSERTAR_DETALLE =
            "INSERT INTO detalle_pedido (id_pedido, codigo_plato, cantidad, precio_unitario, subtotal) "
            + "VALUES (?, ?, ?, ?, ?)";
    private static final String SELECCIONAR_PEDIDO =
            "SELECT id, numero_mesa, dni_camarero, fecha_hora, estado FROM pedido";
    private static final String SELECCIONAR_DETALLES =
            "SELECT d.cantidad, d.precio_unitario, p.codigo, p.nombre, p.categoria, p.precio, p.requiere_cocina "
            + "FROM detalle_pedido d JOIN plato p ON p.codigo = d.codigo_plato WHERE d.id_pedido = ? ORDER BY d.id";

    private final ConexionBD conexion;

    public PedidoDAOJdbc(ConexionBD conexion) {
        this.conexion = conexion;
    }

    @Override
    public Pedido guardar(Pedido pedido) {
        try (Connection cn = conexion.abrir()) {
            cn.setAutoCommit(false);
            try {
                long id = insertarCabecera(cn, pedido);
                insertarDetalles(cn, id, pedido.getDetalles());
                cn.commit();
                pedido.setId(id);
                return pedido;
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DatosException("Error al guardar el pedido", e);
        }
    }

    private long insertarCabecera(Connection cn, Pedido pedido) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(INSERTAR_PEDIDO, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, pedido.getNumeroMesa());
            ps.setString(2, pedido.getDniCamarero());
            ps.setTimestamp(3, Timestamp.valueOf(pedido.getFechaHora()));
            ps.setString(4, pedido.getEstado().name());
            ps.setBigDecimal(5, pedido.getTotal());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (!claves.next()) {
                    throw new SQLException("La base de datos no devolvió el id del pedido");
                }
                return claves.getLong(1);
            }
        }
    }

    private void insertarDetalles(Connection cn, long idPedido, List<DetallePedido> detalles) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(INSERTAR_DETALLE)) {
            for (DetallePedido detalle : detalles) {
                ps.setLong(1, idPedido);
                ps.setString(2, detalle.getPlato().getCodigo());
                ps.setInt(3, detalle.getCantidad());
                ps.setBigDecimal(4, detalle.getPrecioUnitario());
                ps.setBigDecimal(5, detalle.getSubtotal());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    @Override
    public Optional<Pedido> buscarPorId(long id) {
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement(SELECCIONAR_PEDIDO + " WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapearConDetalles(cn, rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatosException("Error al buscar el pedido " + id, e);
        }
    }

    @Override
    public List<Pedido> listarPorEstado(EstadoPedido estado) {
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement(
                     SELECCIONAR_PEDIDO + " WHERE estado = ? ORDER BY fecha_hora, numero_mesa")) {
            ps.setString(1, estado.name());
            try (ResultSet rs = ps.executeQuery()) {
                List<Pedido> pedidos = new ArrayList<>();
                while (rs.next()) {
                    pedidos.add(mapearConDetalles(cn, rs));
                }
                return pedidos;
            }
        } catch (SQLException e) {
            throw new DatosException("Error al listar pedidos", e);
        }
    }

    @Override
    public void actualizarEstado(long id, EstadoPedido estado) {
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement("UPDATE pedido SET estado = ? WHERE id = ?")) {
            ps.setString(1, estado.name());
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatosException("Error al actualizar el pedido " + id, e);
        }
    }

    private Pedido mapearConDetalles(Connection cn, ResultSet rs) throws SQLException {
        Pedido pedido = new Pedido(
                rs.getInt("numero_mesa"),
                rs.getString("dni_camarero"),
                rs.getTimestamp("fecha_hora").toLocalDateTime());
        pedido.setId(rs.getLong("id"));
        pedido.setEstado(EstadoPedido.valueOf(rs.getString("estado")));
        cargarDetalles(cn, pedido);
        return pedido;
    }

    private void cargarDetalles(Connection cn, Pedido pedido) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(SELECCIONAR_DETALLES)) {
            ps.setLong(1, pedido.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    pedido.agregarDetalle(new DetallePedido(
                            PlatoDAOJdbc.mapear(rs), rs.getInt("cantidad"), rs.getBigDecimal("precio_unitario")));
                }
            }
        }
    }
}
