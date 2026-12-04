package servicio;

import modelo.Cuenta;
import modelo.Transaccion;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Reglas de negocio de caja: depositos, retiros y validacion de saldo.
 * Trabaja sobre la clase {@link Cuenta} existente. No tiene codigo de GUI
 * ni lectura/escritura de archivos.
 */
public class ServicioCuenta {
    private final List<Transaccion> historial;

    /** Crea el servicio con un historial propio vacio. */
    public ServicioCuenta() {
        this(new ArrayList<Transaccion>());
    }

    /**
     * Crea el servicio compartiendo un historial (por ejemplo, el que guarde BancoContext).
     *
     * @param historial lista donde se registran las transacciones
     */
    public ServicioCuenta(List<Transaccion> historial) {
        this.historial = historial;
    }

    /**
     * Deposita efectivo.
     *
     * @param cuenta cuenta destino
     * @param monto  monto a depositar (&gt; 0)
     * @return nuevo saldo
     * @throws OperacionInvalidaException si el monto es invalido
     */
    public double depositar(Cuenta cuenta, double monto) throws OperacionInvalidaException {
        validarMonto(monto);
        cuenta.setSaldo(redondear(cuenta.getSaldo() + monto));
        registrar(cuenta.getIdCliente(), Transaccion.Tipo.DEPOSITO, monto, "Deposito en efectivo");
        return cuenta.getSaldo();
    }

    /**
     * Retira efectivo evitando sobregiros.
     *
     * @param cuenta cuenta origen
     * @param monto  monto a retirar (&gt; 0)
     * @return nuevo saldo
     * @throws SaldoInsuficienteException si el saldo no alcanza
     * @throws OperacionInvalidaException si el monto es invalido
     */
    public double retirar(Cuenta cuenta, double monto) throws OperacionInvalidaException {
        validarMonto(monto);
        if (!haySaldoSuficiente(cuenta, monto)) {
            throw new SaldoInsuficienteException(cuenta.getSaldo(), monto);
        }
        cuenta.setSaldo(redondear(cuenta.getSaldo() - monto));
        registrar(cuenta.getIdCliente(), Transaccion.Tipo.RETIRO, monto, "Retiro en efectivo");
        return cuenta.getSaldo();
    }

    /**
     * Transfiere dinero entre dos cuentas de este banco.
     *
     * @param origen  cuenta que envia
     * @param destino cuenta que recibe
     * @param monto   monto a transferir (&gt; 0)
     * @throws SaldoInsuficienteException si el saldo no alcanza
     * @throws OperacionInvalidaException si el monto es invalido o origen y destino son la misma cuenta
     */
    public void transferir(Cuenta origen, Cuenta destino, double monto) throws OperacionInvalidaException {
        if (origen.getIdCliente() == destino.getIdCliente()) {
            throw new OperacionInvalidaException("No puedes transferir a tu propia cuenta");
        }
        validarMonto(monto);
        if (!haySaldoSuficiente(origen, monto)) {
            throw new SaldoInsuficienteException(origen.getSaldo(), monto);
        }
        origen.setSaldo(redondear(origen.getSaldo() - monto));
        destino.setSaldo(redondear(destino.getSaldo() + monto));
        registrar(origen.getIdCliente(), Transaccion.Tipo.RETIRO, monto,
                "Transferencia a ID " + destino.getIdCliente());
        registrar(destino.getIdCliente(), Transaccion.Tipo.DEPOSITO, monto,
                "Transferencia de ID " + origen.getIdCliente());
    }

    /**
     * Transfiere a una cuenta de otro banco: aqui solo sale el dinero.
     *
     * @param origen cuenta que envia
     * @param monto  monto a transferir (&gt; 0)
     * @throws SaldoInsuficienteException si el saldo no alcanza
     * @throws OperacionInvalidaException si el monto es invalido
     */
    public void transferirOtroBanco(Cuenta origen, double monto) throws OperacionInvalidaException {
        validarMonto(monto);
        if (!haySaldoSuficiente(origen, monto)) {
            throw new SaldoInsuficienteException(origen.getSaldo(), monto);
        }
        origen.setSaldo(redondear(origen.getSaldo() - monto));
        registrar(origen.getIdCliente(), Transaccion.Tipo.RETIRO, monto, "Transferencia otro banco");
    }

    /** @return true si la cuenta tiene al menos el monto indicado */
    public boolean haySaldoSuficiente(Cuenta cuenta, double monto) {
        return cuenta.getSaldo() >= monto;
    }

    /**
     * Ultimas transacciones de un cliente (para el dashboard), de la mas reciente a la mas antigua.
     *
     * @param idCliente id del cliente
     * @param cantidad  maximo de transacciones a devolver
     * @return lista de transacciones
     */
    public List<Transaccion> ultimasTransacciones(int idCliente, int cantidad) {
        List<Transaccion> r = new ArrayList<Transaccion>();
        for (int i = historial.size() - 1; i >= 0 && r.size() < cantidad; i--) {
            if (historial.get(i).getIdCliente() == idCliente) r.add(historial.get(i));
        }
        return r;
    }

    /** @return historial completo (para que la capa de persistencia lo guarde) */
    public List<Transaccion> getHistorial() {
        return historial;
    }

    /** Registra una transaccion en el historial (tambien la usa ServicioPrestamo). */
    void registrar(int idCliente, Transaccion.Tipo tipo, double monto, String descripcion) {
        historial.add(new Transaccion(idCliente, tipo, monto, LocalDateTime.now(), descripcion));
    }

    private void validarMonto(double monto) throws OperacionInvalidaException {
        if (Double.isNaN(monto) || monto <= 0) {
            throw new OperacionInvalidaException("El monto debe ser mayor a 0");
        }
    }

    static double redondear(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
