/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package banco;
import java.awt.Image;
import javax.swing.AbstractButton;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import datos.BancoContext;
import modelo.Cliente;
import modelo.Cuenta;

/**
 *
 * @author gabri
 */
public class Metodos {
    
    
    static public void SetImageLabel(JLabel labelName, String root) {
    ImageIcon image = new ImageIcon(root);
    Icon icon = new ImageIcon(image.getImage().getScaledInstance(
            labelName.getWidth(), labelName.getHeight(), Image.SCALE_SMOOTH));
    labelName.setIcon(icon);
    labelName.repaint();
    }
    static public void SetImageLabel(AbstractButton buttonName, String root) {
        ImageIcon image = new ImageIcon(root);
        Icon icon = new ImageIcon(image.getImage().getScaledInstance(
                buttonName.getWidth(), buttonName.getHeight(), Image.SCALE_SMOOTH));
        buttonName.setIcon(icon);
        buttonName.repaint();
    }
    
    public static void cambiarVentana(JFrame actual, Class<? extends JFrame> destino) {
    try {
        JFrame nuevaVentana = destino.getDeclaredConstructor().newInstance();
        nuevaVentana.setLocationRelativeTo(null);
        nuevaVentana.setVisible(true);
        if (actual != null) {
            actual.dispose();
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}

    /** Muestra un aviso en una ventanita. */
    static public void mensaje(String texto) {
        JOptionPane.showMessageDialog(null, texto);
    }

    /** Formato de dinero con dos decimales: 1,234.50 */
    static public String dinero(double valor) {
        return String.format(java.util.Locale.US, "%,.2f", valor);
    }

    /** Busca en la lista del banco al cliente con ese nombre (sin distinguir mayusculas); null si no existe. */
    static public Cliente buscarClientePorNombre(String nombre) {
        BancoContext contexto = BancoContext.getInstancia();
        for (int i = 0; i <= contexto.getClientes().getMaximoIdUsado(); i++) {
            Cliente c = contexto.getClientes().obtener(i);
            if (c != null && c.getNombre().equalsIgnoreCase(nombre.trim())) {
                return c;
            }
        }
        return null;
    }

    /** Devuelve la cuenta del usuario que inicio sesion, o null (avisando) si no hay sesion o cuenta. */
    static public Cuenta cuentaActiva() {
        BancoContext contexto = BancoContext.getInstancia();
        Cliente cliente = contexto.getClienteActivo();
        if (cliente == null) {
            mensaje("Debe iniciar sesión para realizar esta operación.");
            return null;
        }
        Cuenta cuenta = contexto.getCuentas().obtener(cliente.getId());
        if (cuenta == null) {
            mensaje("Este usuario no tiene una cuenta para operar.");
        }
        return cuenta;
    }

    /** Compara la contraseña escrita con la guardada del usuario activo; avisa si no coincide. */
    static public boolean passwordCorrecta(String texto) {
        Cliente cliente = BancoContext.getInstancia().getClienteActivo();
        boolean correcta = cliente != null && cliente.getPassword().equals(texto);
        if (!correcta) {
            mensaje("Contraseña incorrecta");
        }
        return correcta;
    }

    /**
     * Lee el monto escrito. Solo acepta numeros (con punto decimal, maximo 2 decimales).
     * Si no es valido avisa el error y devuelve NaN; si lo es devuelve el monto (mayor a 0).
     */
    static public double leerMontoPositivo(String texto) {
        String limpio = texto.trim();
        // El "-" solo se deja pasar para poder avisar que el monto debe ser positivo
        if (!limpio.matches("-?\\d+(\\.\\d+)?")) {
            mensaje("Por favor, ingrese únicamente números.");
            return Double.NaN;
        }
        double monto = Double.parseDouble(limpio);
        if (Double.isInfinite(monto)) {
            mensaje("El monto ingresado es demasiado grande.");
            return Double.NaN;
        }
        if (monto <= 0) {
            mensaje("El monto debe ser un número mayor a cero.");
            return Double.NaN;
        }
        if (!limpio.matches("\\d+(\\.\\d{1,2})?")) {
            mensaje("El monto admite como máximo dos decimales.");
            return Double.NaN;
        }
        return monto;
    }

    /**
     * Lee los meses escritos. Solo acepta numeros enteros.
     * Si no es valido avisa el error y devuelve -1; si lo es devuelve el numero
     * (el rango permitido lo valida el servicio de prestamos).
     */
    static public int leerPlazo(String texto) {
        String limpio = texto.trim();
        if (!limpio.matches("\\d{1,9}")) {
            mensaje("Por favor, ingrese únicamente números enteros para los meses.");
            return -1;
        }
        return Integer.parseInt(limpio);
    }

    /**
     * Lee el ID del prestamo escrito. Solo acepta numeros enteros.
     * Si no es valido avisa el error y devuelve -1.
     */
    static public int leerIdPrestamo(String texto) {
        String limpio = texto.trim();
        if (!limpio.matches("\\d{1,9}")) {
            mensaje("Por favor, ingrese únicamente números enteros para el ID del préstamo.");
            return -1;
        }
        return Integer.parseInt(limpio);
    }

    /** Convierte la tabla de amortizacion en un texto: una linea por mes y el resumen al final. */
    static public String textoTabla(motoramortizacion.TablaAmortizacion tabla) {
        StringBuilder texto = new StringBuilder();
        texto.append(String.format("%-5s%12s%12s%12s%14s\n", "Mes", "Cuota", "Interés", "Capital", "Saldo"));
        for (motoramortizacion.FilaAmortizacion f : tabla.getFilas()) {
            texto.append(String.format("%-5d%12s%12s%12s%14s\n", f.getNumeroCuota(), dinero(f.getCuota()),
                    dinero(f.getInteres()), dinero(f.getCapital()), dinero(f.getSaldoPendiente())));
        }
        texto.append("\nCuota mensual: $").append(dinero(tabla.getCuotaMensual()))
             .append("\nTotal de intereses: $").append(dinero(tabla.getTotalIntereses()))
             .append("\nTotal a pagar: $").append(dinero(tabla.getTotalAPagar()));
        return texto.toString();
    }

    /** Verifica que quien inicio sesion sea gerente; si no, avisa y devuelve false. */
    static public boolean gerenteActivo() {
        Cliente cliente = BancoContext.getInstancia().getClienteActivo();
        if (cliente == null) {
            mensaje("Debe iniciar sesión para realizar esta operación.");
            return false;
        }
        if (!"gerente".equalsIgnoreCase(cliente.getRol())) {
            mensaje("Esta opción es solo para gerentes.");
            return false;
        }
        return true;
    }

    /**
     * Lee el ID de usuario escrito. Solo acepta numeros enteros.
     * Si no es valido avisa el error y devuelve -1.
     */
    static public int leerIdUsuario(String texto) {
        String limpio = texto.trim();
        if (!limpio.matches("\\d{1,9}")) {
            mensaje("Por favor, ingrese únicamente números enteros para el ID del usuario.");
            return -1;
        }
        return Integer.parseInt(limpio);
    }
}
