package pe.restaurante.modelo;

import java.math.BigDecimal;
import java.util.Objects;
import pe.restaurante.reutilizable.CalculadoraImportes;
import pe.restaurante.reutilizable.LineaImporte;

/** Línea de un pedido: un plato y la cantidad solicitada. */
public class DetallePedido implements LineaImporte {

    private final Plato plato;
    private final int cantidad;
    private final BigDecimal precioUnitario;

    public DetallePedido(Plato plato, int cantidad) {
        this(plato, cantidad, plato.getPrecio());
    }

    /** Permite reconstruir un detalle con el precio vigente al momento del pedido. */
    public DetallePedido(Plato plato, int cantidad, BigDecimal precioUnitario) {
        this.plato = Objects.requireNonNull(plato, "El plato es obligatorio");
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }
        this.cantidad = cantidad;
        this.precioUnitario = Objects.requireNonNull(precioUnitario);
    }

    public Plato getPlato() {
        return plato;
    }

    public int getCantidad() {
        return cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    @Override
    public BigDecimal getSubtotal() {
        return CalculadoraImportes.calcularSubtotal(precioUnitario, cantidad);
    }
}
