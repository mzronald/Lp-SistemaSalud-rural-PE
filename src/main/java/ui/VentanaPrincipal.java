package ui;

import clases.Atencion;
import clases.Cita;
import clases.EstadoCita;
import clases.Paciente;
import servicios.GestorSalud;
import servicios.FabricaRegistros;
import servicios.ReporteGeneral;
import persistencia.ConexionBD;
import seguridad.AuditoriaService;
import seguridad.SesionUsuario;
import java.nio.file.Path;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Ventana principal de escritorio. La interfaz solo captura datos y llama
 * a los métodos de GestorSalud; las reglas de negocio permanecen en servicios.
 */
public class VentanaPrincipal extends JFrame {
    private final GestorSalud gestor;
    private final SesionUsuario sesion;
    private final AuditoriaService auditoria;
    private final DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private JTextField txtCodigoPaciente;
    private JTextField txtNombre;
    private JTextField txtDni;
    private JTextField txtEdad;
    private JTextField txtBuscarPaciente;
    private JTable tablaPacientes;
    private DefaultTableModel modeloPacientes;

    private JTextField txtCodigoPacienteCita;
    private JTextField txtFechaCita;
    private JTextField txtCodigoCitaEstado;
    private JComboBox<EstadoCita> cmbEstadoCita;
    private JTable tablaCitas;
    private DefaultTableModel modeloCitas;

    private JTextField txtCodigoPacienteAtencion;
    private JTextField txtFechaAtencion;
    private JTextArea txtDescripcionAtencion;
    private JTable tablaAtenciones;
    private DefaultTableModel modeloAtenciones;

    private JTextArea areaReporte;

    public VentanaPrincipal() { this(null); }

