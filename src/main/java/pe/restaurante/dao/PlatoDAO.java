package pe.restaurante.dao;

import java.util.List;
import java.util.Optional;
import pe.restaurante.modelo.Plato;

public interface PlatoDAO {

    List<Plato> listarTodos();

    Optional<Plato> buscarPorCodigo(String codigo);
}
