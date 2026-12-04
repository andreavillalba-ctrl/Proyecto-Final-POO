package datos;

import modelo.Cliente;
import modelo.Cuenta;
import modelo.Prestamo;
import modelo.SolicitudCuenta;
import modelo.Transaccion;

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
    private final List<SolicitudCuenta> solicitudes;
    private final List<Transaccion> transacciones;
    private final List<DAOBase> daos;
    /** Cliente que inicio sesion (null si nadie ha entrado). */
    private Cliente clienteActivo;
/** 
*crea lo costrutores
 */
    private BancoContext() {
        clientes = new BaseDeDatos<Cliente>();
        cuentas = new BaseDeDatos<Cuenta>();
        prestamos = new ArrayList<Prestamo>();
        solicitudes = new ArrayList<SolicitudCuenta>();
        transacciones = new ArrayList<Transaccion>();

        daos = new ArrayList<DAOBase>();
        daos.add(new ClienteDAO("clientes.csv", clientes));
        daos.add(new CuentaDAO("cuentas.csv", cuentas));
        daos.add(new PrestamoDAO("prestamos.csv", prestamos));
        daos.add(new TransaccionDAO("transacciones.csv", transacciones));
        daos.add(new SolicitudCuentaDAO("solicitudes.csv", solicitudes));
    }

    public static BancoContext getInstancia() {
        if (instancia == null) {
            instancia = new BancoContext();
        }
        return instancia;
    }

    public void cargarTodo() {
        prestamos.clear();
        solicitudes.clear();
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

    public Cliente getClienteActivo() {
        return clienteActivo;
    }

    public void setClienteActivo(Cliente clienteActivo) {
        this.clienteActivo = clienteActivo;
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

    /** @return solicitudes de cuenta pendientes de aprobacion del gerente */
    public List<SolicitudCuenta> getSolicitudes() {
        return solicitudes;
    }

    public List<Transaccion> getTransacciones() {
        return transacciones;
    }
}
