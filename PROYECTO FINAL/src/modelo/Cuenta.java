package modelo;

/**
 *Primera version de la cuenta donde se guardar dinero
 */
public class Cuenta {

    /** Id del cliente propietario de la cuenta. */
    private int idCliente;

    /** Saldo actual de la cuenta. */
    private double saldo;

    /**
     * Crea una cuenta.
     *
     * @param idCliente id del cliente duenio
     * @param saldo     saldo inicial
     */
    public Cuenta(int idCliente, double saldo) {
        this.idCliente = idCliente;
        this.saldo = saldo;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public double getSaldo() {
        return saldo;
    }

    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }
}
