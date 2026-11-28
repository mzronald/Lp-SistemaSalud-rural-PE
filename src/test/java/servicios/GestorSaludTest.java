package servicios;

import clases.EstadoCita;
import clases.Paciente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import persistencia.ConexionBD;
import persistencia.RepositorioSaludSQLite;
import seguridad.CifradoDatos;

import java.nio.file.Path;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class GestorSaludTest {
    @TempDir Path carpetaTemporal;
    private GestorSalud gestor;

    @BeforeEach
    void preparar() {
        gestor = new GestorSalud(new RepositorioSaludSQLite(new ConexionBD(carpetaTemporal.resolve("gestor-test.db")), new CifradoDatos(new byte[32])));
    }

    private Paciente paciente(int codigo, String nombre, String huella) {
        return Paciente.desdePersistencia(codigo, nombre, huella, "****5678", 30);
    }

    @Test
    void rechazaCodigoDePacienteDuplicado() {
        gestor.registrarPaciente(paciente(1, "Paciente Uno", "huella-uno"));
        assertThrows(IllegalArgumentException.class,
                () -> gestor.registrarPaciente(paciente(1, "Paciente Dos", "huella-dos")));
    }

    @Test
    void generaReporteConDatosPersistidos() {
        gestor.registrarPaciente(paciente(1, "Paciente Uno", "huella-uno"));
        gestor.programarCita(1, LocalDateTime.now().plusDays(1).withNano(0));
        gestor.actualizarEstadoCita(1, EstadoCita.ATENDIDA);
        gestor.registrarAtencion(1, LocalDateTime.now().minusMinutes(10), "Atención administrativa ficticia");

        ReporteGeneral reporte = gestor.generarReporte();
        assertEquals(1, reporte.totalPacientes());
        assertEquals(1, reporte.totalCitas());
        assertEquals(1, reporte.citasAtendidas());
        assertEquals(1, reporte.totalAtenciones());
        assertEquals(30.0, reporte.promedioEdad());
    }
}
