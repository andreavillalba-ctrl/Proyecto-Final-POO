package datos;

import modelo.Transaccion;

/**
 * DAO de transacciones. Cada linea tiene el formato que produce Transaccion.toString():
 * idCliente;tipo;monto;fecha;descripcion
 */
public class TransaccionDAO extends DAOBase {

    /** Lista en memoria donde viven las transacciones. */
    private final java.util.List<Transaccion> transacciones;

    /**
     * @param ruta ruta del archivo transacciones.csv
     * @param transacciones lista que se llena al cargar y se lee al guardar
     */
    public TransaccionDAO(String ruta, java.util.List<Transaccion> transacciones) {
        super(ruta);
        this.transacciones = transacciones;
    }

    /** Lee transacciones.csv y agrega cada transaccion a la lista. */
    @Override
    public void cargar() {
        // false: este archivo no lleva encabezado
        for (String linea : leerLineas(false)) {
            try {
                transacciones.add(Transaccion.desdeTexto(linea));
            } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException
                    | java.time.format.DateTimeParseException e) {
                System.out.println("Linea de transaccion invalida: " + linea);
            }
        }
    }

    /** Convierte cada transaccion en una linea con toString y las escribe en transacciones.csv. */
    @Override
    public void guardar() {
        java.util.List<String> lineas = new java.util.ArrayList<String>();
        for (Transaccion t : transacciones) {
            lineas.add(t.toString());
        }
        escribirLineas(null, lineas);
    }
}
