package pe.restaurante.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.restaurante.EntornoPrueba;

/**
 * Prueba unitaria documentada PU-01.
 *
 * <ul>
 *   <li><b>Objetivo:</b> validar que el presupuesto que se informa al comensal es la suma de
 *       precio por cantidad de cada plato.</li>
 *   <li><b>Principio:</b> Arrange-Act-Assert, una sola conducta por prueba, resultado determinista.</li>
 *   <li><b>Precondición:</b> carta inicial cargada en una base H2 en memoria.</li>
 *   <li><b>Entrada:</b> 2 x P001 (S/ 32.00) y 1 x B001 (S/ 15.00).</li>
 *   <li><b>Resultado esperado:</b> S/ 79.00.</li>
 * </ul>
 */
class PruebaDocumentadaTest {

    @Test
    @DisplayName("PU-01: el presupuesto suma precio por cantidad")
    void presupuestoSumaPrecioPorCantidad() {
        // Arrange
        PedidoService servicio = new EntornoPrueba().pedidoService;
        List<ItemSolicitado> items = List.of(new ItemSolicitado("P001", 2), new ItemSolicitado("B001", 1));

        // Act
        BigDecimal presupuesto = servicio.calcularPresupuesto(items);

        // Assert
        assertEquals(new BigDecimal("79.00"), presupuesto);
    }
}
