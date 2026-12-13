package pe.restaurante.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.restaurante.EntornoPrueba;
import pe.restaurante.modelo.DetallePedido;
import pe.restaurante.modelo.EstadoPedido;
import pe.restaurante.modelo.Pedido;
import pe.restaurante.modelo.Plato;

/** Pruebas de integración de la capa DAO contra H2 (SQL real). */
class PedidoDAOJdbcTest {

    private EntornoPrueba entorno;

    @BeforeEach
    void preparar() {
        entorno = new EntornoPrueba();
    }

    @Test
    @DisplayName("CP08 - Guarda y recupera un pedido con sus detalles (persistencia SQL)")
    void cp08GuardaYRecuperaPedido() {
        Plato lomo = entorno.platoDAO.buscarPorCodigo("P001").orElseThrow();
        Plato chicha = entorno.platoDAO.buscarPorCodigo("B001").orElseThrow();
        Pedido pedido = new Pedido(3, EntornoPrueba.DNI_CAMARERO, LocalDateTime.of(2026, 12, 2, 13, 0));
        pedido.agregarDetalle(new DetallePedido(lomo, 2));
        pedido.agregarDetalle(new DetallePedido(chicha, 1));

        long id = entorno.pedidoDAO.guardar(pedido).getId();
        Pedido leido = entorno.pedidoDAO.buscarPorId(id).orElseThrow();

        assertEquals(3, leido.getNumeroMesa());
        assertEquals(2, leido.getDetalles().size());
        assertEquals("Lomo saltado", leido.getDetalles().get(0).getPlato().getNombre());
        assertEquals(new BigDecimal("79.00"), leido.getTotal());
        assertEquals(1, entorno.pedidoDAO.listarPorEstado(EstadoPedido.REGISTRADO).size());

        entorno.pedidoDAO.actualizarEstado(id, EstadoPedido.PAGADO);
        assertTrue(entorno.pedidoDAO.buscarPorId(id).orElseThrow().estaPagado());
        assertTrue(entorno.pedidoDAO.listarPorEstado(EstadoPedido.REGISTRADO).isEmpty());
    }

    @Test
    @DisplayName("CP08 - Revierte la transacción si un detalle viola la integridad")
    void cp08RevierteTransaccion() {
        Plato inexistente = new Plato("Z000", "Fantasma", "Fondo", BigDecimal.ONE, true);
        Pedido pedido = new Pedido(1, EntornoPrueba.DNI_CAMARERO, LocalDateTime.now());
        pedido.agregarDetalle(new DetallePedido(inexistente, 1));

        assertThrows(DatosException.class, () -> entorno.pedidoDAO.guardar(pedido));
        assertTrue(entorno.pedidoDAO.listarPorEstado(EstadoPedido.REGISTRADO).isEmpty());
        assertFalse(entorno.pedidoDAO.buscarPorId(1).isPresent());
    }

    @Test
    @DisplayName("Carta y camareros cargados desde el script SQL")
    void cargaDatosIniciales() {
        assertEquals(7, entorno.platoDAO.listarTodos().size());
        assertEquals(3, new CamareroDAOJdbc(entorno.conexion).listarTodos().size());
        assertTrue(entorno.platoDAO.buscarPorCodigo("NO-EXISTE").isEmpty());
    }

    @Test
    @DisplayName("Errores de conexión se reportan como DatosException")
    void errorDeConexion() {
        ConexionBD rota = new ConexionBD("jdbc:h2:mem:sin-esquema-" + System.nanoTime());
        assertThrows(DatosException.class, () -> new PlatoDAOJdbc(rota).listarTodos());
        assertThrows(DatosException.class, () -> new PedidoDAOJdbc(rota).buscarPorId(1));
        assertThrows(DatosException.class, () -> new ComprobanteDAOJdbc(rota).siguienteCorrelativo(
                pe.restaurante.modelo.TipoComprobante.BOLETA));
    }
}
