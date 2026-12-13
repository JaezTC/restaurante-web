package pe.restaurante.reutilizable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Pruebas unitarias del componente reutilizable de importes. */
class CalculadoraImportesTest {

    @ParameterizedTest(name = "{0} x {1} = {2}")
    @CsvSource({"32.00, 2, 64.00", "28.50, 3, 85.50", "6.50, 1, 6.50", "0.333, 3, 1.00"})
    @DisplayName("CP05 - Subtotal = precio x cantidad, redondeado a 2 decimales")
    void cp05CalculaSubtotal(BigDecimal precio, int cantidad, BigDecimal esperado) {
        assertEquals(esperado, CalculadoraImportes.calcularSubtotal(precio, cantidad));
    }

    @Test
    @DisplayName("CP05 - Total = suma de subtotales de las líneas")
    void cp05CalculaTotal() {
        List<LineaImporte> lineas = List.of(() -> new BigDecimal("64.00"), () -> new BigDecimal("15.00"));
        assertEquals(new BigDecimal("79.00"), CalculadoraImportes.calcularTotal(lineas));
        assertEquals(new BigDecimal("0.00"), CalculadoraImportes.calcularTotal(List.of()));
    }

    @Test
    @DisplayName("CP06 - Desglose de IGV 18% incluido: base + IGV = total")
    void cp06DesglosaIgv() {
        DesgloseImporte desglose = CalculadoraImportes.desglosarIgv(new BigDecimal("118.00"));
        assertEquals(new BigDecimal("100.00"), desglose.baseImponible());
        assertEquals(new BigDecimal("18.00"), desglose.igv());
        assertEquals(new BigDecimal("118.00"), desglose.total());

        DesgloseImporte conRedondeo = CalculadoraImportes.desglosarIgv(new BigDecimal("79.00"));
        assertEquals(new BigDecimal("66.95"), conRedondeo.baseImponible());
        assertEquals(new BigDecimal("12.05"), conRedondeo.igv());
        assertEquals(conRedondeo.total(), conRedondeo.baseImponible().add(conRedondeo.igv()));
    }

    @Test
    @DisplayName("CP06 - Rechaza precio negativo, cantidad no positiva y valores nulos")
    void cp06RechazaValoresInvalidos() {
        assertThrows(IllegalArgumentException.class,
                () -> CalculadoraImportes.calcularSubtotal(new BigDecimal("-1"), 1));
        assertThrows(IllegalArgumentException.class,
                () -> CalculadoraImportes.calcularSubtotal(BigDecimal.TEN, 0));
        assertThrows(NullPointerException.class, () -> CalculadoraImportes.calcularSubtotal(null, 1));
        assertThrows(NullPointerException.class, () -> CalculadoraImportes.calcularTotal(null));
        assertThrows(NullPointerException.class, () -> CalculadoraImportes.desglosarIgv(null));
    }
}
