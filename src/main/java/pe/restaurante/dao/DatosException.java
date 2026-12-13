package pe.restaurante.dao;

/** Error de acceso a datos envuelto en una excepción no comprobada. */
public class DatosException extends RuntimeException {

    public DatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
