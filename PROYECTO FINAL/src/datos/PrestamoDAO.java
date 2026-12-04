package datos;

import modelo.Prestamo;

/**
 * Dao de prestamos. Cada linea tiene el formato que produce Prestamo.toString():
 * id;idCliente;monto;tasa;plazo;cuota;saldo;cuotasPagadas;activo
 */
public class PrestamoDAO extends DAOBase {

    /** Lista en memoria donde viven los prestamos. */
    private final java.util.List<Prestamo> prestamos;

    /**
     * @param ruta ruta del archivo prestamos.csv
     * @param prestamos lista que se llena al cargar y se lee al guardar
     */
    public PrestamoDAO(String ruta, java.util.List<Prestamo> prestamos) {
        super(ruta);
        this.prestamos = prestamos;
    }

    /** Lee prestamos.csv y agrega cada prestamo a la lista. */
    @Override
    public void cargar() {
        // false: este archivo no lleva encabezado
        for (String linea : leerLineas(false)) {
            try {
                prestamos.add(Prestamo.desdeTexto(linea));
            } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
                System.out.println("Linea de prestamo invalida: " + linea);
            }
        }
    }

    /** Convierte cada prestamo en una linea con toString y las escribe en prestamos.csv. */
    @Override
    public void guardar() {
        java.util.List<String> lineas = new java.util.ArrayList<String>();
        for (Prestamo p : prestamos) {
            lineas.add(p.toString());
        }
        // null: sin encabezado
        escribirLineas(null, lineas);
    }
}
