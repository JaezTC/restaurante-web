package pe.restaurante.servicio;

/** Error de regla de negocio que se muestra al usuario. */
public class ValidacionException extends RuntimeException {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
