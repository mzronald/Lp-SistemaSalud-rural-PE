package clases;

import java.time.LocalDateTime;
import java.util.Objects;

public class Cita {
    private final int codigo;
    private final Paciente paciente;
    private LocalDateTime fechaHora;
    private EstadoCita estado;
    private final LocalDateTime fechaRegistro;

    public Cita(int codigo, Paciente paciente, LocalDateTime fechaHora) {
        if (codigo <= 0) {
            throw new IllegalArgumentException("El código de cita debe ser positivo.");
        }
        this.codigo = codigo;
        this.paciente = Objects.requireNonNull(paciente, "El paciente es obligatorio.");
        setFechaHora(fechaHora);
        this.estado = EstadoCita.PENDIENTE;
        this.fechaRegistro = LocalDateTime.now();
    }

    private Cita(int codigo, Paciente paciente, LocalDateTime fechaHora,
                 EstadoCita estado, LocalDateTime fechaRegistro) {
        if (codigo <= 0) throw new IllegalArgumentException("El código de cita debe ser positivo.");
        this.codigo = codigo;
        this.paciente = Objects.requireNonNull(paciente, "El paciente es obligatorio.");
        this.fechaHora = Objects.requireNonNull(fechaHora, "La fecha y hora son obligatorias.");
        this.estado = Objects.requireNonNull(estado, "El estado es obligatorio.");
        this.fechaRegistro = Objects.requireNonNull(fechaRegistro, "La fecha de registro es obligatoria.");
    }

    /** Reconstruye una cita persistida, incluso si su fecha ya quedó en el pasado. */
    public static Cita desdePersistencia(int codigo, Paciente paciente, LocalDateTime fechaHora,
                                         EstadoCita estado, LocalDateTime fechaRegistro) {
        return new Cita(codigo, paciente, fechaHora, estado, fechaRegistro);
    }

    public int getCodigo() {
        return codigo;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        Objects.requireNonNull(fechaHora, "La fecha y hora son obligatorias.");
        if (fechaHora.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("La cita no puede programarse en el pasado.");
        }
        this.fechaHora = fechaHora;
    }

    public EstadoCita getEstado() {
        return estado;
    }

    public void setEstado(EstadoCita estado) {
        this.estado = Objects.requireNonNull(estado, "El estado es obligatorio.");
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }
}
