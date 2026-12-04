package pruebas;

import datos.BancoContext;
import datos.BaseDeDatos;
import modelo.Cliente;
import modelo.Cuenta;
import modelo.Prestamo;
import modelo.Transaccion;
import servicio.OperacionInvalidaException;
import servicio.SaldoInsuficienteException;
import servicio.ServicioCuenta;
import servicio.ServicioPrestamo;

import java.io.File;
import java.util.List;
import motoramortizacion.TablaAmortizacion;

public class Main {
    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println("   PRUEBA INTEGRAL DE ARQUITECTURA, SERVICIOS Y CSV (P1+P2)");
        System.out.println("============================================================\n");

        // 1. Obtener instancia única del Singleton
        BancoContext context = BancoContext.getInstancia();

        // 2. Registrar clientes (formato nuevo de 4 parametros: id, nombre, password, rol)
        System.out.println("[1] Registrando clientes y cuentas iniciales...");
        context.getClientes().guardar(1, new Cliente(1, "Napoleon bonaparte", "1234", "cliente"));
        context.getClientes().guardar(2, new Cliente(2, "Carlos Mendoza", "5678", "cliente"));
        context.getClientes().guardar(3, new Cliente(3, "Laura Gomez", "9012", "cliente"));
        context.getClientes().guardar(4, new Cliente(4, "Admin Banco", "admin", "gerente"));

        context.getCuentas().guardar(1, new Cuenta(1, 5000.00));
        context.getCuentas().guardar(2, new Cuenta(2, 12500.50));
        context.getCuentas().guardar(3, new Cuenta(3, 850.75));

        // 3. Conectar los servicios de P2 con las listas compartidas de BancoContext
        ServicioCuenta servicioCuenta = new ServicioCuenta(context.getTransacciones());
        ServicioPrestamo servicioPrestamo = new ServicioPrestamo(servicioCuenta, context.getPrestamos());

        // 4. Probar operaciones de caja (depositos, retiros y excepciones)
        System.out.println("\n[2] Probando operaciones de caja y validaciones...");
        try {
            Cuenta ctaAndrea = context.getCuentas().obtener(1);
            Cuenta ctaLaura = context.getCuentas().obtener(3);

            double nuevoSaldo1 = servicioCuenta.depositar(ctaAndrea, 1500.00);
            System.out.println(" -> Deposito de $1500.00 a Andrea. Nuevo saldo: $" + nuevoSaldo1);

            double nuevoSaldo2 = servicioCuenta.retirar(ctaAndrea, 400.00);
            System.out.println(" -> Retiro de $400.00 a Andrea. Nuevo saldo: $" + nuevoSaldo2);

            // Prueba de excepcion: intento de sobregiro en cuenta de Laura
            System.out.println(" -> Intentando retirar $5000.00 de cuenta con $850.75 (debe fallar):");
            servicioCuenta.retirar(ctaLaura, 5000.00);
        } catch (SaldoInsuficienteException e) {
            System.out.println("    [OK - Excepcion capturada]: " + e.getMessage());
        } catch (OperacionInvalidaException e) {
            System.out.println("    [Error inesperado]: " + e.getMessage());
        }

        // Prueba de excepcion: monto negativo
        try {
            System.out.println(" -> Intentando depositar -$100.00 (debe fallar):");
            servicioCuenta.depositar(context.getCuentas().obtener(2), -100.00);
        } catch (OperacionInvalidaException e) {
            System.out.println("    [OK - Excepcion capturada]: " + e.getMessage());
        }

        // 5. Probar simulacion, otorgamiento y pago de prestamos
        System.out.println("\n[3] Probando motor de prestamos...");
        try {
            Cuenta ctaCarlos = context.getCuentas().obtener(2);

            // Simular antes de aceptar
            TablaAmortizacion simulacion = servicioPrestamo.simular(10000.00, 12);
            System.out.printf(" -> Simulacion ($10,000 a 12 meses): Cuota mensual = $%.2f | Total a pagar = $%.2f%n",
                    simulacion.getCuotaMensual(), simulacion.getTotalAPagar());

            // Aceptar prestamo (desembolsa el dinero en la cuenta de Carlos)
            Prestamo prestamoCarlos = servicioPrestamo.aceptarPrestamo(ctaCarlos, 10000.00, 12);
            System.out.println(" -> Prestamo #" + prestamoCarlos.getId() + " aprobado para Carlos. Saldo actual: $" + ctaCarlos.getSaldo());

            // Registrar el pago de la primera cuota (accion de gerente)
            servicioPrestamo.registrarPago(prestamoCarlos.getId(), prestamoCarlos.getCuotaMensual());
            System.out.println(" -> Pago de 1ra cuota registrado. Saldo pendiente deuda: $"
                    + prestamoCarlos.getSaldoPendiente() + " | Cuotas pagadas: " + prestamoCarlos.getCuotasPagadas());

        } catch (OperacionInvalidaException e) {
            System.out.println("    [Error en prestamo]: " + e.getMessage());
        }

        // 6. Probar capacidad dinamica de BaseDeDatos (setMaxUsuario)
        System.out.println("\n[4] Probando ampliacion de capacidad de BaseDeDatos...");
        context.getClientes().setMaxUsuario(200);
        System.out.println(" -> Capacidad ampliada correctamente a 200 usuarios.");

        // 7. Guardar todo en los 4 CSV
        System.out.println("\n[5] Guardando estado completo en archivos CSV...");
        context.guardarTodo();
        System.out.println(" -> Guardado finalizado en: " + new File("clientes.csv").getAbsoluteFile().getParent());

        // 8. Recargar desde disco para comprobar integridad de lectura
        System.out.println("\n[6] Recargando datos desde CSV y verificando...");
        context.cargarTodo();

        System.out.println("\n--- ESTADO FINAL EN MEMORIA TRAS RECARGA ---");
        for (int i = 0; i <= context.getClientes().getMaximoIdUsado(); i++) {
            Cliente c = context.getClientes().obtener(i);
            if (c != null) {
                Cuenta cta = context.getCuentas().obtener(c.getId());
                String infoCuenta = (cta != null) ? "$" + cta.getSaldo() : "Sin cuenta (Rol administrativo)";
                System.out.println("ID: " + c.getId() + " | " + c.getNombre()
                        + " [" + c.getRol().toUpperCase() + "] -> " + infoCuenta);
            }
        }

        System.out.println("\nDeudas activas registradas: " + servicioPrestamo.obtenerTodasLasDeudasActivas().size());
        for (Prestamo p : servicioPrestamo.obtenerTodasLasDeudasActivas()) {
            System.out.println(" - Prestamo #" + p.getId() + " (Cliente " + p.getIdCliente()
                    + "): Pendiente $" + p.getSaldoPendiente() + " (" + p.getCuotasPagadas() + "/" + p.getPlazoMeses() + " cuotas)");
        }

        List<Transaccion> historial = context.getTransacciones();
        System.out.println("\nTotal de transacciones registradas: " + historial.size());
        for (Transaccion t : historial) {
            System.out.println(" - [" + t.getTipo() + "] Cliente #" + t.getIdCliente()
                    + ": $" + t.getMonto() + " (" + t.getDescripcion() + ")");
        }
    }
}
