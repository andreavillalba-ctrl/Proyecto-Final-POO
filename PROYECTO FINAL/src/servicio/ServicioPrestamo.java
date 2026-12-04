package servicio;

import modelo.Cuenta;
import modelo.Prestamo;
import modelo.Transaccion;

import java.util.ArrayList;
import java.util.List;
import motoramortizacion.MotorAmortizacion;
import motoramortizacion.TablaAmortizacion;

/**
 * Reglas de negocio de prestamos: simulacion, aceptacion, deudas activas y
 * registro de pagos (cargados por el gerente). Usa la libreria
 * {@code motoramortizacion} para todos los calculos.
 */
public class ServicioPrestamo {
    /** Tasa anual por defecto (%). */
    public static final double TASA_ANUAL_DEFECTO = 18.0;
    public static final double MONTO_MAXIMO = 500000.0;
    public static final int PLAZO_MAXIMO_MESES = 60;

    private final ServicioCuenta servicioCuenta;
    private final List<Prestamo> prestamos;

    /**
     * @param servicioCuenta servicio de caja (para registrar movimientos)
     */
    public ServicioPrestamo(ServicioCuenta servicioCuenta) {
        this(servicioCuenta, new ArrayList<Prestamo>());
    }

    /**
     * @param servicioCuenta servicio de caja
     * @param prestamos      lista de prestamos compartida (por ejemplo, la de BancoContext)
     */
    public ServicioPrestamo(ServicioCuenta servicioCuenta, List<Prestamo> prestamos) {
        this.servicioCuenta = servicioCuenta;
        this.prestamos = prestamos;
    }

    /**
     * Proyecta la tabla de amortizacion SIN crear el prestamo.
     *
     * @param monto      monto solicitado
     * @param plazoMeses plazo en meses
     * @return tabla de amortizacion
     * @throws OperacionInvalidaException si monto o plazo son invalidos
     */
    public TablaAmortizacion simular(double monto, int plazoMeses) throws OperacionInvalidaException {
        if (Double.isNaN(monto) || monto <= 0) throw new OperacionInvalidaException("El monto debe ser mayor a 0");
        if (monto > MONTO_MAXIMO) throw new OperacionInvalidaException("Monto maximo: " + MONTO_MAXIMO);
        if (plazoMeses <= 0 || plazoMeses > PLAZO_MAXIMO_MESES) {
            throw new OperacionInvalidaException("El plazo debe estar entre 1 y " + PLAZO_MAXIMO_MESES + " meses");
        }
        return MotorAmortizacion.generarTabla(monto, TASA_ANUAL_DEFECTO, plazoMeses);
    }

    /**
     * Acepta el prestamo: suma el dinero al saldo y registra la deuda activa.
     *
     * @param cuenta     cuenta del cliente que recibe el dinero
     * @param monto      monto solicitado
     * @param plazoMeses plazo en meses
     * @return prestamo creado
     * @throws OperacionInvalidaException si la solicitud no es valida
     */
    public Prestamo aceptarPrestamo(Cuenta cuenta, double monto, int plazoMeses)
            throws OperacionInvalidaException {
        TablaAmortizacion tabla = simular(monto, plazoMeses);
        Prestamo p = new Prestamo(prestamos.size() + 1, cuenta.getIdCliente(), monto,
                TASA_ANUAL_DEFECTO, plazoMeses, tabla.getCuotaMensual());
        prestamos.add(p);
        cuenta.setSaldo(ServicioCuenta.redondear(cuenta.getSaldo() + monto));
        servicioCuenta.registrar(cuenta.getIdCliente(), Transaccion.Tipo.PRESTAMO, monto,
                "Desembolso de prestamo " + p.getId());
        return p;
    }

