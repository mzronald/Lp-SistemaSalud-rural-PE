package persistencia;

import clases.Atencion;
import clases.Cita;
import clases.EstadoCita;
import clases.Paciente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDateTime;
import seguridad.CifradoDatos;

import static org.junit.jupiter.api.Assertions.*;

class RepositorioSaludSQLiteTest {
    @TempDir Path carpetaTemporal;
    private RepositorioSaludSQLite repositorio;
    private Paciente paciente;

    @BeforeEach
    void preparar() {
        repositorio = new RepositorioSaludSQLite(new ConexionBD(carpetaTemporal.resolve("pruebas.db")), cifradoPrueba());
        paciente = Paciente.desdePersistencia(10, "Paciente Prueba", "aHVlbGxhLWZpY3RpY2lh",
                "****1234", 35);
    }

    private CifradoDatos cifradoPrueba() { return new CifradoDatos(new byte[32]); }

    @Test
    void pacientePermaneceGuardadoAlCrearOtraConexion() {
        repositorio.guardarPaciente(paciente);
        RepositorioSaludSQLite nuevaInstancia = new RepositorioSaludSQLite(
                new ConexionBD(carpetaTemporal.resolve("pruebas.db")), cifradoPrueba());

        Paciente recuperado = nuevaInstancia.buscarPacientePorCodigo(10).orElseThrow();
        assertEquals("Paciente Prueba", recuperado.getNombre());
        assertEquals("****1234", recuperado.getDniEnmascarado());
        assertEquals(35, recuperado.getEdad());
    }

    @Test
    void guardaYRecuperaCitaConSuEstado() {
        repositorio.guardarPaciente(paciente);
        LocalDateTime fecha = LocalDateTime.now().plusDays(2).withNano(0);
        Cita cita = new Cita(1, paciente, fecha);
        repositorio.guardarCita(cita);
        repositorio.actualizarEstadoCita(1, EstadoCita.ATENDIDA);

        Cita recuperada = repositorio.buscarCitaPorCodigo(1).orElseThrow();
        assertEquals(EstadoCita.ATENDIDA, recuperada.getEstado());
        assertEquals(10, recuperada.getPaciente().getCodigo());
    }

    @Test
    void guardaYListaAtencionAdministrativa() {
        repositorio.guardarPaciente(paciente);
        Atencion atencion = new Atencion(1, paciente, LocalDateTime.now().minusHours(1),
                "Registro administrativo de prueba ficticia");
        repositorio.guardarAtencion(atencion);

        assertEquals(1, repositorio.listarAtenciones().size());
        assertEquals("Registro administrativo de prueba ficticia",
                repositorio.listarAtenciones().getFirst().getDescripcion());
        assertEquals("Paciente Prueba",
                repositorio.listarAtenciones().getFirst().getPaciente().getNombre());
    }
}
