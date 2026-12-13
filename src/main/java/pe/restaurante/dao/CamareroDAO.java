package pe.restaurante.dao;

import java.util.List;
import java.util.Optional;
import pe.restaurante.modelo.Camarero;

public interface CamareroDAO {

    List<Camarero> listarTodos();

    Optional<Camarero> buscarPorDni(String dni);
}
