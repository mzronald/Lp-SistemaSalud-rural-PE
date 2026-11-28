package seguridad;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import persistencia.ConexionBD;
import persistencia.InicializadorBD;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import static org.junit.jupiter.api.Assertions.*;

class GestionArcoServiceTest {
    @TempDir Path temporal;
    @Test void registraSolicitudYGuardaDescripcionCifrada() throws Exception {
        ConexionBD db=new ConexionBD(temporal.resolve("arco.db"));
        CifradoDatos cifrado=new CifradoDatos(new byte[32]);
        InicializadorBD.inicializar(db,cifrado);
        AutenticacionService auth=new AutenticacionService(db);
        auth.crearAdministradorInicial("admin.arco","ClaveRobusta2026!".toCharArray());
        SesionUsuario admin=auth.autenticar("admin.arco","ClaveRobusta2026!".toCharArray()).orElseThrow();
        GestionArcoService arco=new GestionArcoService(db,cifrado);
        int id=arco.registrar(admin,"ACCESO",null,"Solicitud de acceso de prueba");
        assertTrue(id>0);
        try(Connection cn=db.abrir();Statement st=cn.createStatement();ResultSet rs=st.executeQuery("SELECT descripcion FROM solicitudes_arco WHERE id="+id)){
            assertTrue(rs.next());assertTrue(rs.getString(1).startsWith("enc:v1:"));assertFalse(rs.getString(1).contains("Solicitud de acceso"));
        }
        assertEquals("Solicitud de acceso de prueba",arco.listar(admin).get(0)[4]);
    }
}
