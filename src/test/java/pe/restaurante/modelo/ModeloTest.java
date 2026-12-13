package pe.restaurante.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ModeloTest {

    private final Plato causa = new Plato("P004", "Causa limeña", "Entrada", new BigDecimal("18.00"), true);

    @Test
    @DisplayName("El detalle guarda el precio vigente y rechaza cantidades inválidas")
    void detallePedido() {
        DetallePedido detalle = new DetallePedido(causa, 2);
        assertEquals(new BigDecimal("36.00"), detalle.getSubtotal());
        assertEquals(new BigDecimal("18.00"), detalle.getPrecioUnitario());
        assertThrows(IllegalArgumentException.class, () -> new DetallePedido(causa, 0));
        assertThrows(NullPointerException.class, () -> new DetallePedido(null, 1, BigDecimal.ONE));
    }

    @Test
    @DisplayName("El pedido inicia REGISTRADO y protege su lista de detalles")
    void pedido() {
        Pedido pedido = new Pedido(1, "45678912", LocalDateTime.now());
        pedido.agregarDetalle(new DetallePedido(causa, 1));
        assertEquals(EstadoPedido.REGISTRADO, pedido.getEstado());
        assertFalse(pedido.estaPagado());
        assertThrows(UnsupportedOperationException.class, () -> pedido.getDetalles().clear());
        pedido.setEstado(EstadoPedido.PAGADO);
        assertTrue(pedido.estaPagado());
    }

    @Test
    @DisplayName("Representación de textos para los combos de la interfaz")
    void textos() {
        assertEquals("Causa limeña - S/ 18.00", causa.toString());
        assertEquals("Entrada", causa.getCategoria());
        assertTrue(causa.isRequiereCocina());
        assertEquals("Ana (12345678)", new Camarero("12345678", "Ana").toString());
        assertEquals("F001", TipoComprobante.FACTURA.getSerie());
    }
}
