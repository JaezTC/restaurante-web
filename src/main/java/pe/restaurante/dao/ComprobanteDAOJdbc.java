package pe.restaurante.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import pe.restaurante.modelo.Comprobante;
import pe.restaurante.modelo.TipoComprobante;

public class ComprobanteDAOJdbc implements ComprobanteDAO {

    private static final String INSERTAR =
            "INSERT INTO comprobante (id_pedido, tipo, numero, documento_cliente, nombre_cliente, "
            + "base_imponible, igv, total, fecha_emision) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private final ConexionBD conexion;

    public ComprobanteDAOJdbc(ConexionBD conexion) {
        this.conexion = conexion;
    }

    @Override
    public Comprobante guardar(Comprobante c) {
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement(INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, c.idPedido());
            ps.setString(2, c.tipo().name());
            ps.setString(3, c.numero());
            ps.setString(4, c.documentoCliente());
            ps.setString(5, c.nombreCliente());
            ps.setBigDecimal(6, c.importes().baseImponible());
            ps.setBigDecimal(7, c.importes().igv());
            ps.setBigDecimal(8, c.importes().total());
            ps.setTimestamp(9, Timestamp.valueOf(c.fechaEmision()));
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (!claves.next()) {
                    throw new SQLException("La base de datos no devolvió el id del comprobante");
                }
                return c.conId(claves.getLong(1));
            }
        } catch (SQLException e) {
            throw new DatosException("Error al guardar el comprobante", e);
        }
    }

    @Override
    public int siguienteCorrelativo(TipoComprobante tipo) {
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement("SELECT COUNT(*) FROM comprobante WHERE tipo = ?")) {
            ps.setString(1, tipo.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) + 1 : 1;
            }
        } catch (SQLException e) {
            throw new DatosException("Error al obtener el correlativo", e);
        }
    }
}
