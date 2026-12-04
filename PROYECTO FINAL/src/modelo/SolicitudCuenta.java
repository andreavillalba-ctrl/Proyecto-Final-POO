package modelo;

/**
 * Solicitud de cuenta nueva: un usuario pide registrarse y un gerente debe aceptarla
 * o rechazarla. Se guarda en solicitudes.csv con el formato nombre;password
 * (ver {@link #toString()}).
 */
public class SolicitudCuenta {
    private final String nombre;
    private final String password;

    /**
     * @param nombre   nombre que quiere tener la cuenta
     * @param password contrasena elegida
     */
    public SolicitudCuenta(String nombre, String password) {
        this.nombre = nombre;
        this.password = password;
    }

    public String getNombre() { return nombre; }
    public String getPassword() { return password; }

    /** @return formato nombre;password */
    @Override
    public String toString() {
        return nombre + ";" + password;
    }

    /**
     * Reconstruye una solicitud desde su texto guardado.
     *
     * @param linea texto en el formato de {@link #toString()}
     * @return la solicitud
     */
    public static SolicitudCuenta desdeTexto(String linea) {
        String[] p = linea.split(";");
        return new SolicitudCuenta(p[0], p[1]);
    }
}
