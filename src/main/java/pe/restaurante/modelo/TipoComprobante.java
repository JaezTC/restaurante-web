package pe.restaurante.modelo;

public enum TipoComprobante {
    BOLETA("B001"),
    FACTURA("F001");

    private final String serie;

    TipoComprobante(String serie) {
        this.serie = serie;
    }

    public String getSerie() {
        return serie;
    }
}
