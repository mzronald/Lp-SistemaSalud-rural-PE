package ui;

import persistencia.ConexionBD;
import seguridad.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.nio.file.Path;
import java.util.List;

/** Herramientas administrativas: usuarios, auditoría, solicitudes ARCO y respaldos. */
public final class PanelAdministracion extends JPanel {
    private final SesionUsuario sesion;
    private final AutenticacionService auth;
    private final AuditoriaService auditoria;
    private final GestionArcoService arco;
    private final RespaldoService respaldos;
    private final DefaultTableModel usuariosModel=modelo("ID","Usuario","Rol","Estado","Creado","Último acceso");
    private final DefaultTableModel arcoModel=modelo("ID","Fecha","Tipo","Paciente","Solicitud","Estado","Registrado por","Respuesta");
    private final DefaultTableModel auditoriaModel=modelo("Fecha","Usuario","Acción","Entidad","Referencia","Detalle");

    public PanelAdministracion(SesionUsuario sesion, ConexionBD db) {
        this.sesion=sesion; this.auth=new AutenticacionService(db); this.auditoria=new AuditoriaService(db);
        this.arco=new GestionArcoService(db); this.respaldos=new RespaldoService(db);
        setLayout(new BorderLayout());
        JTabbedPane tabs=new JTabbedPane();
        tabs.addTab("Usuarios y roles",panelUsuarios());
        tabs.addTab("Solicitudes ARCO",panelArco());
        tabs.addTab("Auditoría",panelAuditoria());
        tabs.addTab("Respaldos",panelRespaldos());
        add(tabs,BorderLayout.CENTER);
        refrescarUsuarios();refrescarArco();refrescarAuditoria();
    }

