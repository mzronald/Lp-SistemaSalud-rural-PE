package servicios;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import clases.Paciente;
import persistencia.ConexionBD;
import persistencia.RepositorioSaludSQLite;
import seguridad.CifradoDatos;
import seguridad.RolUsuario;
import seguridad.SesionUsuario;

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