    /**
     * Registra un pago de cuota (lo ejecuta el gerente). Separa interes y capital
     * con la libreria y baja la deuda. No descuenta de la cuenta del cliente.
     *
     * @param idPrestamo id del prestamo
     * @param monto      monto pagado
     * @return prestamo actualizado
     * @throws OperacionInvalidaException si no existe, esta saldado o el monto es invalido
     */
    public Prestamo registrarPago(int idPrestamo, double monto) throws OperacionInvalidaException {
        Prestamo p = buscarPrestamo(idPrestamo);
        if (p == null) throw new OperacionInvalidaException("Prestamo no encontrado");
        if (!p.isActivo()) throw new OperacionInvalidaException("El prestamo ya esta saldado");
        if (Double.isNaN(monto) || monto <= 0) throw new OperacionInvalidaException("El monto debe ser mayor a 0");

        double interes = MotorAmortizacion.calcularInteres(p.getSaldoPendiente(), p.getTasaAnual());
        double capital = MotorAmortizacion.calcularCapital(monto, interes);
        if (capital <= 0) {
            throw new OperacionInvalidaException("El pago no cubre ni los intereses (" + interes + ")");
        }
        if (capital > p.getSaldoPendiente()) {
            throw new OperacionInvalidaException("El pago excede la deuda. Maximo: "
                    + MotorAmortizacion.redondear(p.getSaldoPendiente() + interes));
        }
        p.abonarCapital(capital);
        servicioCuenta.registrar(p.getIdCliente(), Transaccion.Tipo.PAGO_PRESTAMO, monto,
                "Pago de prestamo " + p.getId());
        return p;
    }

    /**
     * Paga un abono de un prestamo descontandolo del saldo de la cuenta del cliente.
     * Usa {@link #registrarPago(int, double)} para repartir interes y capital y registrar
     * el movimiento; despues descuenta el monto de la cuenta.
     *
     * @param cuenta     cuenta del cliente que paga
     * @param idPrestamo id del prestamo (debe ser de ese cliente)
     * @param monto      monto del abono
     * @return prestamo actualizado
     * @throws SaldoInsuficienteException si la cuenta no tiene dinero suficiente
     * @throws OperacionInvalidaException si el prestamo no existe, no es del cliente,
     *                                    esta saldado o el monto no es valido
     */
    public Prestamo pagarDesdeCuenta(Cuenta cuenta, int idPrestamo, double monto)
            throws OperacionInvalidaException {
        Prestamo p = buscarPrestamo(idPrestamo);
        if (p == null || p.getIdCliente() != cuenta.getIdCliente()) {
            throw new OperacionInvalidaException("No existe un prestamo con ese ID en su cuenta");
        }
        if (Double.isNaN(monto) || monto <= 0) throw new OperacionInvalidaException("El monto debe ser mayor a 0");
        if (cuenta.getSaldo() < monto) throw new SaldoInsuficienteException(cuenta.getSaldo(), monto);
        registrarPago(idPrestamo, monto); // valida el resto antes de tocar la cuenta
        cuenta.setSaldo(ServicioCuenta.redondear(cuenta.getSaldo() - monto));
        return p;
    }

    /** @return prestamo con ese id, o null si no existe */
    public Prestamo buscarPrestamo(int id) {
        for (Prestamo p : prestamos) if (p.getId() == id) return p;
        return null;
    }

    /** @return prestamos con deuda activa de un cliente */
    public List<Prestamo> obtenerDeudasActivas(int idCliente) {
        List<Prestamo> r = new ArrayList<Prestamo>();
        for (Prestamo p : prestamos) if (p.getIdCliente() == idCliente && p.isActivo()) r.add(p);
        return r;
    }

    /** @return todas las deudas activas (vista del gerente) */
    public List<Prestamo> obtenerTodasLasDeudasActivas() {
        List<Prestamo> r = new ArrayList<Prestamo>();
        for (Prestamo p : prestamos) if (p.isActivo()) r.add(p);
        return r;
    }

    /** @return tabla de amortizacion original de un prestamo ya otorgado */
    public TablaAmortizacion obtenerTabla(Prestamo p) {
        return MotorAmortizacion.generarTabla(p.getMontoOriginal(), p.getTasaAnual(), p.getPlazoMeses());
    }

    /** @return lista de prestamos (para que la capa de persistencia la guarde) */
    public List<Prestamo> getPrestamos() {
        return prestamos;
    }
}
