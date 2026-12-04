package persistencia;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import clases.Atencion;
import clases.Cita;
import clases.EstadoCita;
import clases.Paciente;

/** Contrato de persistencia para las tres entidades principales. */
public interface RepositorioSalud {
    void guardarPaciente(Paciente paciente);
    Optional<Paciente> buscarPacientePorCodigo(int codigo);
    Optional<Paciente> buscarPacientePorHuella(String huella);
    boolean existeCodigoPaciente(int codigo);
    boolean existeHuellaPaciente(String huella);
    List<Paciente> listarPacientes();
    Cita guardarCita(Cita cita);
    Optional<Cita> buscarCitaPorCodigo(int codigo);
    boolean existeConflictoCita(int codigoPaciente, LocalDateTime fechaHora);
    void actualizarEstadoCita(int codigo, EstadoCita estado);
    List<Cita> listarCitas();
    int siguienteCodigoCita();
    Atencion guardarAtencion(Atencion atencion);
    List<Atencion> listarAtenciones();
    int siguienteCodigoAtencion();
}
