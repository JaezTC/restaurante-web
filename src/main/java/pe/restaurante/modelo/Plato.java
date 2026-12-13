package pe.restaurante.modelo;

import java.math.BigDecimal;
import java.util.Objects;

/** Plato o bebida ofrecido en la carta del restaurante. */
public class Plato {

    private final String codigo;
    private final String nombre;
    private final String categoria;
    private final BigDecimal precio;
    private final boolean requiereCocina;

    public Plato(String codigo, String nombre, String categoria, BigDecimal precio, boolean requiereCocina) {
        this.codigo = Objects.requireNonNull(codigo);
        this.nombre = Objects.requireNonNull(nombre);
        this.categoria = categoria;
        this.precio = Objects.requireNonNull(precio);
        this.requiereCocina = requiereCocina;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public boolean isRequiereCocina() {
        return requiereCocina;
    }

    @Override
    public String toString() {
        return nombre + " - S/ " + precio;
    }
}
