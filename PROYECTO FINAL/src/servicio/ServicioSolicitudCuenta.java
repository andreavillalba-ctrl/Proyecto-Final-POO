package servicio;

import datos.BaseDeDatos;
import modelo.Cliente;
import modelo.Cuenta;
import modelo.SolicitudCuenta;

import java.util.List;

/**
 * Reglas de las solicitudes de cuenta: cualquier persona puede solicitar una cuenta y
 * un gerente la acepta (se crea el cliente con su cuenta en cero) o la rechaza.
 */
public class ServicioSolicitudCuenta {
    private final BaseDeDatos<Cliente> clientes;
    private final BaseDeDatos<Cuenta> cuentas;
    private final List<SolicitudCuenta> solicitudes;

    /**
     * @param clientes    clientes del banco (por ejemplo, los de BancoContext)
     * @param cuentas     cuentas del banco
     * @param solicitudes lista de solicitudes pendientes
     */
    public ServicioSolicitudCuenta(BaseDeDatos<Cliente> clientes, BaseDeDatos<Cuenta> cuentas,
                                   List<SolicitudCuenta> solicitudes) {
        this.clientes = clientes;
        this.cuentas = cuentas;
        this.solicitudes = solicitudes;
    }

    /**
     * Deja una solicitud pendiente (aun no existe la cuenta).
     *
     * @param nombre   nombre deseado
     * @param password contrasena deseada
     * @return la solicitud creada
     * @throws OperacionInvalidaException si faltan datos, tienen ';' o el nombre ya esta en uso
     */
    public SolicitudCuenta solicitar(String nombre, String password) throws OperacionInvalidaException {
        String limpio = nombre == null ? "" : nombre.trim();
        if (limpio.isEmpty() || password == null || password.isEmpty()) {
            throw new OperacionInvalidaException("Escribe un nombre y una contrasena");
        }
        if (limpio.contains(";") || password.contains(";")) {
            throw new OperacionInvalidaException("El nombre y la contrasena no pueden llevar punto y coma (;)");
        }
        if (existeCliente(limpio)) throw new OperacionInvalidaException("Ya existe un cliente con ese nombre");
        if (buscarPendiente(limpio) != null) {
            throw new OperacionInvalidaException("Ya hay una solicitud pendiente con ese nombre");
        }
        SolicitudCuenta s = new SolicitudCuenta(limpio, password);
        solicitudes.add(s);
        return s;
    }

    /**
     * Acepta la solicitud: crea al cliente (rol "cliente") con una cuenta en cero y quita
     * la solicitud de la lista de pendientes.
     *
     * @param solicitud solicitud pendiente
     * @return el cliente creado (con su ID asignado)
     * @throws OperacionInvalidaException si la solicitud ya no existe, el nombre ya esta
     *                                    en uso o el banco no admite mas clientes
     */
    public Cliente aceptar(SolicitudCuenta solicitud) throws OperacionInvalidaException {
        if (!solicitudes.contains(solicitud)) throw new OperacionInvalidaException("La solicitud ya no existe");
        if (existeCliente(solicitud.getNombre())) {
            throw new OperacionInvalidaException("Ya existe un cliente con ese nombre");
        }
        int id = Math.max(1, clientes.getMaximoIdUsado() + 1);
        Cliente nuevo = new Cliente(id, solicitud.getNombre(), solicitud.getPassword(), "cliente");
        try {
            clientes.guardar(id, nuevo);
        } catch (IllegalArgumentException e) {
            throw new OperacionInvalidaException("El banco ya no admite mas clientes");
        }
        cuentas.guardar(id, new Cuenta(id, 0.0));
        solicitudes.remove(solicitud);
        return nuevo;
    }

    /**
     * Rechaza la solicitud: simplemente se quita de los pendientes.
     *
     * @param solicitud solicitud pendiente
     * @throws OperacionInvalidaException si la solicitud ya no existe
     */
    public void rechazar(SolicitudCuenta solicitud) throws OperacionInvalidaException {
        if (!solicitudes.remove(solicitud)) throw new OperacionInvalidaException("La solicitud ya no existe");
    }

    /** @return la solicitud pendiente mas antigua, o null si no hay */
    public SolicitudCuenta primeraPendiente() {
        return solicitudes.isEmpty() ? null : solicitudes.get(0);
    }

    /** @return solicitud pendiente con ese nombre (sin distinguir mayusculas), o null */
    public SolicitudCuenta buscarPendiente(String nombre) {
        for (SolicitudCuenta s : solicitudes) if (s.getNombre().equalsIgnoreCase(nombre.trim())) return s;
        return null;
    }

    /** @return lista de solicitudes pendientes (para que la capa de persistencia la guarde) */
    public List<SolicitudCuenta> getSolicitudes() {
        return solicitudes;
    }

    private boolean existeCliente(String nombre) {
        for (int i = 0; i <= clientes.getMaximoIdUsado(); i++) {
            Cliente c = clientes.obtener(i);
            if (c != null && c.getNombre().equalsIgnoreCase(nombre)) return true;
        }
        return false;
    }
}
