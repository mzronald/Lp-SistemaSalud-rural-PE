package servicios;

import clases.Atencion;
import clases.Cita;
import clases.EstadoCita;
import clases.Paciente;
import persistencia.ConexionBD;
import persistencia.RepositorioSalud;
import persistencia.RepositorioSaludSQLite;
import seguridad.ProteccionDni;
import seguridad.SesionUsuario;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Servicio de negocio: conserva las reglas y delega el almacenamiento al repositorio. */
public class GestorSalud {
    private final RepositorioSalud repositorio;
    private final SesionUsuario sesion;

    /** Configuración normal: SQLite local en datos/sistema_salud.db. */
    public GestorSalud() {
        this(new ConexionBD(Path.of("datos", "sistema_salud.db")), null);
    }

    /** Constructor de la aplicación autenticada; aplica permisos a las operaciones de escritura. */
    public GestorSalud(SesionUsuario sesion) {
        this(new ConexionBD(Path.of("datos", "sistema_salud.db")), Objects.requireNonNull(sesion));
    }

    private GestorSalud(ConexionBD conexion, SesionUsuario sesion) {
        this(new RepositorioSaludSQLite(conexion), sesion);
    }

    /** Constructor útil para pruebas y para elegir una ubicación de base de datos. */
    public GestorSalud(ConexionBD conexion) {
        this(new RepositorioSaludSQLite(conexion), null);
    }

    /** Permite inyectar una implementación alternativa o simulada. */
    public GestorSalud(RepositorioSalud repositorio) {
        this(repositorio, null);
    }

    public GestorSalud(RepositorioSalud repositorio, SesionUsuario sesion) {
        this.repositorio = Objects.requireNonNull(repositorio, "El repositorio es obligatorio.");
        this.sesion = sesion;
    }

    private void exigirEdicion() { if (sesion != null) sesion.exigirEdicion(); }

    public void registrarPaciente(Paciente paciente) {
        exigirEdicion();
        Objects.requireNonNull(paciente, "El paciente es obligatorio.");
        if (repositorio.existeCodigoPaciente(paciente.getCodigo()))
            throw new IllegalArgumentException("Ya existe un paciente con ese código.");
        if (repositorio.existeHuellaPaciente(paciente.getHuellaDni()))
            throw new IllegalArgumentException("Ya existe un paciente con ese DNI.");
        repositorio.guardarPaciente(paciente);
    }

    public Optional<Paciente> buscarPacientePorCodigo(int codigo) {
        return repositorio.buscarPacientePorCodigo(codigo);
    }

    public Optional<Paciente> buscarPacientePorDni(String dni) {
        if (dni == null || !dni.matches("\\d{8}"))
            throw new IllegalArgumentException("Ingrese un DNI válido de 8 dígitos.");
        return repositorio.buscarPacientePorHuella(ProteccionDni.generarHmac(dni));
    }

    public List<Paciente> listarPacientes() {
        return repositorio.listarPacientes().stream()
                .sorted(Comparator.comparingInt(Paciente::getCodigo)).toList();
    }

    public Cita programarCita(int codigoPaciente, LocalDateTime fechaHora) {
        exigirEdicion();
        Paciente paciente = buscarPacientePorCodigo(codigoPaciente)
                .orElseThrow(() -> new IllegalArgumentException("No existe el paciente indicado."));
        Objects.requireNonNull(fechaHora, "La fecha y hora son obligatorias.");
        if (repositorio.existeConflictoCita(codigoPaciente, fechaHora))
            throw new IllegalArgumentException("El paciente ya tiene una cita en esa fecha y hora.");
        Cita cita = FabricaRegistros.crearCita(repositorio.siguienteCodigoCita(), paciente, fechaHora);
        return repositorio.guardarCita(cita);
    }

    public void actualizarEstadoCita(int codigoCita, EstadoCita nuevoEstado) {
        exigirEdicion();
        Objects.requireNonNull(nuevoEstado, "El estado es obligatorio.");
        if (buscarCitaPorCodigo(codigoCita).isEmpty())
            throw new IllegalArgumentException("No existe la cita indicada.");
        repositorio.actualizarEstadoCita(codigoCita, nuevoEstado);
    }

    public Optional<Cita> buscarCitaPorCodigo(int codigo) {
        return repositorio.buscarCitaPorCodigo(codigo);
    }

    public List<Cita> listarCitas() {
        return repositorio.listarCitas().stream()
                .sorted(Comparator.comparing(Cita::getFechaHora)).toList();
    }

    public Atencion registrarAtencion(int codigoPaciente, LocalDateTime fechaHora, String descripcion) {
        exigirEdicion();
        Paciente paciente = buscarPacientePorCodigo(codigoPaciente)
                .orElseThrow(() -> new IllegalArgumentException("No existe el paciente indicado."));
        Atencion atencion = FabricaRegistros.crearAtencion(
                repositorio.siguienteCodigoAtencion(), paciente, fechaHora, descripcion);
        return repositorio.guardarAtencion(atencion);
    }

    public List<Atencion> listarAtenciones() {
        return repositorio.listarAtenciones().stream()
                .sorted(Comparator.comparing(Atencion::getFechaHora).reversed()).toList();
    }

    public ReporteGeneral generarReporte() {
        List<Paciente> pacientes = listarPacientes();
        List<Cita> citas = listarCitas();
        List<Atencion> atenciones = listarAtenciones();
        long pendientes = citas.stream().filter(c -> c.getEstado() == EstadoCita.PENDIENTE).count();
        long atendidas = citas.stream().filter(c -> c.getEstado() == EstadoCita.ATENDIDA).count();
        long canceladas = citas.stream().filter(c -> c.getEstado() == EstadoCita.CANCELADA).count();
        double promedioEdad = pacientes.stream().mapToInt(Paciente::getEdad).average().orElse(0.0);
        return new ReporteGeneral(pacientes.size(), citas.size(), pendientes, atendidas,
                canceladas, atenciones.size(), promedioEdad);
    }
}
