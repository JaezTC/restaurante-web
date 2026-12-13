package pe.restaurante.reutilizable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.Objects;

/**
 * Componente reutilizable de cálculo de importes.
 * <p>
 * Lo comparten el módulo de Registro de Pedidos (presupuesto inicial) y el
 * módulo de Facturación (boletas y facturas), de modo que ambos calculan
 * siempre los mismos montos. Los precios de carta incluyen IGV.
 */
public final class CalculadoraImportes {

    public static final BigDecimal TASA_IGV = new BigDecimal("0.18");
    private static final int DECIMALES = 2;

    private CalculadoraImportes() {
    }

    public static BigDecimal calcularSubtotal(BigDecimal precioUnitario, int cantidad) {
        Objects.requireNonNull(precioUnitario, "El precio unitario es obligatorio");
        if (precioUnitario.signum() < 0) {
            throw new IllegalArgumentException("El precio unitario no puede ser negativo");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }
        return redondear(precioUnitario.multiply(BigDecimal.valueOf(cantidad)));
    }

    public static BigDecimal calcularTotal(Collection<? extends LineaImporte> lineas) {
        Objects.requireNonNull(lineas, "Las líneas son obligatorias");
        BigDecimal total = lineas.stream()
                .map(LineaImporte::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return redondear(total);
    }

    /** Separa un total con IGV incluido en base imponible + IGV. */
    public static DesgloseImporte desglosarIgv(BigDecimal totalConIgv) {
        Objects.requireNonNull(totalConIgv, "El total es obligatorio");
        BigDecimal total = redondear(totalConIgv);
        BigDecimal base = total.divide(BigDecimal.ONE.add(TASA_IGV), DECIMALES, RoundingMode.HALF_UP);
        BigDecimal igv = total.subtract(base);
        return new DesgloseImporte(base, igv, total);
    }

    public static BigDecimal redondear(BigDecimal importe) {
        return importe.setScale(DECIMALES, RoundingMode.HALF_UP);
    }
}
