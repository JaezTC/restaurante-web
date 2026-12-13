package pe.restaurante.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import pe.restaurante.modelo.Camarero;

public class CamareroDAOJdbc implements CamareroDAO {

    private final ConexionBD conexion;

    public CamareroDAOJdbc(ConexionBD conexion) {
        this.conexion = conexion;
    }

    @Override
    public List<Camarero> listarTodos() {
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement("SELECT dni, nombres FROM camarero ORDER BY nombres");
             ResultSet rs = ps.executeQuery()) {
            List<Camarero> camareros = new ArrayList<>();
            while (rs.next()) {
                camareros.add(new Camarero(rs.getString("dni"), rs.getString("nombres")));
            }
            return camareros;
        } catch (SQLException e) {
            throw new DatosException("Error al listar camareros", e);
        }
    }

    @Override
    public Optional<Camarero> buscarPorDni(String dni) {
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement("SELECT dni, nombres FROM camarero WHERE dni = ?")) {
            ps.setString(1, dni);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(new Camarero(rs.getString("dni"), rs.getString("nombres")))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatosException("Error al buscar el camarero " + dni, e);
        }
    }
}
