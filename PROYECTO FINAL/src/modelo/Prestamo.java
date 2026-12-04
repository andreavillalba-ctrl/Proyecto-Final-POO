package modelo;

import motoramortizacion.MotorAmortizacion;

/**
 * Deuda de un cliente. Guarda solo los datos del prestamo; los calculos
 * los hace la libreria {@code motoramortizacion}.
 * Pensada para guardarse en CSV con separador ';' (ver {@link #toString()}).
 */
public class Prestamo {
    private final int id;
    private final int idCliente;
    private final double montoOriginal;
    private final double tasaAnual;
    private final int plazoMeses;
    private final double cuotaMensual;
    private double saldoPendiente;
    private int cuotasPagadas;
    private boolean activo;

    /** Crea un prestamo nuevo, activo y sin pagos. */
    public Prestamo(int id, int idCliente, double montoOriginal, double tasaAnual,
                    int plazoMeses, double cuotaMensual) {
        this(id, idCliente, montoOriginal, tasaAnual, plazoMeses, cuotaMensual,
                montoOriginal, 0, true);
    }

    /** Constructor completo (para cargar desde CSV). */
    public Prestamo(int id, int idCliente, double montoOriginal, double tasaAnual,
                    int plazoMeses, double cuotaMensual, double saldoPendiente,
                    int cuotasPagadas, boolean activo) {
        this.id = id;
        this.idCliente = idCliente;
        this.montoOriginal = montoOriginal;
        this.tasaAnual = tasaAnual;
        this.plazoMeses = plazoMeses;
        this.cuotaMensual = cuotaMensual;
        this.saldoPendiente = saldoPendiente;
        this.cuotasPagadas = cuotasPagadas;
        this.activo = activo;
    }

    public int getId() { return id; }
    public int getIdCliente() { return idCliente; }
    public double getMontoOriginal() { return montoOriginal; }
    public double getTasaAnual() { return tasaAnual; }
    public int getPlazoMeses() { return plazoMeses; }
    public double getCuotaMensual() { return cuotaMensual; }
    public double getSaldoPendiente() { return saldoPendiente; }
    public int getCuotasPagadas() { return cuotasPagadas; }
    public boolean isActivo() { return activo; }

    /**
     * Abona capital a la deuda; si el saldo llega a 0 el prestamo queda saldado.
     *
     * @param capital capital abonado
     */
    public void abonarCapital(double capital) {
        saldoPendiente = MotorAmortizacion.calcularSaldoPendiente(saldoPendiente, capital);
        cuotasPagadas++;
        if (saldoPendiente == 0) activo = false;
    }

    /** @return formato id;idCliente;monto;tasa;plazo;cuota;saldo;cuotasPagadas;activo */
    @Override
    public String toString() {
        return id + ";" + idCliente + ";" + montoOriginal + ";" + tasaAnual + ";" + plazoMeses
                + ";" + cuotaMensual + ";" + saldoPendiente + ";" + cuotasPagadas + ";" + activo;
    }

    /**
     * Reconstruye un prestamo desde su texto guardado.
     *
     * @param linea texto en el formato de {@link #toString()}
     * @return el prestamo
     */
    public static Prestamo desdeTexto(String linea) {
        String[] p = linea.split(";");
        return new Prestamo(Integer.parseInt(p[0]), Integer.parseInt(p[1]),
                Double.parseDouble(p[2]), Double.parseDouble(p[3]), Integer.parseInt(p[4]),
                Double.parseDouble(p[5]), Double.parseDouble(p[6]), Integer.parseInt(p[7]),
                Boolean.parseBoolean(p[8]));
    }
}
