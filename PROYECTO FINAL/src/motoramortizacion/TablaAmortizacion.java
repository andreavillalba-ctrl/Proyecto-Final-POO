package motoramortizacion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tabla de amortizacion completa de un prestamo. Inmutable.
 */
public final class TablaAmortizacion {
    private final double monto;
    private final double tasaAnual;
    private final int plazoMeses;
    private final List<FilaAmortizacion> filas;

    /**
     * @param monto      monto prestado
     * @param tasaAnual  tasa de interes anual en porcentaje (ej. 18.0)
     * @param plazoMeses plazo en meses
     * @param filas      filas calculadas
     */
    public TablaAmortizacion(double monto, double tasaAnual, int plazoMeses,
                             List<FilaAmortizacion> filas) {
        this.monto = monto;
        this.tasaAnual = tasaAnual;
        this.plazoMeses = plazoMeses;
        this.filas = Collections.unmodifiableList(new ArrayList<>(filas));
    }

    public double getMonto() { return monto; }
    public double getTasaAnual() { return tasaAnual; }
    public int getPlazoMeses() { return plazoMeses; }
    public List<FilaAmortizacion> getFilas() { return filas; }

    /** @return cuota mensual regular (la de la primera fila) */
    public double getCuotaMensual() {
        return filas.isEmpty() ? 0 : filas.get(0).getCuota();
    }

    /** @return suma de todos los intereses */
    public double getTotalIntereses() {
        double t = 0;
        for (FilaAmortizacion f : filas) t += f.getInteres();
        return MotorAmortizacion.redondear(t);
    }

    /** @return suma de todas las cuotas (capital + intereses) */
    public double getTotalAPagar() {
        double t = 0;
        for (FilaAmortizacion f : filas) t += f.getCuota();
        return MotorAmortizacion.redondear(t);
    }
}
