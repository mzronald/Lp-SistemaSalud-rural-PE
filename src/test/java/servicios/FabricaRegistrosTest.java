package servicios;

import clases.Atencion;
import clases.Cita;
import clases.Paciente;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class FabricaRegistrosTest {
    @Test
    void validaElDniAlCrearUnPaciente() {
        assertThrows(IllegalArgumentException.class,
                () -> FabricaRegistros.crearPaciente(1, "Ana Torres", "123", 30));
    }

    @Test
    void creaCita() {
        Paciente paciente = Paciente.desdePersistencia(1, "Ana Torres", "huella-ficticia", "****5678", 30);
        Cita cita = FabricaRegistros.crearCita(1, paciente, LocalDateTime.now().plusDays(1));
        assertSame(paciente, cita.getPaciente());
    }

    @Test
    void creaAtencion() {
        Paciente paciente = Paciente.desdePersistencia(1, "Ana Torres", "huella-ficticia", "****5678", 30);
        Atencion atencion = FabricaRegistros.crearAtencion(1, paciente,
                LocalDateTime.now().minusHours(1), "Control administrativo de seguimiento");
        assertSame(paciente, atencion.getPaciente());
        assertEquals("Control administrativo de seguimiento", atencion.getDescripcion());
    }
}
