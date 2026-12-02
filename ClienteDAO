/**
 * DAO de clientes. Formato de cada linea: id;nombre;usuario;password;rol
 */
public class ClienteDAO extends DAOBase {

    /** Almacen en memoria donde viven los clientes. */
    private final BaseDeDatos<Cliente> clientes;

    /**
     * @param ruta ruta del archivo clientes.csv
     * @param clientes almacen que se llena al cargar y se lee al guardar
     */
    public ClienteDAO(String ruta, BaseDeDatos<Cliente> clientes) {
        super(ruta);
        this.clientes = clientes;
    }

    /** Lee clientes.csv y guarda cada cliente en la posicion de su id. */
    @Override
    public void cargar() {
        for (String linea : leerLineas(true)) {
            String[] p = linea.split(";");

            // Linea incompleta: se ignora
            if (p.length < 5) {
                continue;
            }
            try {
                int id = Integer.parseInt(p[0].trim());
                clientes.guardar(id, new Cliente(id, p[1], p[2], p[3], p[4]));
            } catch (NumberFormatException e) {
                System.out.println("Linea de cliente invalida: " + linea);
            }
        }
    }

    /** Convierte cada cliente en una linea y las escribe en clientes.csv. */
    @Override
    public void guardar() {
        java.util.List<String> lineas = new java.util.ArrayList<String>();

        // Del id 0 al mas alto usado, saltando posiciones vacias
        for (int i = 0; i <= clientes.getMaximoIdUsado(); i++) {
            Cliente c = clientes.obtener(i);
            if (c == null) {
                continue;
            }
            lineas.add(c.getId() + ";" + c.getNombre() + ";" + c.getUsuario()
                    + ";" + c.getPassword() + ";" + c.getRol());
        }
        escribirLineas("id;nombre;usuario;password;rol", lineas);
    }
}
