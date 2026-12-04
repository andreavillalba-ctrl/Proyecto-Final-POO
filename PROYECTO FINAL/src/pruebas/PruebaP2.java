package pruebas;

import modelo.Cuenta;
import modelo.Prestamo;
import modelo.Transaccion;
import servicio.SaldoInsuficienteException;
import servicio.ServicioCuenta;
import servicio.ServicioPrestamo;

import motoramortizacion.*;

/** Prueba por consola de la parte del Participante 2 (usa tu Cuenta.java). */
public class PruebaP2 {
    public static void main(String[] args) throws Exception {
        Cuenta cuenta = new Cuenta(1, 1000);
        ServicioCuenta caja = new ServicioCuenta();
        ServicioPrestamo prest = new ServicioPrestamo(caja);

        System.out.println("Deposito 500 -> " + caja.depositar(cuenta, 500));
        System.out.println("Retiro 200   -> " + caja.retirar(cuenta, 200));
        try { caja.retirar(cuenta, 99999); }
        catch (SaldoInsuficienteException e) { System.out.println("OK sobregiro: " + e.getMessage()); }

        TablaAmortizacion t = prest.simular(12000, 12);
        System.out.println("\nCuota: " + t.getCuotaMensual() + "  Intereses: " + t.getTotalIntereses()
                + "  Total: " + t.getTotalAPagar());
        for (FilaAmortizacion f : t.getFilas())
            System.out.printf("%2d | %9.2f | %8.2f | %9.2f | %10.2f%n", f.getNumeroCuota(),
                    f.getCuota(), f.getInteres(), f.getCapital(), f.getSaldoPendiente());

        Prestamo p = prest.aceptarPrestamo(cuenta, 12000, 12);
        System.out.println("\nSaldo tras prestamo: " + cuenta.getSaldo());
        prest.registrarPago(p.getId(), p.getCuotaMensual());
        System.out.println("Deuda tras 1 pago: " + p.getSaldoPendiente() + " | pagadas: " + p.getCuotasPagadas());
        System.out.println("Linea CSV prestamo: " + p);
        for (Transaccion tr : caja.ultimasTransacciones(1, 5)) System.out.println(tr);
    }
}
