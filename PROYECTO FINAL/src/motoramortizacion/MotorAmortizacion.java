package motoramortizacion;

import java.util.ArrayList;
import java.util.List;

/**
 * Motor de amortizacion por el metodo frances (cuota fija).
 * Libreria independiente: no depende de Swing, AWT, JavaFX ni de ninguna
 * clase del banco. Es un resolvedor matematico generico.
 */
public final class MotorAmortizacion {

    private MotorAmortizacion() { }

    /**
     * Calcula la cuota mensual fija.
     *
     * @param monto      monto prestado (&gt; 0)
     * @param tasaAnual  tasa anual en porcentaje (&gt;= 0)
     * @param plazoMeses plazo en meses (&gt; 0)
     * @return cuota mensual redondeada a 2 decimales
     * @throws IllegalArgumentException si algun dato es invalido
     */
    public static double calcularCuota(double monto, double tasaAnual, int plazoMeses) {
        validar(monto, tasaAnual, plazoMeses);
        double i = tasaAnual / 100.0 / 12.0;
        if (i == 0) return redondear(monto / plazoMeses);
        double f = Math.pow(1 + i, plazoMeses);
        return redondear(monto * i * f / (f - 1));
    }

    /**
     * Interes del mes sobre un saldo.
     *
     * @param saldo     saldo pendiente
     * @param tasaAnual tasa anual en porcentaje
     * @return interes del mes
     */
    public static double calcularInteres(double saldo, double tasaAnual) {
        return redondear(saldo * tasaAnual / 100.0 / 12.0);
    }

    /**
     * Capital amortizado en una cuota.
     *
     * @param cuota   cuota pagada
     * @param interes interes de esa cuota
     * @return capital abonado
     */
    public static double calcularCapital(double cuota, double interes) {
        return redondear(cuota - interes);
    }

    /**
     * Saldo pendiente despues de abonar capital.
     *
     * @param saldoAnterior saldo antes del pago
     * @param capital       capital abonado
     * @return nuevo saldo (nunca negativo)
     */
    public static double calcularSaldoPendiente(double saldoAnterior, double capital) {
        return redondear(Math.max(0, saldoAnterior - capital));
    }

    /**
     * Genera la tabla de amortizacion completa. La ultima cuota se ajusta
     * para que el saldo final sea exactamente 0.
     *
     * @param monto      monto prestado
     * @param tasaAnual  tasa anual en porcentaje
     * @param plazoMeses plazo en meses
     * @return tabla de amortizacion
     * @throws IllegalArgumentException si algun dato es invalido
     */
    public static TablaAmortizacion generarTabla(double monto, double tasaAnual, int plazoMeses) {
        double cuota = calcularCuota(monto, tasaAnual, plazoMeses);
        List<FilaAmortizacion> filas = new ArrayList<>();
        double saldo = monto;
        for (int n = 1; n <= plazoMeses; n++) {
            double interes = calcularInteres(saldo, tasaAnual);
            double capital;
            double cuotaFila;
            if (n == plazoMeses) {               // ultima: liquida el saldo
                capital = saldo;
                cuotaFila = redondear(capital + interes);
            } else {
                capital = calcularCapital(cuota, interes);
                cuotaFila = cuota;
            }
            saldo = calcularSaldoPendiente(saldo, capital);
            filas.add(new FilaAmortizacion(n, cuotaFila, interes, capital, saldo));
        }
        return new TablaAmortizacion(monto, tasaAnual, plazoMeses, filas);
    }

    /**
     * Redondea a 2 decimales (mitad hacia arriba).
     *
     * @param valor valor a redondear
     * @return valor redondeado
     */
    public static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    private static void validar(double monto, double tasaAnual, int plazoMeses) {
        if (monto <= 0) throw new IllegalArgumentException("El monto debe ser mayor a 0");
        if (tasaAnual < 0) throw new IllegalArgumentException("La tasa no puede ser negativa");
        if (plazoMeses <= 0) throw new IllegalArgumentException("El plazo debe ser mayor a 0");
    }
}
