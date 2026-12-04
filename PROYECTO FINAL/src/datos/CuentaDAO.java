package datos;

import modelo.Cuenta;

/**
 * DAO de cuentas. Formato de cada linea: idCliente;saldo
 */
public class CuentaDAO extends DAOBase {

    /** Almacen en memoria donde viven las cuentas, indexadas por id del cliente. */
    private final BaseDeDatos<Cuenta> cuentas;

    /**
     * @param ruta ruta del archivo de cuentas (cuentas_banco.csv)
     * @param cuentas almacen que se llena al cargar y se lee al guardar
     */
    public CuentaDAO(String ruta, BaseDeDatos<Cuenta> cuentas) {
        super(ruta);
        this.cuentas = cuentas;
    }

    /** Lee el CSV y guarda cada cuenta en la posicion del id de su cliente. */
    @Override
    public void cargar() {
        for (String linea : leerLineas(true)) {
            String[] p = linea.split(";");

            // Linea incompleta: se ignora
            if (p.length < 2) {
                continue;
            }
            try {
                int idCliente = Integer.parseInt(p[0].trim());
                double saldo = Double.parseDouble(p[1].trim());
                cuentas.guardar(idCliente, new Cuenta(idCliente, saldo));
            } catch (NumberFormatException e) {
                System.out.println("Linea de cuenta invalida: " + linea);
            }
        }
    }

    /** Convierte cada cuenta en una linea y las escribe en el CSV. */
    @Override
    public void guardar() {
        java.util.List<String> lineas = new java.util.ArrayList<String>();

        // Del id 0 al mas alto usado, saltando posiciones vacias
        for (int i = 0; i <= cuentas.getMaximoIdUsado(); i++) {
            Cuenta c = cuentas.obtener(i);
            if (c == null) {
                continue;
            }
            lineas.add(c.getIdCliente() + ";" + c.getSaldo());
        }
        escribirLineas("idCliente;saldo", lineas);
    }
}
