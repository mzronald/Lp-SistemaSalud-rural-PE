package ui;

import seguridad.AutenticacionService;
import seguridad.RolUsuario;
import seguridad.SesionUsuario;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.Optional;

/** Asistente de primer administrador y ventana de inicio de sesión. */
public final class AccesoDialog {
    private AccesoDialog() { }

    public static Optional<SesionUsuario> mostrar(Component padre, AutenticacionService auth) {
        if (auth.necesitaAdministradorInicial() && !crearAdministradorInicial(padre, auth)) return Optional.empty();
        while (true) {
            JTextField usuario = new JTextField(18);
            JPasswordField clave = new JPasswordField(18);
            JPanel panel = new JPanel(new GridLayout(0,1,5,5));
            panel.add(new JLabel("Usuario")); panel.add(usuario);
            panel.add(new JLabel("Contraseña")); panel.add(clave);
            int opcion = JOptionPane.showConfirmDialog(padre,panel,"Acceso al Sistema de Salud",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);
            if(opcion!=JOptionPane.OK_OPTION)return Optional.empty();
            char[] password=clave.getPassword();
            try {
                Optional<SesionUsuario> sesion=auth.autenticar(usuario.getText(),password);
                if(sesion.isPresent())return sesion;
                JOptionPane.showMessageDialog(padre,"Usuario o contraseña incorrectos, o cuenta desactivada.","Acceso denegado",JOptionPane.WARNING_MESSAGE);
            } catch(RuntimeException ex) {
                Arrays.fill(password,'\0');
                JOptionPane.showMessageDialog(padre,ex.getMessage(),"Error de autenticación",JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private static boolean crearAdministradorInicial(Component padre, AutenticacionService auth) {
        while(true) {
            JTextField usuario=new JTextField(18);
            JPasswordField clave=new JPasswordField(18);
            JPasswordField confirmar=new JPasswordField(18);
            JPanel panel=new JPanel(new GridLayout(0,1,5,5));
            panel.add(new JLabel("No hay usuarios. Cree la cuenta inicial de administrador."));
            panel.add(new JLabel("Usuario (4-40 caracteres)"));panel.add(usuario);
            panel.add(new JLabel("Contraseña (12+ caracteres, mayúscula, minúscula, número y símbolo)"));panel.add(clave);
            panel.add(new JLabel("Repita la contraseña"));panel.add(confirmar);
            int op=JOptionPane.showConfirmDialog(padre,panel,"Configuración inicial",JOptionPane.OK_CANCEL_OPTION,JOptionPane.INFORMATION_MESSAGE);
            if(op!=JOptionPane.OK_OPTION)return false;
            char[] a=clave.getPassword(),b=confirmar.getPassword();
            if(!Arrays.equals(a,b)) {Arrays.fill(a,'\0');Arrays.fill(b,'\0');JOptionPane.showMessageDialog(padre,"Las contraseñas no coinciden.");continue;}
            try {auth.crearAdministradorInicial(usuario.getText(),a);Arrays.fill(b,'\0');
                JOptionPane.showMessageDialog(padre,"Administrador creado. Ahora inicie sesión.","Configuración completada",JOptionPane.INFORMATION_MESSAGE);return true;
            }catch(RuntimeException ex){Arrays.fill(a,'\0');Arrays.fill(b,'\0');JOptionPane.showMessageDialog(padre,ex.getMessage(),"No se pudo crear la cuenta",JOptionPane.WARNING_MESSAGE);}
        }
    }
}
