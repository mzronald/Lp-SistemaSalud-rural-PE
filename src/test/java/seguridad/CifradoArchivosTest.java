package seguridad;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CifradoArchivosTest {
    @Test void cifraYRecuperaUnArchivoBinario() {
        CifradoArchivos cifrado = new CifradoArchivos(new byte[32]);
        byte[] original = new byte[]{0,1,2,3,4,5,100,-1};
        assertArrayEquals(original, cifrado.descifrar(cifrado.cifrar(original)));
    }
    @Test void detectaAlteracionesDelRespaldo() {
        CifradoArchivos cifrado = new CifradoArchivos(new byte[32]);
        byte[] archivo = cifrado.cifrar("base ficticia".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        archivo[archivo.length-1] ^= 1;
        assertThrows(IllegalStateException.class, () -> cifrado.descifrar(archivo));
    }
    @Test void rechazaClaveIncorrecta() {
        CifradoArchivos a = new CifradoArchivos(new byte[32]);
        CifradoArchivos b = new CifradoArchivos(new byte[]{1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0});
        assertThrows(IllegalStateException.class, () -> b.descifrar(a.cifrar(new byte[]{1,2,3})));
    }
}
