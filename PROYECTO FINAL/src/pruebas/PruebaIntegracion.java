package pruebas;

import datos.BaseDeDatos;
import modelo.Cuenta;
import modelo.Prestamo;
import servicio.ServicioCuenta;
import servicio.ServicioPrestamo;

/**
 * Muestra como se conectan tus clases (BaseDeDatos + CargarCSV + Cuenta)
 * con los servicios del Participante 2. NO sobreescribe cuentas.csv con datos fijos:
 * lee el archivo, opera y vuelve a guardar.
 */
public class PruebaIntegracion {
    public static void main(String[] args) throws Exception {
        // 1) Cargar saldos desde el CSV (id del cliente -> saldo)
        BaseDeDatos<Double> saldos = new BaseDeDatos<>();
        new CargarCSV().cargarSaldos("cuentas.csv", saldos);

        // 2) Construir la Cuenta del cliente 1 a partir del saldo cargado
        int idCliente = 1;
        Double saldoInicial = saldos.obtener(idCliente);
        if (saldoInicial == null) {
            System.out.println("No hay cuenta para el cliente " + idCliente + " (falta cuentas.csv)");
            return;
        }
        Cuenta cuenta = new Cuenta(idCliente, saldoInicial);

        // 3) Operar con los servicios
        ServicioCuenta caja = new ServicioCuenta();
        ServicioPrestamo prestamos = new ServicioPrestamo(caja);
        caja.depositar(cuenta, 100);
        caja.retirar(cuenta, 50);
        Prestamo p = prestamos.aceptarPrestamo(cuenta, 1000, 6);
        prestamos.registrarPago(p.getId(), p.getCuotaMensual());
        System.out.println("Saldo final: " + cuenta.getSaldo() + " | deuda: " + p.getSaldoPendiente());

        // 4) Devolver el saldo a la BaseDeDatos y guardar el CSV
        saldos.guardar(idCliente, cuenta.getSaldo());
        saldos.guardarCSV("cuentas.csv");
    }
}