    public VentanaPrincipal(SesionUsuario sesion) {
        this.sesion = sesion;
        this.gestor = sesion == null ? new GestorSalud() : new GestorSalud(sesion);
        this.auditoria = sesion == null ? null : new AuditoriaService(new ConexionBD(Path.of("datos", "sistema_salud.db")));
        setTitle("Sistema de Gestión Administrativa - Puesto de Salud" + (sesion == null ? "" : " · " + sesion.usuario() + " (" + sesion.rol() + ")"));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 650));
        setSize(1120, 720);
        setLocationRelativeTo(null);
        setContentPane(crearContenido());
        refrescarTodo();
    }

    private JPanel crearContenido() {
        JPanel raiz = new JPanel(new BorderLayout(12, 12));
        raiz.setBorder(new EmptyBorder(16, 18, 16, 18));
        raiz.setBackground(new Color(245, 248, 250));

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);
        JLabel titulo = new JLabel("Gestión del Puesto de Salud");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 25));
        titulo.setForeground(new Color(25, 65, 90));
        JLabel subtitulo = new JLabel("Administración de pacientes, citas y atenciones · Datos ficticios");
        subtitulo.setForeground(new Color(85, 105, 118));
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(titulo);
        textos.add(Box.createVerticalStrut(5));
        textos.add(subtitulo);
        encabezado.add(textos, BorderLayout.WEST);
        raiz.add(encabezado, BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(new Font("SansSerif", Font.BOLD, 14));
        pestanas.addTab("Pacientes", crearPanelPacientes());
        pestanas.addTab("Citas", crearPanelCitas());
        pestanas.addTab("Atenciones", crearPanelAtenciones());
        pestanas.addTab("Reportes", crearPanelReportes());
        if (sesion != null && sesion.esAdministrador()) {
            pestanas.addTab("Administración y privacidad", new PanelAdministracion(sesion, new ConexionBD(Path.of("datos", "sistema_salud.db"))));
        }
        raiz.add(pestanas, BorderLayout.CENTER);

        JLabel pie = new JLabel("Base de datos local SQLite · Utilice únicamente datos ficticios en esta versión.");
        pie.setFont(new Font("SansSerif", Font.PLAIN, 11));
        pie.setForeground(new Color(105, 115, 125));
        raiz.add(pie, BorderLayout.SOUTH);
        return raiz;
    }

    private JPanel crearPanelPacientes() {
        JPanel panel = panelBase();
        JPanel formulario = formulario("Registrar paciente");
        txtCodigoPaciente = campo();
        txtNombre = campo();
        txtDni = campo();
        txtEdad = campo();

        agregarCampo(formulario, "Código (número positivo)", txtCodigoPaciente);
        agregarCampo(formulario, "Nombre completo ficticio", txtNombre);
        agregarCampo(formulario, "DNI (8 dígitos)", txtDni);
        agregarCampo(formulario, "Edad", txtEdad);

        JButton btnRegistrar = boton("Registrar paciente");
        btnRegistrar.setForeground(Color.DARK_GRAY);
        btnRegistrar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRegistrar.addActionListener(e -> registrarPaciente());
        JButton btnLimpiar = botonSecundario("Limpiar");
        btnLimpiar.addActionListener(e -> limpiarFormularioPaciente());
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        acciones.setOpaque(false);
        acciones.add(btnRegistrar);
        acciones.add(btnLimpiar);
        formulario.add(acciones);
        if (sesion != null && !sesion.puedeModificarRegistros()) {
            txtCodigoPaciente.setEnabled(false); txtNombre.setEnabled(false); txtDni.setEnabled(false); txtEdad.setEnabled(false);
            btnRegistrar.setEnabled(false); btnLimpiar.setEnabled(false);
        }

        JPanel busqueda = new JPanel(new BorderLayout(8, 0));
        busqueda.setOpaque(false);
        busqueda.setBorder(new EmptyBorder(8, 0, 8, 0));
        txtBuscarPaciente = campo();
        txtBuscarPaciente.setToolTipText("Escribe el código o DNI completo");
        JButton btnBuscar = boton("Buscar");
        btnBuscar.setForeground(Color.DARK_GRAY);
        btnBuscar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnBuscar.addActionListener(e -> buscarPaciente());
        JButton btnMostrarTodos = botonSecundario("Mostrar todos");
        btnMostrarTodos.addActionListener(e -> refrescarPacientes());
        busqueda.add(new JLabel("Buscar por código o DNI:"), BorderLayout.WEST);
        busqueda.add(txtBuscarPaciente, BorderLayout.CENTER);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        botones.setOpaque(false);
        botones.add(btnBuscar);
        botones.add(btnMostrarTodos);
        busqueda.add(botones, BorderLayout.EAST);

        modeloPacientes = modelo(new String[]{"Código", "Nombre", "DNI protegido", "Edad"});
        tablaPacientes = new JTable(modeloPacientes);
        configurarTabla(tablaPacientes);

        JPanel centro = new JPanel(new BorderLayout(8, 8));
        centro.setOpaque(false);
        centro.add(busqueda, BorderLayout.NORTH);
        centro.add(new JScrollPane(tablaPacientes), BorderLayout.CENTER);

        panel.add(formulario, BorderLayout.WEST);
        panel.add(centro, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelCitas() {
        JPanel panel = panelBase();
        JPanel formulario = formulario("Programar / actualizar cita");
        txtCodigoPacienteCita = campo();
        txtFechaCita = campo();
        txtFechaCita.setText(LocalDateTime.now().plusDays(1).withSecond(0).withNano(0).format(formatoFecha));
        agregarCampo(formulario, "Código del paciente", txtCodigoPacienteCita);
        agregarCampo(formulario, "Fecha y hora (yyyy-MM-dd HH:mm)", txtFechaCita);

        JButton btnProgramar = boton("Programar cita");
        btnProgramar.setForeground(Color.DARK_GRAY);
        btnProgramar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnProgramar.addActionListener(e -> programarCita());
        formulario.add(btnProgramar);
        formulario.add(Box.createVerticalStrut(16));
        formulario.add(new JSeparator());
        formulario.add(Box.createVerticalStrut(12));

        txtCodigoCitaEstado = campo();
        cmbEstadoCita = new JComboBox<>(EstadoCita.values());
        agregarCampo(formulario, "Código de cita", txtCodigoCitaEstado);
        agregarCampo(formulario, "Nuevo estado", cmbEstadoCita);
        JButton btnEstado = boton("Actualizar estado");
        btnEstado.setForeground(Color.DARK_GRAY);
        btnEstado.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnEstado.addActionListener(e -> actualizarEstadoCita());
        formulario.add(btnEstado);
        if (sesion != null && !sesion.puedeModificarRegistros()) {
            txtCodigoPacienteCita.setEnabled(false); txtFechaCita.setEnabled(false); txtCodigoCitaEstado.setEnabled(false);
            cmbEstadoCita.setEnabled(false); btnProgramar.setEnabled(false); btnEstado.setEnabled(false);
        }

        modeloCitas = modelo(new String[]{"Código cita", "Código paciente", "Paciente", "Fecha y hora", "Estado"});
        tablaCitas = new JTable(modeloCitas);
        configurarTabla(tablaCitas);
        panel.add(formulario, BorderLayout.WEST);
        panel.add(new JScrollPane(tablaCitas), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelAtenciones() {
        JPanel panel = panelBase();
        JPanel formulario = formulario("Registrar atención");
        txtCodigoPacienteAtencion = campo();
        txtFechaAtencion = campo();
        txtFechaAtencion.setText(LocalDateTime.now().withSecond(0).withNano(0).format(formatoFecha));
        txtDescripcionAtencion = new JTextArea(5, 18);
        txtDescripcionAtencion.setLineWrap(true);
        txtDescripcionAtencion.setWrapStyleWord(true);

        agregarCampo(formulario, "Código del paciente", txtCodigoPacienteAtencion);
        agregarCampo(formulario, "Fecha y hora (yyyy-MM-dd HH:mm)", txtFechaAtencion);
        formulario.add(etiqueta("Descripción administrativa de la atención"));
        formulario.add(new JScrollPane(txtDescripcionAtencion));

        JButton btnRegistrar = boton("Registrar atención");
        btnRegistrar.setForeground(Color.DARK_GRAY);
        btnRegistrar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRegistrar.addActionListener(e -> registrarAtencion());
        formulario.add(btnRegistrar);
        if (sesion != null && !sesion.puedeModificarRegistros()) {
            txtCodigoPacienteAtencion.setEnabled(false); txtFechaAtencion.setEnabled(false); txtDescripcionAtencion.setEnabled(false); btnRegistrar.setEnabled(false);
        }

        modeloAtenciones = modelo(new String[]{"Código atención", "Código paciente", "Paciente", "Fecha y hora", "Descripción"});
        tablaAtenciones = new JTable(modeloAtenciones);
        configurarTabla(tablaAtenciones);
        panel.add(formulario, BorderLayout.WEST);
        panel.add(new JScrollPane(tablaAtenciones), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelReportes() {
        JPanel panel = panelBase();
        areaReporte = new JTextArea();
        areaReporte.setEditable(false);
        areaReporte.setFont(new Font("Monospaced", Font.PLAIN, 15));
        areaReporte.setBorder(new EmptyBorder(18, 18, 18, 18));
        JButton btnActualizar = boton("Actualizar reporte");
        btnActualizar.setForeground(Color.DARK_GRAY);
        btnActualizar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnActualizar.addActionListener(e -> refrescarReporte());
        panel.add(btnActualizar, BorderLayout.NORTH);
        panel.add(new JScrollPane(areaReporte), BorderLayout.CENTER);
        return panel;
    }

    private void registrarPaciente() {
        try {
            int codigo = Integer.parseInt(txtCodigoPaciente.getText().trim());
            String nombre = txtNombre.getText().trim();
            String dni = txtDni.getText().trim();
            int edad = Integer.parseInt(txtEdad.getText().trim());

            Paciente paciente = FabricaRegistros.crearPaciente(codigo, nombre, dni, edad);
            gestor.registrarPaciente(paciente);
            auditar("REGISTRAR_PACIENTE", "pacientes", String.valueOf(codigo), "Alta de paciente");
            refrescarTodo();
            limpiarFormularioPaciente();
            JOptionPane.showMessageDialog(this, "Paciente registrado correctamente.",
                    "Registro exitoso", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            mostrarError("Código y edad deben ser números enteros.");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        } catch (IllegalStateException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void buscarPaciente() {
        String criterio = txtBuscarPaciente.getText().trim();
        if (criterio.isEmpty()) {
            mostrarError("Escribe un código o DNI para buscar.");
            return;
        }
        try {
            modeloPacientes.setRowCount(0);
            Paciente encontrado = null;
            if (criterio.matches("\\d+")) {
                try {
                    encontrado = gestor.buscarPacientePorCodigo(Integer.parseInt(criterio)).orElse(null);
                } catch (NumberFormatException ignored) {
                    // Se intenta como DNI cuando el número no cabe en un entero.
                }
                if (encontrado == null && criterio.matches("\\d{8}")) {
                    encontrado = gestor.buscarPacientePorDni(criterio).orElse(null);
                }
            }
            if (encontrado != null) {
                agregarPacienteATabla(encontrado);
                auditar("CONSULTAR_PACIENTE", "pacientes", String.valueOf(encontrado.getCodigo()), "Consulta de ficha");
            } else {
                JOptionPane.showMessageDialog(this, "No se encontró un paciente con ese código o DNI.",
                        "Sin resultados", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        } catch (IllegalStateException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void programarCita() {
        try {
            int codigoPaciente = Integer.parseInt(txtCodigoPacienteCita.getText().trim());
            LocalDateTime fecha = LocalDateTime.parse(txtFechaCita.getText().trim(), formatoFecha);
            Cita cita = gestor.programarCita(codigoPaciente, fecha);
            auditar("PROGRAMAR_CITA", "citas", String.valueOf(cita.getCodigo()), "Cita creada");
            refrescarTodo();
            JOptionPane.showMessageDialog(this, "Cita programada. Código: " + cita.getCodigo(),
                    "Operación exitosa", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            mostrarError("El código del paciente debe ser un número entero.");
        } catch (DateTimeParseException ex) {
            mostrarError("Fecha inválida. Usa el formato yyyy-MM-dd HH:mm, por ejemplo 2026-12-15 09:30.");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void actualizarEstadoCita() {
        try {
            int codigo = Integer.parseInt(txtCodigoCitaEstado.getText().trim());
            EstadoCita estado = (EstadoCita) cmbEstadoCita.getSelectedItem();
            gestor.actualizarEstadoCita(codigo, estado);
            auditar("ACTUALIZAR_CITA", "citas", String.valueOf(codigo), "Estado=" + estado);
            refrescarTodo();
            JOptionPane.showMessageDialog(this, "Estado de la cita actualizado.",
                    "Operación exitosa", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            mostrarError("Ingresa un código de cita válido.");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void registrarAtencion() {
        try {
            int codigoPaciente = Integer.parseInt(txtCodigoPacienteAtencion.getText().trim());
            LocalDateTime fecha = LocalDateTime.parse(txtFechaAtencion.getText().trim(), formatoFecha);
            Atencion atencion = gestor.registrarAtencion(
                    codigoPaciente, fecha, txtDescripcionAtencion.getText());
            auditar("REGISTRAR_ATENCION", "atenciones", String.valueOf(atencion.getCodigo()), "Atención administrativa registrada");
            refrescarTodo();
            txtDescripcionAtencion.setText("");
            JOptionPane.showMessageDialog(this, "Atención registrada. Código: " + atencion.getCodigo(),
                    "Operación exitosa", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            mostrarError("El código del paciente debe ser un número entero.");
        } catch (DateTimeParseException ex) {
            mostrarError("Fecha inválida. Usa el formato yyyy-MM-dd HH:mm.");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void refrescarTodo() {
        refrescarPacientes();
        refrescarCitas();
        refrescarAtenciones();
        refrescarReporte();
    }

    private void refrescarPacientes() {
        if (modeloPacientes == null) return;
        modeloPacientes.setRowCount(0);
        gestor.listarPacientes().forEach(this::agregarPacienteATabla);
    }

    private void agregarPacienteATabla(Paciente p) {
        modeloPacientes.addRow(new Object[]{
                p.getCodigo(), p.getNombre(), p.getDniEnmascarado(), p.getEdad()
        });
    }

    private void refrescarCitas() {
        if (modeloCitas == null) return;
        modeloCitas.setRowCount(0);
        for (Cita c : gestor.listarCitas()) {
            modeloCitas.addRow(new Object[]{
                    c.getCodigo(), c.getPaciente().getCodigo(), c.getPaciente().getNombre(),
                    c.getFechaHora().format(formatoFecha), c.getEstado()
            });
        }
    }

    private void refrescarAtenciones() {
        if (modeloAtenciones == null) return;
        modeloAtenciones.setRowCount(0);
        for (Atencion a : gestor.listarAtenciones()) {
            modeloAtenciones.addRow(new Object[]{
                    a.getCodigo(), a.getPaciente().getCodigo(), a.getPaciente().getNombre(),
                    a.getFechaHora().format(formatoFecha), a.getDescripcion()
            });
        }
    }

    private void refrescarReporte() {
        if (areaReporte == null) return;
        ReporteGeneral r = gestor.generarReporte();
        areaReporte.setText(
                "REPORTE GENERAL DEL PUESTO DE SALUD\n"
                + "===================================\n\n"
                + "Pacientes registrados:       " + r.totalPacientes() + "\n"
                + "Citas programadas:           " + r.totalCitas() + "\n"
                + "  - Pendientes:              " + r.citasPendientes() + "\n"
                + "  - Atendidas:               " + r.citasAtendidas() + "\n"
                + "  - Canceladas:              " + r.citasCanceladas() + "\n"
                + "Atenciones registradas:      " + r.totalAtenciones() + "\n"
                + String.format("Promedio de edad:            %.2f años%n", r.promedioEdad())
                + "\nNota: información de demostración con datos ficticios."
        );
    }

    private void limpiarFormularioPaciente() {
        txtCodigoPaciente.setText("");
        txtNombre.setText("");
        txtDni.setText("");
        txtEdad.setText("");
        txtCodigoPaciente.requestFocus();
    }

    private void auditar(String accion, String entidad, String referencia, String detalle) {
        if (auditoria != null && sesion != null) {
            try { auditoria.registrar(sesion, accion, entidad, referencia, detalle); }
            catch (RuntimeException ex) { mostrarError("La operación se completó, pero no se pudo guardar el evento de auditoría: " + ex.getMessage()); }
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Revisar información", JOptionPane.WARNING_MESSAGE);
    }

    private JPanel panelBase() {
        JPanel p = new JPanel(new BorderLayout(14, 14));
        p.setBorder(new EmptyBorder(16, 12, 12, 12));
        p.setBackground(Color.WHITE);
        return p;
    }

    private JPanel formulario(String titulo) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setPreferredSize(new Dimension(285, 10));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 228, 232)),
                new EmptyBorder(12, 12, 12, 12)));
        p.setBackground(new Color(250, 252, 253));
        JLabel t = new JLabel(titulo);
        t.setFont(new Font("SansSerif", Font.BOLD, 16));
        t.setForeground(new Color(25, 75, 95));
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(t);
        p.add(Box.createVerticalStrut(14));
        return p;
    }

    private void agregarCampo(JPanel panel, String texto, JComponent campo) {
        JLabel label = etiqueta(texto);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createVerticalStrut(4));
        panel.add(campo);
        panel.add(Box.createVerticalStrut(10));
    }

    private JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        return l;
    }

    private JTextField campo() {
        JTextField t = new JTextField();
        t.setFont(new Font("SansSerif", Font.PLAIN, 13));
        t.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(195, 207, 214)),
                new EmptyBorder(6, 8, 6, 8)));
        return t;
    }

    private JButton boton(String texto) {
        JButton b = new JButton(texto);
        b.setFocusPainted(false);
        b.setBackground(new Color(27, 112, 145));
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton botonSecundario(String texto) {
        JButton b = new JButton(texto);
        b.setFocusPainted(false);
        b.setFont(new Font("SansSerif", Font.PLAIN, 12));
        return b;
    }

    private DefaultTableModel modelo(String[] columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void configurarTabla(JTable tabla) {
        tabla.setRowHeight(27);
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoCreateRowSorter(true);
    }
}
