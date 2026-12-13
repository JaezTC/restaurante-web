package pe.restaurante.reutilizable;

import java.math.BigDecimal;

/**
 * Resultado de separar un importe con IGV incluido en base imponible e impuesto.
 */
public record DesgloseImporte(BigDecimal baseImponible, BigDecimal igv, BigDecimal total) {
}
