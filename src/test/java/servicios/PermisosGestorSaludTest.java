package servicios;

import clases.Paciente;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import persistencia.ConexionBD;
import persistencia.RepositorioSaludSQLite;
import seguridad.CifradoDatos;
import seguridad.RolUsuario;
import seguridad.SesionUsuario;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class PermisosGestorSaludTest {
    @TempDir Path temporal;
    @Test void rolConsultaNoPuedeRegistrarPacientes() {
        var repo = new RepositorioSaludSQLite(new ConexionBD(temporal.resolve("permisos.db")), new CifradoDatos(new byte[32]));
        var consulta = new SesionUsuario(1,"consulta.test", RolUsuario.CONSULTA);
        var gestor = new GestorSalud(repo, consulta);
        Paciente ficticio = Paciente.desdePersistencia(1,"Paciente ficticio","huella-ficticia","****1234",25);
        assertThrows(SecurityException.class, () -> gestor.registrarPaciente(ficticio));
    }
}
