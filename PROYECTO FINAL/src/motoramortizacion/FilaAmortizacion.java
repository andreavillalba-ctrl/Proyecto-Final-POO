package motoramortizacion;

/**
 * Una fila (cuota) de la tabla de amortizacion. Objeto inmutable.
 */
public final class FilaAmortizacion {
    private final int numeroCuota;
    private final double cuota;
    private final double interes;
    private final double capital;
    private final double saldoPendiente;

    /**
     * @param numeroCuota    numero de cuota (1..n)
     * @param cuota          pago total del mes
     * @param interes        parte de la cuota que es interes
     * @param capital        parte de la cuota que abona al capital
     * @param saldoPendiente saldo de la deuda despues de pagar esta cuota
     */
    public FilaAmortizacion(int numeroCuota, double cuota, double interes,
                            double capital, double saldoPendiente) {
        this.numeroCuota = numeroCuota;
        this.cuota = cuota;
        this.interes = interes;
        this.capital = capital;
        this.saldoPendiente = saldoPendiente;
    }

    public int getNumeroCuota() { return numeroCuota; }
    public double getCuota() { return cuota; }
    public double getInteres() { return interes; }
    public double getCapital() { return capital; }
    public double getSaldoPendiente() { return saldoPendiente; }
}
