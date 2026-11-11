package clases;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import ui.VentanaPrincipal;

/** Punto de entrada de la aplicación de escritorio. */
public class Principal {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                // Se conserva el aspecto predeterminado si el sistema no está disponible.
            }
            new VentanaPrincipal().setVisible(true);
        });
    }
}
