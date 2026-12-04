/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;
import java.awt.Image;
import javax.swing.AbstractButton;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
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
    
    static public void mensaje(String texto) {
        JOptionPane.showMessageDialog(null, texto);
    }

    /** Devuelve la cuenta del cliente que inicio sesion, o null (avisando) si no tiene. */
    static public Cuenta cuentaActiva() {
        BancoContext contexto = BancoContext.getInstancia();
        Cliente cliente = contexto.getClienteActivo();
        Cuenta cuenta = (cliente == null) ? null : contexto.getCuentas().obtener(cliente.getId());
        if (cuenta == null) {
            mensaje("Este usuario no tiene una cuenta para operar");
        }
        return cuenta;
    }

    /** Revisa la contrasena escrita contra la del cliente activo; avisa si no coincide. */
    static public boolean passwordCorrecta(String texto) {
        Cliente cliente = BancoContext.getInstancia().getClienteActivo();
        boolean correcta = cliente != null && cliente.getPassword().equals(texto);
        if (!correcta) {
            mensaje("Contraseña incorrecta");
        }
        return correcta;
    }

    /** Igual que passwordCorrecta pero la pide en una ventanita (para los prestamos). */
    static public boolean pedirPassword() {
        JPasswordField campo = new JPasswordField();
        int respuesta = JOptionPane.showConfirmDialog(null, campo, "Confirmar contraseña",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return respuesta == JOptionPane.OK_OPTION && passwordCorrecta(new String(campo.getPassword()));
    }

    /** Convierte el texto a monto; si no es un numero valido devuelve NaN (el servicio lo rechaza). */
    static public double leerMonto(String texto) {
        try {
            double monto = Double.parseDouble(texto.trim().replace("$", "").replace(",", ""));
            return Double.isInfinite(monto) ? Double.NaN : monto;
        } catch (NumberFormatException e) {
            return Double.NaN;
        }
    }

    /** Formato de dinero con dos decimales: 1,234.50 */
    static public String dinero(double valor) {
        return String.format(java.util.Locale.US, "%,.2f", valor);
    }
    
    
    
}
