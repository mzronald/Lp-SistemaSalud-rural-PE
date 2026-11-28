package clases;

import java.time.LocalDateTime;
import java.util.Objects;

public class Atencion {
    private final int codigo;
    private final Paciente paciente;
    private final LocalDateTime fechaHora;
    private String descripcion;

    public Atencion(int codigo, Paciente paciente, LocalDateTime fechaHora, String descripcion) {
        if (codigo <= 0) {
            throw new IllegalArgumentException("El código de atención debe ser positivo.");
        }
        this.codigo = codigo;
        this.paciente = Objects.requireNonNull(paciente, "El paciente es obligatorio.");
        this.fechaHora = Objects.requireNonNull(fechaHora, "La fecha y hora son obligatorias.");
        if (fechaHora.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("La atención no puede tener una fecha futura.");
        }
        setDescripcion(descripcion);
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

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripción es obligatoria.");
        }
        String limpia = descripcion.trim();
        if (limpia.length() > 500) {
            throw new IllegalArgumentException("La descripción no debe superar 500 caracteres.");
        }
        this.descripcion = limpia;
    }
}
