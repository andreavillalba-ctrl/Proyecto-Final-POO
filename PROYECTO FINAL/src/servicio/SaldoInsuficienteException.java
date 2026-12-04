package servicio;

/** Se lanza cuando se intenta retirar mas dinero del disponible (sobregiro). */
public class SaldoInsuficienteException extends OperacionInvalidaException {
    public SaldoInsuficienteException(double saldo, double solicitado) {
        super("Saldo insuficiente. Disponible: " + saldo + ", solicitado: " + solicitado);
    }
}
