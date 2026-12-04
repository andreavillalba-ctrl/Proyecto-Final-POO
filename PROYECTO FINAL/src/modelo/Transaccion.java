package modelo;

import java.time.LocalDateTime;

/**
 * Movimiento registrado en la cuenta de un cliente (historial del dashboard).
 * Pensada para guardarse en CSV con separador ';' (ver {@link #toString()}).
 */
public class Transaccion {

    /** Tipos de movimiento. */
    public enum Tipo { DEPOSITO, RETIRO, PRESTAMO, PAGO_PRESTAMO }

    private final int idCliente;
    private final Tipo tipo;
    private final double monto;
    private final LocalDateTime fecha;
    private final String descripcion;

    /**
     * @param idCliente   id del cliente duenio del movimiento
     * @param tipo        tipo de movimiento
     * @param monto       monto del movimiento
     * @param fecha       fecha y hora
     * @param descripcion texto corto descriptivo
     */
    public Transaccion(int idCliente, Tipo tipo, double monto, LocalDateTime fecha, String descripcion) {
        this.idCliente = idCliente;
        this.tipo = tipo;
        this.monto = monto;
        this.fecha = fecha;
        this.descripcion = descripcion.replace(";", " ").replace(",", " ");
    }

    public int getIdCliente() { return idCliente; }
    public Tipo getTipo() { return tipo; }
    public double getMonto() { return monto; }
    public LocalDateTime getFecha() { return fecha; }
    public String getDescripcion() { return descripcion; }

    /** @return formato idCliente;tipo;monto;fecha;descripcion (sin comas, compatible con CSV) */
    @Override
    public String toString() {
        return idCliente + ";" + tipo + ";" + monto + ";" + fecha + ";" + descripcion;
    }

    /**
     * Reconstruye una transaccion desde su texto guardado.
     *
     * @param linea texto en el formato de {@link #toString()}
     * @return la transaccion
     */
    public static Transaccion desdeTexto(String linea) {
        String[] p = linea.split(";", 5);
        return new Transaccion(Integer.parseInt(p[0]), Tipo.valueOf(p[1]),
                Double.parseDouble(p[2]), LocalDateTime.parse(p[3]), p[4]);
    }
}
