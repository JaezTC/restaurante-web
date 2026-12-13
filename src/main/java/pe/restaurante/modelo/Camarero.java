package pe.restaurante.modelo;

/** Camarero (datos provenientes del subsistema de RR.HH.). */
public record Camarero(String dni, String nombres) {

    @Override
    public String toString() {
        return nombres + " (" + dni + ")";
    }
}
