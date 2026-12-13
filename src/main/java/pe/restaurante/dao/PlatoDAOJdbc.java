package pe.restaurante.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import pe.restaurante.modelo.Plato;

public class PlatoDAOJdbc implements PlatoDAO {

    private static final String COLUMNAS = "SELECT codigo, nombre, categoria, precio, requiere_cocina FROM plato";

    private final ConexionBD conexion;

    public PlatoDAOJdbc(ConexionBD conexion) {
        this.conexion = conexion;
    }

    @Override
    public List<Plato> listarTodos() {
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement(COLUMNAS + " ORDER BY categoria, nombre");
             ResultSet rs = ps.executeQuery()) {
            List<Plato> platos = new ArrayList<>();
            while (rs.next()) {
                platos.add(mapear(rs));
            }
            return platos;
        } catch (SQLException e) {
            throw new DatosException("Error al listar platos", e);
        }
    }

    @Override
    public Optional<Plato> buscarPorCodigo(String codigo) {
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement(COLUMNAS + " WHERE codigo = ?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatosException("Error al buscar el plato " + codigo, e);
        }
    }

    static Plato mapear(ResultSet rs) throws SQLException {
        return new Plato(
                rs.getString("codigo"),
                rs.getString("nombre"),
                rs.getString("categoria"),
                rs.getBigDecimal("precio"),
                rs.getBoolean("requiere_cocina"));
    }
}
