package clases;

import java.nio.file.Path;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import persistencia.ConexionBD;
import persistencia.RepositorioSaludSQLite;
import seguridad.AutenticacionService;
import seguridad.CifradoDatos;
import seguridad.ProteccionDni;
import seguridad.SesionUsuario;
import ui.AccesoDialog;
import ui.VentanaPrincipal;

/** Punto de entrada: prepara el almacenamiento, autentica y abre la interfaz. */
public class Principal {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                CifradoDatos cifrado = CifradoDatos.desdeEntorno();
                ProteccionDni.validarConfiguracion();
                ConexionBD db = new ConexionBD(Path.of("datos", "sistema_salud.db"));
                // Valida ambas claves antes de abrir o migrar la base de datos.
                new RepositorioSaludSQLite(db, cifrado);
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
