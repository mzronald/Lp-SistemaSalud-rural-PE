package servicios;

import clases.Atencion;
import clases.Cita;
import clases.EstadoCita;
import clases.Paciente;
import seguridad.ProteccionDni;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Servicio de negocio de la aplicación.
 * En esta etapa utiliza colecciones en memoria. En la etapa de repositorios
 * se reemplazarán por interfaces sin cambiar las reglas del negocio.
 */
public class GestorSalud {
    private final List<Paciente> pacientes = new ArrayList<>();
    private final List<Cita> citas = new ArrayList<>();
    private final List<Atencion> atenciones = new ArrayList<>();

    private int siguienteCodigoCita = 1;
    private int siguienteCodigoAtencion = 1;

    public void registrarPaciente(Paciente paciente) {
        Objects.requireNonNull(paciente, "El paciente es obligatorio.");

        boolean codigoDuplicado = pacientes.stream()
                .anyMatch(p -> p.getCodigo() == paciente.getCodigo());
        if (codigoDuplicado) {
            throw new IllegalArgumentException("Ya existe un paciente con ese código.");
        }

        boolean dniDuplicado = pacientes.stream()
                .anyMatch(p -> ProteccionDni.coincidenHuellas(
                        p.getHuellaDni(), paciente.getHuellaDni()));
        if (dniDuplicado) {
            throw new IllegalArgumentException("Ya existe un paciente con ese DNI.");
        }

        pacientes.add(paciente);
    }

    public Optional<Paciente> buscarPacientePorCodigo(int codigo) {
        return pacientes.stream()
                .filter(p -> p.getCodigo() == codigo)
                .findFirst();
    }

    public Optional<Paciente> buscarPacientePorDni(String dni) {
        if (dni == null || !dni.matches("\\d{8}")) {
            throw new IllegalArgumentException("Ingrese un DNI válido de 8 dígitos.");
        }
        String huellaBuscada = ProteccionDni.generarHmac(dni);
        return pacientes.stream()
                .filter(p -> ProteccionDni.coincidenHuellas(
                        p.getHuellaDni(), huellaBuscada))
                .findFirst();
    }

    public List<Paciente> listarPacientes() {
        return pacientes.stream()
                .sorted(Comparator.comparingInt(Paciente::getCodigo))
                .toList();
    }

    public Cita programarCita(int codigoPaciente, LocalDateTime fechaHora) {
        Paciente paciente = buscarPacientePorCodigo(codigoPaciente)
                .orElseThrow(() -> new IllegalArgumentException("No existe el paciente indicado."));

        boolean mismaHora = citas.stream().anyMatch(c ->
                c.getPaciente().getCodigo() == codigoPaciente
                && c.getEstado() != EstadoCita.CANCELADA
                && c.getFechaHora().equals(fechaHora));
        if (mismaHora) {
            throw new IllegalArgumentException("El paciente ya tiene una cita en esa fecha y hora.");
        }

        Cita cita = new Cita(siguienteCodigoCita++, paciente, fechaHora);
        citas.add(cita);
        return cita;
    }

    public void actualizarEstadoCita(int codigoCita, EstadoCita nuevoEstado) {
        Cita cita = buscarCitaPorCodigo(codigoCita)
                .orElseThrow(() -> new IllegalArgumentException("No existe la cita indicada."));
        cita.setEstado(nuevoEstado);
    }

    public Optional<Cita> buscarCitaPorCodigo(int codigo) {
        return citas.stream().filter(c -> c.getCodigo() == codigo).findFirst();
    }

    public List<Cita> listarCitas() {
        return citas.stream()
                .sorted(Comparator.comparing(Cita::getFechaHora))
                .toList();
    }

    public Atencion registrarAtencion(int codigoPaciente, LocalDateTime fechaHora, String descripcion) {
        Paciente paciente = buscarPacientePorCodigo(codigoPaciente)
                .orElseThrow(() -> new IllegalArgumentException("No existe el paciente indicado."));

        Atencion atencion = new Atencion(
                siguienteCodigoAtencion++, paciente, fechaHora, descripcion);
        atenciones.add(atencion);
        return atencion;
    }

    public List<Atencion> listarAtenciones() {
        return atenciones.stream()
                .sorted(Comparator.comparing(Atencion::getFechaHora).reversed())
                .toList();
    }

    public ReporteGeneral generarReporte() {
        long pendientes = citas.stream()
                .filter(c -> c.getEstado() == EstadoCita.PENDIENTE).count();
        long atendidas = citas.stream()
                .filter(c -> c.getEstado() == EstadoCita.ATENDIDA).count();
        long canceladas = citas.stream()
                .filter(c -> c.getEstado() == EstadoCita.CANCELADA).count();

        double promedioEdad = pacientes.stream()
                .mapToInt(Paciente::getEdad)
                .average()
                .orElse(0.0);

        return new ReporteGeneral(
                pacientes.size(), citas.size(), pendientes, atendidas,
                canceladas, atenciones.size(), promedioEdad);
    }
}
