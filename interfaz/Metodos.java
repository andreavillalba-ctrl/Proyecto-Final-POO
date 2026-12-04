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
    
    
    
}
