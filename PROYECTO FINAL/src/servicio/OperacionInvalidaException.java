package servicio;

/** Se lanza cuando una operacion bancaria no cumple las reglas de negocio. */
public class OperacionInvalidaException extends Exception {
    public OperacionInvalidaException(String mensaje) {
        super(mensaje);
    }
}
