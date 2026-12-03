import java.util.ArrayList;
import java.util.List;
/** 
*La clase bancocontext crea un 
*unico objecto  que todo el codigo debe
*tener
 */

public class BancoContext {

    private static BancoContext instancia;

    private final BaseDeDatos<Cliente> clientes;
    private final BaseDeDatos<Cuenta> cuentas;
    private final List<Prestamo> prestamos;
    private final List<Transaccion> transacciones;
    private final List<DAOBase> daos;
/** 
*crea lo costrutores
 */
    private BancoContext() {
        clientes = new BaseDeDatos<Cliente>();
        cuentas = new BaseDeDatos<Cuenta>();
        prestamos = new ArrayList<Prestamo>();
        transacciones = new ArrayList<Transaccion>();

        daos = new ArrayList<DAOBase>();
        daos.add(new ClienteDAO("clientes.csv", clientes));
        daos.add(new CuentaDAO("cuentas_banco.csv", cuentas));
        daos.add(new PrestamoDAO("prestamos.csv", prestamos));
        daos.add(new TransaccionDAO("transacciones.csv", transacciones));
    }

    public static BancoContext getInstancia() {
        if (instancia == null) {
            instancia = new BancoContext();
        }
        return instancia;
    }

    public void cargarTodo() {
        prestamos.clear();
        transacciones.clear();
        for (DAOBase dao : daos) {
            dao.cargar();
        }
    }

    public void guardarTodo() {
        for (DAOBase dao : daos) {
            dao.guardar();
        }
    }

    public BaseDeDatos<Cliente> getClientes() {
        return clientes;
    }

    public BaseDeDatos<Cuenta> getCuentas() {
        return cuentas;
    }

    public List<Prestamo> getPrestamos() {
        return prestamos;
    }

    public List<Transaccion> getTransacciones() {
        return transacciones;
    }
}
