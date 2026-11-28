package servicios;

import clases.Atencion;
import clases.Cita;
import clases.Paciente;
import java.time.LocalDateTime;

/**
 * Fábrica centralizada para crear las entidades principales del sistema.
 * Mantiene las validaciones y reglas de seguridad definidas en cada entidad.
 */
public final class FabricaRegistros {
    private FabricaRegistros() {
        throw new UnsupportedOperationException("No se puede instanciar una fábrica.");
    }

    public static Paciente crearPaciente(int codigo, String nombre, String dni, int edad) {
        return new Paciente(codigo, nombre, dni, edad);
    }

    public static Cita crearCita(int codigo, Paciente paciente, LocalDateTime fechaHora) {
        return new Cita(codigo, paciente, fechaHora);
    }

    public static Atencion crearAtencion(int codigo, Paciente paciente,
                                         LocalDateTime fechaHora, String descripcion) {
        return new Atencion(codigo, paciente, fechaHora, descripcion);
    }
}
