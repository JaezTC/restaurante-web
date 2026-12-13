package pe.restaurante.servicio;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import pe.restaurante.dao.CamareroDAO;
import pe.restaurante.dao.PedidoDAO;
import pe.restaurante.dao.PlatoDAO;
import pe.restaurante.modelo.DetallePedido;
import pe.restaurante.modelo.EstadoPedido;
import pe.restaurante.modelo.Pedido;
import pe.restaurante.modelo.Plato;

/**
 * Módulo 1: Registro de Pedidos.
 * Valida y registra las peticiones de los comensales y calcula el presupuesto inicial.
 */
public class PedidoService {

    private final PedidoDAO pedidoDAO;
    private final PlatoDAO platoDAO;
    private final CamareroDAO camareroDAO;
    private final int numeroMesas;
    private final Clock reloj;

    public PedidoService(PedidoDAO pedidoDAO, PlatoDAO platoDAO, CamareroDAO camareroDAO,
                         int numeroMesas, Clock reloj) {
        if (numeroMesas <= 0) {
            throw new IllegalArgumentException("El restaurante debe tener al menos una mesa");
        }
        this.pedidoDAO = pedidoDAO;
        this.platoDAO = platoDAO;
        this.camareroDAO = camareroDAO;
        this.numeroMesas = numeroMesas;
        this.reloj = reloj;
    }

    /** Presupuesto que el camarero indica a los comensales antes de confirmar. */
    public BigDecimal calcularPresupuesto(List<ItemSolicitado> items) {
        return construirPedido(1, "", items).getTotal();
    }

    public Pedido registrarPedido(int numeroMesa, String dniCamarero, List<ItemSolicitado> items) {
        validarMesa(numeroMesa);
        validarCamarero(dniCamarero);
        Pedido pedido = construirPedido(numeroMesa, dniCamarero, items);
        return pedidoDAO.guardar(pedido);
    }

    public List<Pedido> listarPendientesDePago() {
        return pedidoDAO.listarPorEstado(EstadoPedido.REGISTRADO);
    }

    public int getNumeroMesas() {
        return numeroMesas;
    }

    private Pedido construirPedido(int numeroMesa, String dniCamarero, List<ItemSolicitado> items) {
        if (items == null || items.isEmpty()) {
            throw new ValidacionException("El pedido debe tener al menos un plato");
        }
        Pedido pedido = new Pedido(numeroMesa, dniCamarero, LocalDateTime.now(reloj));
        for (ItemSolicitado item : items) {
            pedido.agregarDetalle(crearDetalle(item));
        }
        return pedido;
    }

    private DetallePedido crearDetalle(ItemSolicitado item) {
        if (item.cantidad() <= 0) {
            throw new ValidacionException("La cantidad de " + item.codigoPlato() + " debe ser mayor que cero");
        }
        Plato plato = platoDAO.buscarPorCodigo(item.codigoPlato())
                .orElseThrow(() -> new ValidacionException("El plato " + item.codigoPlato() + " no existe en la carta"));
        return new DetallePedido(plato, item.cantidad());
    }

    private void validarMesa(int numeroMesa) {
        if (numeroMesa < 1 || numeroMesa > numeroMesas) {
            throw new ValidacionException("La mesa debe estar entre 1 y " + numeroMesas);
        }
    }

    private void validarCamarero(String dniCamarero) {
        if (dniCamarero == null || camareroDAO.buscarPorDni(dniCamarero).isEmpty()) {
            throw new ValidacionException("El camarero no está registrado");
        }
    }
}
