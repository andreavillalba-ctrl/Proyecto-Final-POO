package datos;

import modelo.SolicitudCuenta;

/**
 * Dao de solicitudes de cuenta pendientes. Cada linea tiene el formato que produce
 * SolicitudCuenta.toString(): nombre;password
 */
public class SolicitudCuentaDAO extends DAOBase {

    /** Lista en memoria donde viven las solicitudes pendientes. */
    private final java.util.List<SolicitudCuenta> solicitudes;

    /**
     * @param ruta        archivo CSV
     * @param solicitudes lista que se llena al cargar y se escribe al guardar
     */
    public SolicitudCuentaDAO(String ruta, java.util.List<SolicitudCuenta> solicitudes) {
        super(ruta);
        this.solicitudes = solicitudes;
    }

    @Override
    public void cargar() {
        // false: este archivo no lleva encabezado
        for (String linea : leerLineas(false)) {
            try {
                solicitudes.add(SolicitudCuenta.desdeTexto(linea));
            } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
                System.out.println("Linea de solicitud invalida: " + linea);
            }
        }
    }

    @Override
    public void guardar() {
        java.util.List<String> lineas = new java.util.ArrayList<String>();
        for (SolicitudCuenta s : solicitudes) {
            lineas.add(s.toString());
        }
        // null: sin encabezado
        escribirLineas(null, lineas);
    }
}
