package seguridad;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CifradoDatosTest {
    @Test
    void cifraYDescifraElTextoOriginal() {
        CifradoDatos cifrado = new CifradoDatos(new byte[32]);
        String resultado = cifrado.cifrar("pacientes.nombre", "Nombre ficticio");
        assertNotEquals("Nombre ficticio", resultado);
        assertEquals("Nombre ficticio", cifrado.descifrar("pacientes.nombre", resultado));
    }

    @Test
    void utilizaNonceAleatorioEnCadaCifrado() {
        CifradoDatos cifrado = new CifradoDatos(new byte[32]);
        assertNotEquals(cifrado.cifrar("pacientes.nombre", "Mismo texto"),
                        cifrado.cifrar("pacientes.nombre", "Mismo texto"));
    }

    @Test
    void noPermiteDescifrarConContextoDiferente() {
        CifradoDatos cifrado = new CifradoDatos(new byte[32]);
        String resultado = cifrado.cifrar("pacientes.nombre", "Nombre ficticio");
        assertThrows(IllegalStateException.class,
                () -> cifrado.descifrar("atenciones.descripcion", resultado));
    }

    @Test
    void rechazaClavesQueNoTengan32Bytes() {
        assertThrows(IllegalArgumentException.class, () -> new CifradoDatos(new byte[16]));
    }
}
