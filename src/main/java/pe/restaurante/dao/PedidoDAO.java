package pe.restaurante.dao;

import java.util.List;
import java.util.Optional;
import pe.restaurante.modelo.EstadoPedido;
import pe.restaurante.modelo.Pedido;

public interface PedidoDAO {

    /** Guarda el pedido con sus detalles en una sola transacción y le asigna id. */
    Pedido guardar(Pedido pedido);

    Optional<Pedido> buscarPorId(long id);

    List<Pedido> listarPorEstado(EstadoPedido estado);

    void actualizarEstado(long id, EstadoPedido estado);
}
