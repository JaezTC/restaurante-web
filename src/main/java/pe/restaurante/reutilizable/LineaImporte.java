package pe.restaurante.reutilizable;

import java.math.BigDecimal;

/**
 * Contrato mínimo para que cualquier línea de un documento (detalle de pedido,
 * línea de comprobante, etc.) pueda ser totalizada por {@link CalculadoraImportes}.
 */
public interface LineaImporte {

    BigDecimal getSubtotal();
}