    private JPanel panelUsuarios(){
        JPanel p=new JPanel(new BorderLayout(8,8));
        JPanel form=new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField nombre=new JTextField(12);JPasswordField clave=new JPasswordField(14);
        JComboBox<RolUsuario> rol=new JComboBox<>(RolUsuario.values());
        JButton crear=new JButton("Crear usuario");
        form.add(new JLabel("Usuario"));form.add(nombre);form.add(new JLabel("Contraseña"));form.add(clave);form.add(new JLabel("Rol"));form.add(rol);form.add(crear);
        crear.addActionListener(e->{char[] pass=clave.getPassword();try{auth.crearUsuario(sesion,nombre.getText(),pass,(RolUsuario)rol.getSelectedItem());nombre.setText("");clave.setText("");refrescarUsuarios();JOptionPane.showMessageDialog(this,"Usuario creado.");}catch(RuntimeException ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Error",JOptionPane.WARNING_MESSAGE);}});
        JTable tabla=new JTable(usuariosModel);p.add(form,BorderLayout.NORTH);p.add(new JScrollPane(tabla),BorderLayout.CENTER);
        JPanel abajo=new JPanel(new FlowLayout(FlowLayout.LEFT));JButton actualizar=new JButton("Actualizar lista");JButton estado=new JButton("Activar / desactivar seleccionado");JButton reset=new JButton("Restablecer contraseña");
        actualizar.addActionListener(e->refrescarUsuarios());estado.addActionListener(e->{int fila=tabla.getSelectedRow();if(fila<0)return;int id=Integer.parseInt(usuariosModel.getValueAt(fila,0).toString());boolean activar="Inactivo".equals(usuariosModel.getValueAt(fila,3));try{auth.cambiarEstadoUsuario(sesion,id,activar);refrescarUsuarios();}catch(RuntimeException ex){JOptionPane.showMessageDialog(this,ex.getMessage());}});
        reset.addActionListener(e->{int fila=tabla.getSelectedRow();if(fila<0){JOptionPane.showMessageDialog(this,"Seleccione un usuario.");return;}int id=Integer.parseInt(usuariosModel.getValueAt(fila,0).toString());JPasswordField nueva=new JPasswordField(18);int op=JOptionPane.showConfirmDialog(this,nueva,"Nueva contraseña (12+ caracteres)",JOptionPane.OK_CANCEL_OPTION);if(op==JOptionPane.OK_OPTION)try{auth.restablecerClave(sesion,id,nueva.getPassword());JOptionPane.showMessageDialog(this,"Contraseña restablecida.");}catch(RuntimeException ex){JOptionPane.showMessageDialog(this,ex.getMessage());}});
        abajo.add(actualizar);abajo.add(estado);abajo.add(reset);p.add(abajo,BorderLayout.SOUTH);return p;
    }

    private JPanel panelArco(){
        JPanel p=new JPanel(new BorderLayout(8,8));JPanel form=new JPanel(new GridLayout(0,2,6,6));form.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        JComboBox<String> tipo=new JComboBox<>(GestionArcoService.TIPOS.toArray(String[]::new));JTextField codigo=new JTextField();JTextArea descripcion=new JTextArea(3,25);JScrollPane desc=new JScrollPane(descripcion);
        form.add(new JLabel("Tipo de solicitud"));form.add(tipo);form.add(new JLabel("Código de paciente (opcional)"));form.add(codigo);form.add(new JLabel("Descripción de la solicitud"));form.add(desc);
        JButton registrar=new JButton("Registrar solicitud ARCO");form.add(new JLabel());form.add(registrar);
        registrar.addActionListener(e->{try{Integer cod=codigo.getText().isBlank()?null:Integer.valueOf(codigo.getText().trim());int id=arco.registrar(sesion,(String)tipo.getSelectedItem(),cod,descripcion.getText());descripcion.setText("");codigo.setText("");refrescarArco();JOptionPane.showMessageDialog(this,"Solicitud registrada. Código: "+id);}catch(RuntimeException ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Error",JOptionPane.WARNING_MESSAGE);}});
        JTable tabla=new JTable(arcoModel);JPanel abajo=new JPanel(new FlowLayout(FlowLayout.LEFT));JComboBox<String> estado=new JComboBox<>(GestionArcoService.ESTADOS.toArray(String[]::new));JTextField respuesta=new JTextField(24);JButton cambiar=new JButton("Actualizar solicitud seleccionada");JButton refrescar=new JButton("Actualizar lista");
        cambiar.addActionListener(e->{int f=tabla.getSelectedRow();if(f<0){JOptionPane.showMessageDialog(this,"Seleccione una solicitud.");return;}try{arco.actualizarEstado(sesion,Integer.parseInt(arcoModel.getValueAt(f,0).toString()),(String)estado.getSelectedItem(),respuesta.getText());refrescarArco();}catch(RuntimeException ex){JOptionPane.showMessageDialog(this,ex.getMessage());}});
        refrescar.addActionListener(e->refrescarArco());abajo.add(new JLabel("Estado"));abajo.add(estado);abajo.add(new JLabel("Respuesta"));abajo.add(respuesta);abajo.add(cambiar);abajo.add(refrescar);
        p.add(form,BorderLayout.NORTH);p.add(new JScrollPane(tabla),BorderLayout.CENTER);p.add(abajo,BorderLayout.SOUTH);return p;
    }

    private JPanel panelAuditoria(){JPanel p=new JPanel(new BorderLayout(8,8));JTable tabla=new JTable(auditoriaModel);JButton b=new JButton("Actualizar eventos");b.addActionListener(e->refrescarAuditoria());p.add(b,BorderLayout.NORTH);p.add(new JScrollPane(tabla),BorderLayout.CENTER);return p;}
    private JPanel panelRespaldos(){JPanel p=new JPanel(new BorderLayout(12,12));p.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));
        JTextArea info=new JTextArea("Los respaldos se generan cifrados con AES-256-GCM usando SISTEMA_RURAL_AES_KEY.\nConserve la clave fuera del equipo y separada del respaldo.\nLa restauración se realiza a un archivo nuevo; no sobrescribe la base activa.");info.setEditable(false);info.setOpaque(false);
        JButton crear=new JButton("Crear respaldo cifrado…");crear.addActionListener(e->{JFileChooser fc=new JFileChooser();fc.setSelectedFile(new java.io.File(RespaldoService.nombreSugerido()));if(fc.showSaveDialog(this)==JFileChooser.APPROVE_OPTION)try{Path out=respaldos.crearRespaldo(sesion,fc.getSelectedFile().toPath());JOptionPane.showMessageDialog(this,"Respaldo cifrado creado:\n"+out);}catch(RuntimeException ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);}});
        JButton restaurar=new JButton("Descifrar respaldo a un archivo nuevo…");restaurar.addActionListener(e->{JFileChooser in=new JFileChooser();if(in.showOpenDialog(this)!=JFileChooser.APPROVE_OPTION)return;JFileChooser out=new JFileChooser();out.setSelectedFile(new java.io.File("sistema-salud-restaurado.db"));if(out.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION)return;try{Path path=respaldos.restaurarRespaldo(sesion,in.getSelectedFile().toPath(),out.getSelectedFile().toPath());JOptionPane.showMessageDialog(this,"Archivo restaurado (no activado):\n"+path);}catch(RuntimeException ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);}});
        JPanel botones=new JPanel(new FlowLayout(FlowLayout.LEFT));botones.add(crear);botones.add(restaurar);p.add(info,BorderLayout.NORTH);p.add(botones,BorderLayout.CENTER);return p;}

    private void refrescarUsuarios(){llenar(usuariosModel,auth.listarUsuarios(sesion));}
    private void refrescarArco(){llenar(arcoModel,arco.listar(sesion));}
    private void refrescarAuditoria(){llenar(auditoriaModel,auditoria.ultimos(sesion,200));}
    private static void llenar(DefaultTableModel m,List<String[]> filas){m.setRowCount(0);for(String[] f:filas)m.addRow(f);}
    private static DefaultTableModel modelo(String... columnas){return new DefaultTableModel(columnas,0){@Override public boolean isCellEditable(int r,int c){return false;}};}
}
