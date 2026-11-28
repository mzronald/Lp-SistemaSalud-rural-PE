package seguridad;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import persistencia.ConexionBD;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class AutenticacionServiceTest {
    @TempDir Path temporal;
    @Test void creaAdministradorYAutenticaConRol() {
        AutenticacionService auth = new AutenticacionService(new ConexionBD(temporal.resolve("auth.db")));
        assertTrue(auth.necesitaAdministradorInicial());
        auth.crearAdministradorInicial("admin.test", "ClaveSegura2026!".toCharArray());
        assertFalse(auth.necesitaAdministradorInicial());
        var sesion = auth.autenticar("admin.test", "ClaveSegura2026!".toCharArray()).orElseThrow();
        assertEquals(RolUsuario.ADMINISTRADOR, sesion.rol());
        assertTrue(auth.autenticar("admin.test", "ClaveIncorrecta2026!".toCharArray()).isEmpty());
    }
    @Test void permiteAsignarRolesYExigirPermisos() {
        AutenticacionService auth = new AutenticacionService(new ConexionBD(temporal.resolve("roles.db")));
        auth.crearAdministradorInicial("admin.test", "ClaveSegura2026!".toCharArray());
        SesionUsuario admin = auth.autenticar("admin.test", "ClaveSegura2026!".toCharArray()).orElseThrow();
        auth.crearUsuario(admin, "consulta.test", "OtraClaveSegura2026!".toCharArray(), RolUsuario.CONSULTA);
        SesionUsuario consulta = auth.autenticar("consulta.test", "OtraClaveSegura2026!".toCharArray()).orElseThrow();
        assertEquals(RolUsuario.CONSULTA, consulta.rol());
        assertThrows(SecurityException.class, consulta::exigirEdicion);
        assertDoesNotThrow(admin::exigirAdministrador);
    }

    @Test void exigeContrasenaRobusta() {
        AutenticacionService auth = new AutenticacionService(new ConexionBD(temporal.resolve("weak.db")));
        assertThrows(IllegalArgumentException.class, () -> auth.crearAdministradorInicial("admin.test", "simple".toCharArray()));
    }
}
