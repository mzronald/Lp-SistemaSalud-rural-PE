package clases;

import persistencia.ConexionBD;
import persistencia.RepositorioSaludSQLite;
import seguridad.AutenticacionService;
import seguridad.SesionUsuario;
import ui.AccesoDialog;
import ui.VentanaPrincipal;

import javax.swing.*;
import java.nio.file.Path;

/** Punto de entrada: prepara el almacenamiento, autentica y abre la interfaz. */
public class Principal {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                ConexionBD db = new ConexionBD(Path.of("datos", "sistema_salud.db"));
                // Inicializa/migra SQLite y comprueba que la clave AES esté disponible.
                new RepositorioSaludSQLite(db);
                AutenticacionService auth = new AutenticacionService(db);
                SesionUsuario sesion = AccesoDialog.mostrar(null, auth).orElse(null);
                if (sesion != null) new VentanaPrincipal(sesion).setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null,
                        ex.getMessage() + "\n\nRevise SISTEMA_RURAL_AES_KEY y SISTEMA_RURAL_HMAC_KEY según README.md.",
                        "No se pudo iniciar el sistema", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
