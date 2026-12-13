package pe.restaurante.servicio;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static pe.restaurante.EntornoPrueba.DNI_CAMARERO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pe.restaurante.EntornoPrueba;
import pe.restaurante.modelo.EstadoPedido;
import pe.restaurante.modelo.Pedido;

/** Módulo 1: Registro de Pedidos. */
class PedidoServiceTest {

    private PedidoService servicio;

    @BeforeEach
    void preparar() {
        servicio = new EntornoPrueba().pedidoService;
    }

    @Test
    @DisplayName("CP01 - Registra un pedido válido con id, hora, estado y total")
    void cp01RegistraPedidoValido() {
        Pedido pedido = servicio.registrarPedido(5, DNI_CAMARERO,
                List.of(new ItemSolicitado("P001", 2), new ItemSolicitado("B001", 1)));

        assertAll(
                () -> assertNotNull(pedido.getId()),
                () -> assertEquals(5, pedido.getNumeroMesa()),
                () -> assertEquals(EstadoPedido.REGISTRADO, pedido.getEstado()),
                () -> assertEquals(LocalDateTime.of(2026, 12, 2, 13, 30), pedido.getFechaHora()),
                () -> assertEquals(2, pedido.getDetalles().size()),
                () -> assertEquals(new BigDecimal("79.00"), pedido.getTotal()),
                () -> assertEquals(1, servicio.listarPendientesDePago().size()));
    }

    @ParameterizedTest(name = "mesa {0}")
    @ValueSource(ints = {0, -1, 11})
    @DisplayName("CP02 - Rechaza mesas fuera del rango 1..n")
    void cp02RechazaMesaFueraDeRango(int mesa) {
        ValidacionException ex = assertThrows(ValidacionException.class,
                () -> servicio.registrarPedido(mesa, DNI_CAMARERO, List.of(new ItemSolicitado("P001", 1))));
        assertTrue(ex.getMessage().contains("entre 1 y 10"));
    }

    @ParameterizedTest(name = "cantidad {0}")
    @ValueSource(ints = {0, -3})
    @DisplayName("CP03 - Rechaza cantidades menores o iguales a cero")
    void cp03RechazaCantidadNoPositiva(int cantidad) {
        assertThrows(ValidacionException.class,
                () -> servicio.registrarPedido(1, DNI_CAMARERO, List.of(new ItemSolicitado("P001", cantidad))));
    }

    @Test
    @DisplayName("CP04 - Rechaza un pedido sin platos")
    void cp04RechazaPedidoVacio() {
        assertThrows(ValidacionException.class, () -> servicio.registrarPedido(1, DNI_CAMARERO, List.of()));
        assertThrows(ValidacionException.class, () -> servicio.registrarPedido(1, DNI_CAMARERO, null));
    }

    @Test
    @DisplayName("CP05 - El presupuesto inicial coincide con el total registrado")
    void cp05PresupuestoIgualAlTotal() {
        List<ItemSolicitado> items = List.of(new ItemSolicitado("P002", 3), new ItemSolicitado("B002", 2));
        BigDecimal presupuesto = servicio.calcularPresupuesto(items);

        assertEquals(new BigDecimal("98.50"), presupuesto);
        assertEquals(presupuesto, servicio.registrarPedido(2, DNI_CAMARERO, items).getTotal());
    }

    @Test
    @DisplayName("CP07 - Rechaza platos que no están en la carta y camareros no registrados")
    void cp07RechazaPlatoOCamareroInexistente() {
        ValidacionException ex = assertThrows(ValidacionException.class,
                () -> servicio.registrarPedido(1, DNI_CAMARERO, List.of(new ItemSolicitado("X999", 1))));
        assertTrue(ex.getMessage().contains("X999"));

        assertThrows(ValidacionException.class,
                () -> servicio.registrarPedido(1, "99999999", List.of(new ItemSolicitado("P001", 1))));
        assertThrows(ValidacionException.class,
                () -> servicio.registrarPedido(1, null, List.of(new ItemSolicitado("P001", 1))));
    }
}
